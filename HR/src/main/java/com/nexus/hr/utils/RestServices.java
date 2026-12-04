package com.nexus.hr.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.hr.model.entities.HrLogs;
import com.nexus.hr.repository.HrLogsRepo;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@Service
public class RestServices {

    private final HrLogsRepo hrLogsRepo;

    private final CommonUtils commonUtils;

    // Shared RestClient configured in RestClientConfig.
    private final RestClient restClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final Logger LOGGER = Logger.getLogger(RestServices.class.getName());

    public RestServices(HrLogsRepo hrLogsRepo, CommonUtils commonUtils, RestClient restClient) {
        this.hrLogsRepo = hrLogsRepo;
        this.commonUtils = commonUtils;
        this.restClient = restClient;
    }

    public ResponseEntity<?> hrRestCall(String url, Object payload, Map<String, String> headers,
                                        HttpMethod method, Long hrId) {
        ResponseEntity<?> responseEntity = null;
        String requestLog = null;
        try {
            boolean isMultipartByHeader = headers != null
                    && headers.entrySet().stream()
                    .anyMatch(e -> "Content-Type".equalsIgnoreCase(e.getKey())
                            && e.getValue() != null
                            && e.getValue().toLowerCase().contains(MediaType.MULTIPART_FORM_DATA_VALUE));

            // Check if payload contains multipart files - handle any Map implementation.
            // MultiValueMap bodies store values as lists, so look inside lists too.
            boolean hasMultipartFile = false;
            if (payload instanceof @SuppressWarnings("rawtypes") Map payloadMap) {
                for (Object value : payloadMap.values()) {
                    if (isBinaryPayload(value)) {
                        hasMultipartFile = true;
                        break;
                    }
                }
            }

            if ((hasMultipartFile || isMultipartByHeader) && payload instanceof Map) {
                responseEntity = handleMultipartRequest(url, (Map<String, Object>) payload,
                        headers, method);
                requestLog = serializePayload(payload);
            } else {
                responseEntity = handleRegularRequest(url, payload, headers, method);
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
            // Log asynchronously to prevent transaction conflicts
            logRestCallAsync(url, method, requestLog, responseEntity, hrId);
        }

        return responseEntity;
    }

    /**
     * Logs REST calls in a separate transaction to prevent prepared statement conflicts
     * during concurrent async operations. Uses REQUIRES_NEW to create a new transaction
     * independent of the calling transaction context.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, timeout = 10)
    public void logRestCallAsync(String url, HttpMethod method, String requestLog,
                                  ResponseEntity<?> responseEntity, Long hrId) {
        try {
            HrLogs log = new HrLogs();
            log.setRequestUrl(url);
            log.setHttpMethod(method.name());
            log.setRequest(requestLog);

            if (responseEntity != null) {
                Object respBody = responseEntity.getBody();
                String responseString = respBody != null ? respBody.toString() : null;
                if (responseString != null) {
                    log.setResponse(commonUtils.jsonValidator(responseString));
                }
                log.setResponseStatus(responseEntity.getStatusCode().value());
            }
            log.setHrId(hrId != null ? hrId : 0L);

            hrLogsRepo.save(log);
        } catch (Exception e) {
            // Log error but don't propagate - logging failure shouldn't crash the main operation
            LOGGER.warning("Failed to log REST call to " + url + ": " + e.getMessage());
        }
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
                || value instanceof Resource
                || value instanceof byte[]
                || value instanceof java.io.InputStream) {
            return true;
        }
        if (value instanceof List) {
            for (Object item : (List<?>) value) {
                if (isBinaryPayload(item)) {
                    return true;
                }
            }
        }
        return false;
    }

    private String serializePayload(Object payload) {
        try {
            if (payload instanceof String text) {
                String trimmed = text.trim();
                if (trimmed.isEmpty()) {
                    return null;
                }
                try {
                    objectMapper.readTree(trimmed);
                    return trimmed;
                } catch (Exception notJson) {
                    return objectMapper.writeValueAsString(text);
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
                return objectMapper.writeValueAsString(safeMap);
            } else {
                return objectMapper.writeValueAsString(sanitizeForLog(payload));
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
                || value instanceof Resource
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

    private ResponseEntity<?> handleMultipartRequest(String url, Map<String, Object> payload,
                                                     Map<String, String> headers, HttpMethod method) throws IOException {
        // Create multipart body
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        for (Map.Entry<String, Object> entry : payload.entrySet()) {
            Object value = entry.getValue();
            // MultiValueMap-style bodies store values as lists: flatten them so
            // each file/resource becomes its own part.
            if (value instanceof List) {
                for (Object item : (List<?>) value) {
                    addMultipartPart(body, entry.getKey(), item);
                }
            } else {
                addMultipartPart(body, entry.getKey(), value);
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

        // Read response as Object so JSON bodies are still parsed into a Map for callers.
        return restClient.method(method)
                .uri(url)
                .headers(h -> h.addAll(httpHeaders))
                .body(body)
                .retrieve()
                .toEntity(Object.class);
    }

    /**
     * Add one part to a multipart body: files/resources become file parts
     * (never JSON-serialized), everything else becomes a JSON part.
     */
    private void addMultipartPart(MultiValueMap<String, Object> body, String key, Object value)
            throws IOException {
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
                    JsonNode node = objectMapper.readTree(current);
                    if (node.isTextual()) {
                        current = node.textValue();
                    } else {
                        normalized = objectMapper.writeValueAsString(node);
                        break;
                    }
                } catch (Exception ex) {
                    break;
                }
            }
            jsonPart = normalized != null ? normalized : current;
        } else {
            jsonPart = objectMapper.writeValueAsString(value);
        }
        HttpHeaders partHeaders = new HttpHeaders();
        partHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> partEntity = new HttpEntity<>(jsonPart, partHeaders);
        body.add(key, partEntity);
    }

    private ResponseEntity<?> handleRegularRequest(String url, Object payload, Map<String, String> headers,
                                                   HttpMethod method) {
        RestClient.RequestBodySpec request = restClient.method(method).uri(url);
        if (headers != null) {
            request = request.headers(h -> headers.forEach(h::set));
        }

        // Only add body for non-GET/HEAD requests with non-null payload.
        if (payload != null && method != HttpMethod.GET && method != HttpMethod.HEAD) {
            request = request.body(payload);
        }
        // Read response as Object so JSON bodies are still parsed into a Map for callers.
        return request.retrieve().toEntity(Object.class);
    }
}
