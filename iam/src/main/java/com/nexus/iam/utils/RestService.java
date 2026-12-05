package com.nexus.iam.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.iam.entities.Logs;
import com.nexus.iam.repository.LogsRepo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class RestService {
    private final LogsRepo logsRepo;
    private final CommonUtils commonUtils;
    // Shared RestClient configured in RestClientConfig. Its converters include
    // a StringHttpMessageConverter that supports ALL media types, so JSON, text
    // and binary (octet-stream) bodies are all readable as text.
    private final RestClient restClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Parse JSON response body into a Map.
     * Returns empty map if body is null, empty, or not valid JSON.
     */
    public Map<String, Object> parseJsonResponse(String responseBody) {
        if (responseBody == null || responseBody.trim().isEmpty()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(responseBody, new TypeReference<>() {
            });
        } catch (Exception e) {
            // If not valid JSON, return empty map
            return Map.of();
        }
    }

    /**
     * Parse JSON response body into a generic type using TypeReference.
     * Returns null if body is null, empty, or not valid JSON for the target type.
     */
    public <T> T parseJsonResponse(String responseBody, TypeReference<T> typeReference) {
        if (responseBody == null || responseBody.trim().isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(responseBody, typeReference);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Backward-compatible overload that defaults forceMultipart to false.
     * Existing call sites that don't need forced multipart continue to work unchanged.
     */
    @SuppressWarnings("unchecked")
    public ResponseEntity<String> iamRestCall(String url, Object payload, Map<String, String> headers,
                                              HttpMethod method, Long userId) {
        return iamRestCall(url, payload, headers, method, userId, false);
    }

    @SuppressWarnings("unchecked")
    public ResponseEntity<String> iamRestCall(String url, Object payload, Map<String, String> headers,
                                              HttpMethod method, Long userId, boolean forceMultipart) {
        ResponseEntity<String> responseEntity = null;
        String requestLog = null;
        try {
            // Downstream services validate the caller's Keycloak bearer token, so
            // forward it when a call site did not supply one explicitly.
            Map<String, String> requestHeaders = withCallerAuthorization(headers);
            boolean isMultipartByHeader = requestHeaders != null
                    && requestHeaders.entrySet().stream()
                    .anyMatch(e -> "Content-Type".equalsIgnoreCase(e.getKey())
                            && e.getValue() != null
                            && e.getValue().toLowerCase().contains(MediaType.MULTIPART_FORM_DATA_VALUE));

            // Check if payload contains multipart files - handle any Map implementation.
            // NOTE: MultiValueMap bodies store values as lists, so look inside
            // lists too; and buildMultipartHeaders() deliberately omits
            // Content-Type (boundary is auto-set), so the header alone is not
            // a reliable signal.
            boolean hasMultipartFile = false;
            if (payload instanceof @SuppressWarnings("rawtypes")Map payloadMap) {
                log.info("DEBUG RestService: payloadMap size={}, keys={}", payloadMap.size(), payloadMap.keySet());
                for (Object value : payloadMap.values()) {
                    log.info("DEBUG RestService: iterating value={}, class={}, isBinary={}", value, value != null ? value.getClass().getName() : "null", isBinaryPayload(value));
                    if (isBinaryPayload(value)) {
                        hasMultipartFile = true;
                        break;
                    }
                }
            }

            log.info("DEBUG RestService: isMultipartByHeader={}, hasMultipartFile={}, payloadClass={}", isMultipartByHeader, hasMultipartFile, payload != null ? payload.getClass().getName() : "null");

            // Check if payload contains multipart files, or if the caller
            // explicitly forces multipart (e.g. CMS message endpoint requires
            // multipart/form-data even for text-only messages without files).
            if (forceMultipart || hasMultipartFile || isMultipartByHeader) {
                log.info("DEBUG RestService: Using handleMultipartRequest");
                responseEntity = handleMultipartRequest(url, (Map<String, Object>) Objects.requireNonNull(payload), requestHeaders, method);
                requestLog = serializePayload(payload);
            } else {
                log.info("DEBUG RestService: Using handleRegularRequest");
                responseEntity = handleRegularRequest(url, payload, requestHeaders, method);
                requestLog = payload != null ? serializePayload(payload) : null;
            }
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            // Forward 4xx responses from the downstream service instead of wrapping as 500
            responseEntity = new ResponseEntity<>(e.getResponseBodyAsString(), e.getStatusCode());
            requestLog = payload != null ? serializePayload(payload) : null;
        } catch (org.springframework.web.client.HttpServerErrorException e) {
            // Forward 5xx responses from the downstream service
            responseEntity = new ResponseEntity<>(e.getResponseBodyAsString(), e.getStatusCode());
            requestLog = payload != null ? serializePayload(payload) : null;
        } catch (Exception e) {
            responseEntity = new ResponseEntity<>("Exception occurred during REST call: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
            requestLog = payload != null ? serializePayload(payload) : null;
        } finally {
            // Request logging must never break the proxied call (e.g. file
            // uploads): persist best-effort and swallow logging failures.
            try {
                Logs log = new Logs();
                log.setRequestUrl(url);
                log.setHttpMethod(method.name());
                log.setRequest(requestLog);
                if (responseEntity != null) {
                    String responseString = responseEntity.getBody();
                    if (responseString != null) {
                        log.setResponse(commonUtils.jsonValidator(responseString));
                    }
                    log.setResponseStatus(responseEntity.getStatusCode().value());
                }
                log.setUserId(userId != null ? userId : 0L);

                logsRepo.save(log);
            } catch (Exception logException) {
                log.error("Failed to save REST log for {}: {}", url, logException.getMessage());
            }
        }

        return responseEntity;
    }

    /**
     * Ensure outbound calls carry the caller's bearer token.
     *
     * <p>IAM acts as an aggregator in front of the other microservices, which validate Keycloak JWTs
     * themselves. Call sites that build their own headers used to omit {@code Authorization}, so the
     * downstream service answered 401 and that status was forwarded to the client. When the incoming
     * request has a bearer token and the explicit headers do not, reuse it. Explicit headers always
     * win, and calls made outside an HTTP request (e.g. scheduled jobs) are left untouched.
     */
    private Map<String, String> withCallerAuthorization(Map<String, String> headers) {
        Map<String, String> effectiveHeaders = headers == null ? new HashMap<>() : new HashMap<>(headers);
        boolean hasAuthorization = effectiveHeaders.keySet().stream()
                .anyMatch(HttpHeaders.AUTHORIZATION::equalsIgnoreCase);
        if (hasAuthorization) {
            return effectiveHeaders;
        }

        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return effectiveHeaders;
        }
        String authorization = attributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization != null && !authorization.isBlank()) {
            effectiveHeaders.put(HttpHeaders.AUTHORIZATION, authorization);
        }
        return effectiveHeaders;
    }

    /**
     * True for file-ish payload content: MultipartFile, Spring Resource,
     * raw bytes/streams, or lists holding any of those (MultiValueMap
     * bodies wrap every value in a list).
     */
    private boolean isBinaryPayload(Object value) {
        if (value == null) {
            return false;
        }
        if (value instanceof MultipartFile
                || value instanceof org.springframework.core.io.Resource
                || value instanceof byte[]
                || value instanceof java.io.InputStream) {
            return true;
        }
        if (value instanceof java.util.List) {
            for (Object item : (java.util.List<?>) value) {
                if (isBinaryPayload(item)) {
                    return true;
                }
            }
        }
        return false;
    }

    private String serializePayload(Object payload) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            if (payload instanceof String text) {
                // Gateway methods forward the raw request body as a String.
                // Keep already-serialized JSON as-is so the jsonb request
                // column holds the object shape instead of a quoted string.
                String trimmed = text.trim();
                if (trimmed.isEmpty()) {
                    return null;
                }
                try {
                    mapper.readTree(trimmed);
                    return trimmed;
                } catch (Exception notJson) {
                    return mapper.writeValueAsString(text);
                }
            }
            if (payload instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) payload;
                // Create a copy to avoid serializing binary content
                // (MultipartFile, resources, or MultiValueMap lists holding them).
                Map<String, Object> safeMap = new java.util.HashMap<>();
                for (Map.Entry<String, Object> entry : map.entrySet()) {
                    safeMap.put(entry.getKey(), sanitizeForLog(entry.getValue()));
                }
                return mapper.writeValueAsString(safeMap);
            } else {
                return mapper.writeValueAsString(sanitizeForLog(payload));
            }
        } catch (Exception e) {
            // The request column is jsonb: never fall back to toString(),
            // which is not valid JSON (e.g. "{file=[...]}" for uploads).
            return "\"[unserializable payload omitted]\"";
        }
    }

    /**
     * Replace binary content with a placeholder so request logging stays
     * valid JSON. Handles direct values as well as MultiValueMap-style
     * lists holding files/resources.
     */
    private Object sanitizeForLog(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof MultipartFile
                || value instanceof org.springframework.core.io.Resource
                || value instanceof byte[]
                || value instanceof java.io.InputStream) {
            return "[binary content omitted]";
        }
        if (value instanceof List<?> list) {
            List<Object> safeList = new ArrayList<>(list.size());
            for (Object item : list) {
                safeList.add(sanitizeForLog(item));
            }
            return safeList;
        }
        return value;
    }

    private ResponseEntity<String> handleMultipartRequest(String url, Map<String, Object> payload,
                                                          Map<String, String> headers, HttpMethod method) throws IOException {
        log.info("DEBUG handleMultipartRequest: payload keys={}", payload.keySet());
        // Create multipart body
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        ObjectMapper mapper = new ObjectMapper();

        for (Map.Entry<String, Object> entry : payload.entrySet()) {
            Object value = entry.getValue();
            log.info("DEBUG handleMultipartRequest: key={}, valueClass={}", entry.getKey(), value != null ? value.getClass().getName() : "null");
            // MultiValueMap-style bodies store values as lists: flatten them so
            // each file/resource becomes its own part.
            if (value instanceof java.util.List) {
                for (Object item : (java.util.List<?>) value) {
                    addMultipartPart(body, entry.getKey(), item, mapper);
                }
            } else {
                addMultipartPart(body, entry.getKey(), value, mapper);
            }
        }

        // Build request headers — skip Content-Type (RestClient sets the multipart boundary automatically)
        HttpHeaders httpHeaders = new HttpHeaders();
        if (headers != null) {
            headers.forEach((key, value) -> {
                if (!key.equalsIgnoreCase("Content-Type")) {
                    httpHeaders.set(key, value);
                }
            });
        }
        // Ensure Content-Type is not set so RestClient auto-detects the multipart boundary
        httpHeaders.remove("Content-Type");

        // Always read response as String to handle any content type
        // (JSON, plain text, XML, binary, etc.) without converter errors.
        // The shared RestClient's String converter supports ALL media types.
        return restClient.method(method)
                .uri(url)
                .headers(h -> h.addAll(httpHeaders))
                .body(body)
                .retrieve()
                .toEntity(String.class);
    }

    /**
     * Add one part to a multipart body: files/resources become file parts
     * (never JSON-serialized), everything else becomes a JSON part.
     */
    private void addMultipartPart(MultiValueMap<String, Object> body, String key, Object value,
                                  ObjectMapper mapper) throws IOException {
        if (value instanceof MultipartFile file) {
            ByteArrayResource fileResource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            };
            HttpHeaders fileHeaders = new HttpHeaders();
            if (file.getContentType() != null) {
                fileHeaders.setContentType(MediaType.parseMediaType(file.getContentType()));
            }
            HttpEntity<ByteArrayResource> filePart = new HttpEntity<>(fileResource, fileHeaders);
            body.add(key, filePart);
            return;
        }
        if (value instanceof Resource resource) {
            HttpHeaders fileHeaders = new HttpHeaders();
            fileHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            HttpEntity<Resource> filePart = new HttpEntity<>(resource, fileHeaders);
            body.add(key, filePart);
            return;
        }
        String jsonPart;
        if (value instanceof String current) {
            String normalized = null;
            for (int i = 0; i < 5; i++) {
                try {
                    JsonNode node = mapper.readTree(current);
                    if (node.isTextual()) {
                        current = node.textValue();
                    } else {
                        normalized = mapper.writeValueAsString(node);
                        break;
                    }
                } catch (Exception ex) {
                    break;
                }
            }
            jsonPart = normalized != null ? normalized : current;
        } else {
            jsonPart = mapper.writeValueAsString(value);
        }
        HttpHeaders partHeaders = new HttpHeaders();
        partHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> partEntity = new HttpEntity<>(jsonPart, partHeaders);
        body.add(key, partEntity);
    }

    private ResponseEntity<String> handleRegularRequest(String url, Object payload, Map<String, String> headers,
                                                        HttpMethod method) {
        RestClient.RequestBodySpec request = restClient.method(method).uri(url);
        if (headers != null) {
            request = request.headers(h -> headers.forEach(h::set));
        }

        // Only add body for non-GET/HEAD requests with non-null payload.
        // The terminal read goes through RestClient (see above) so every
        // content type is readable as text.
        if (payload != null && method != HttpMethod.GET && method != HttpMethod.HEAD) {
            request = request.body(payload);
        }
        return request.retrieve().toEntity(String.class);
    }

}
