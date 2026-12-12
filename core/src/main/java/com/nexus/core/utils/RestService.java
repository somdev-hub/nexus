package com.nexus.core.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class RestService {

    private final RestClient restClient;
    private final WebConstants webConstants;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Local header builder to break circular dependency with CommonUtils.
     * Mirrors CommonUtils.buildJsonHeaders but without needing CommonUtils.
     * RestService -> CommonUtils was the cycle (CommonUtils -> RestService).
     * See iam/src/main/java/com/nexus/iam/utils/CommonUtils.java:52 for reference
     * where CommonUtils does NOT depend on RestService.
     */
    private Map<String, String> buildJsonHeaders(String authToken) {
        Map<String, String> headers = new java.util.concurrent.ConcurrentHashMap<>();
        headers.put(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        if (!ObjectUtils.isEmpty(authToken)) {
            headers.put(HttpHeaders.AUTHORIZATION, authToken);
        }
        return headers;
    }

    /**
     * Parse JSON response body into a Map.
     * Returns empty map if body is null, empty, or not valid JSON.
     */
    public Map<String, Object> parseJsonResponse(String responseBody) {
        if (responseBody == null || responseBody.trim().isEmpty()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(responseBody, new TypeReference<Map<String, Object>>() {
            });
        } catch (Exception e) {
            log.warn("Failed to parse JSON response: {}", e.getMessage());
            return Map.of();
        }
    }

    /**
     * Parse JSON response body into a specific type.
     * Returns null if body is null, empty, or not valid JSON for the target type.
     */
    public <T> T parseJsonResponse(String responseBody, Class<T> targetType) {
        if (responseBody == null || responseBody.trim().isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(responseBody, targetType);
        } catch (Exception e) {
            log.warn("Failed to parse JSON response to {}: {}", targetType.getSimpleName(), e.getMessage());
            return null;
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
            log.warn("Failed to parse JSON response: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Centralized REST call method for Core module.
     * Supports both multipart and regular requests.
     *
     * @param url     The target URL
     * @param payload The request payload (can be Map for multipart, or any object
     *                for regular)
     * @param headers HTTP headers
     * @param method  HTTP method
     * @param orgId   Organization ID for logging/context
     * @return ResponseEntity with String body
     */
    public ResponseEntity<String> coreRestCall(String url, Object payload, Map<String, String> headers,
                                               HttpMethod method, Long orgId) {
        ResponseEntity<String> responseEntity = null;
        String requestLog = null;
        try {
            boolean isMultipartByHeader = headers != null
                    && headers.entrySet().stream()
                    .anyMatch(e -> "Content-Type".equalsIgnoreCase(e.getKey())
                            && e.getValue() != null
                            && e.getValue().toLowerCase().contains(MediaType.MULTIPART_FORM_DATA_VALUE));

            // Check if payload contains multipart files
            boolean hasMultipartFile = false;
            if (payload instanceof Map) {
                @SuppressWarnings("rawtypes")
                Map payloadMap = (Map) payload;
                for (Object value : payloadMap.values()) {
                    if (value instanceof MultipartFile) {
                        hasMultipartFile = true;
                        break;
                    }
                }
            }

            log.debug("coreRestCall: url={}, method={}, isMultipartByHeader={}, hasMultipartFile={}, orgId={}",
                    url, method, isMultipartByHeader, hasMultipartFile, orgId);

            if (hasMultipartFile || isMultipartByHeader) {
                responseEntity = handleMultipartRequest(url, (Map<String, Object>) payload, headers, method);
                requestLog = serializePayload(payload);
            } else {
                responseEntity = handleRegularRequest(url, payload, headers, method);
                requestLog = payload != null ? serializePayload(payload) : null;
            }
        } catch (RestClientResponseException e) {
            // Forward the downstream status and body instead of masking it as a local 500. Callers
            // (and the trace) must see the status the downstream service actually returned.
            // RestClientResponseException covers HttpClientErrorException (4xx),
            // HttpServerErrorException (5xx) and UnknownHttpStatusCodeException (non-standard codes).
            if (e.getStatusCode().is5xxServerError()) {
                log.error("REST call to {} returned {}: {}", url, e.getStatusCode(), e.getResponseBodyAsString());
            } else {
                log.warn("REST call to {} returned {}: {}", url, e.getStatusCode(), e.getResponseBodyAsString());
            }
            responseEntity = new ResponseEntity<>(e.getResponseBodyAsString(), e.getStatusCode());
            requestLog = payload != null ? serializePayload(payload) : null;
        } catch (Exception e) {
            log.error("Exception during REST call to {}: {}", url, e.getMessage(), e);
            responseEntity = new ResponseEntity<>("Exception occurred during REST call: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
            requestLog = payload != null ? serializePayload(payload) : null;
        } finally {
            // Log the request/response for audit purposes
            logRestCall(url, method, requestLog, responseEntity, orgId);
        }

        return responseEntity;
    }

    /**
     * Log REST call for audit trail
     */
    private void logRestCall(String url, HttpMethod method, String requestLog,
                             ResponseEntity<String> responseEntity, Long orgId) {
        try {
            // Could save to audit log table here if needed
            log.debug("REST Call Log - URL: {}, Method: {}, OrgId: {}, Status: {}",
                    url, method, orgId,
                    responseEntity != null ? responseEntity.getStatusCode() : "ERROR");
        } catch (Exception e) {
            log.warn("Failed to log REST call: {}", e.getMessage());
        }
    }

    private String serializePayload(Object payload) {
        try {
            if (payload instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) payload;
                // Create a copy to avoid serializing MultipartFile objects
                Map<String, Object> safeMap = new java.util.HashMap<>();
                for (Map.Entry<String, Object> entry : map.entrySet()) {
                    if (entry.getValue() instanceof MultipartFile) {
                        safeMap.put(entry.getKey(), "MultipartFile");
                    } else {
                        safeMap.put(entry.getKey(), entry.getValue());
                    }
                }
                return objectMapper.writeValueAsString(safeMap);
            } else {
                return objectMapper.writeValueAsString(payload);
            }
        } catch (Exception e) {
            return payload != null ? payload.toString() : "null";
        }
    }

    private ResponseEntity<String> handleMultipartRequest(String url, Map<String, Object> payload,
                                                          Map<String, String> headers, HttpMethod method) throws IOException {
        log.debug("handleMultipartRequest: payload keys={}", payload.keySet());

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        for (Map.Entry<String, Object> entry : payload.entrySet()) {
            Object value = entry.getValue();
            log.debug("handleMultipartRequest: key={}, valueClass={}", entry.getKey(),
                    value != null ? value.getClass().getName() : "null");

            if (value instanceof MultipartFile) {
                MultipartFile file = (MultipartFile) value;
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
                body.add(entry.getKey(), filePart);
            } else {
                String jsonPart;
                if (value instanceof String) {
                    String s = (String) value;
                    String current = s;
                    String normalized = null;
                    for (int i = 0; i < 5; i++) {
                        try {
                            JsonNode node = objectMapper.readTree(current);
                            if (node.isTextual()) {
                                current = node.textValue();
                                continue;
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
                body.add(entry.getKey(), partEntity);
            }
        }

        // Build request headers — skip Content-Type (RestClient sets multipart boundary
        // automatically)
        HttpHeaders httpHeaders = new HttpHeaders();
        if (headers != null) {
            headers.forEach((key, value) -> {
                if (!key.equalsIgnoreCase("Content-Type")) {
                    httpHeaders.set(key, value);
                }
            });
        }

        return restClient.method(method)
                .uri(url)
                .headers(h -> h.addAll(httpHeaders))
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body)
                .retrieve()
                .toEntity(String.class);
    }

    private ResponseEntity<String> handleRegularRequest(String url, Object payload, Map<String, String> headers,
                                                        HttpMethod method) {
        HttpHeaders httpHeaders = new HttpHeaders();
        if (headers != null) {
            headers.forEach(httpHeaders::set);
        }

        var requestSpec = restClient.method(method)
                .uri(url)
                .headers(h -> h.addAll(httpHeaders));

        // Only add body for non-GET/HEAD requests with non-null payload
        if (payload != null && method != HttpMethod.GET && method != HttpMethod.HEAD) {
            requestSpec.body(payload);
        }

        return requestSpec.retrieve().toEntity(String.class);
    }

    // ============================================
    // Convenience methods for common DMS operations
    // ============================================

    /**
     * Upload a file to DMS using org upload endpoint
     *
     * @param file         The file to upload
     * @param fileName     The name of the file
     * @param orgId        Organization ID
     * @param remarks      Remarks for the document
     * @param documentType Document type (e.g., CONTRACT, INVOICE)
     * @param orgType      Organization type (RETAILER, SUPPLIER, LOGISTICS, COMMON)
     * @param authToken    Authorization token
     * @param orgIdForLog  Organization ID for logging
     * @return ResponseEntity with DMS response
     */
    public ResponseEntity<String> uploadToDmsOrg(MultipartFile file, String fileName, Long orgId,
                                                 String remarks, String documentType, String orgType, String authToken, Long orgIdForLog) {
        try {
            String dmsUploadUrl = webConstants.getOrgFileUploadUrl();

            Map<String, Object> dto = new java.util.HashMap<>();
            dto.put("fileName", fileName != null ? fileName : file.getOriginalFilename());
            dto.put("orgId", orgId);
            dto.put("remarks", remarks);
            dto.put("documentType", documentType);
            dto.put("orgType", orgType);

            Map<String, Object> docPayload = new java.util.HashMap<>();
            docPayload.put("dto", dto);
            docPayload.put("file", file);

            Map<String, String> dmsHeaders = new java.util.HashMap<>();
            dmsHeaders.put("Content-Type", MediaType.MULTIPART_FORM_DATA_VALUE);
            if (authToken != null) {
                dmsHeaders.put("Authorization", authToken);
            }

            return coreRestCall(dmsUploadUrl, docPayload, dmsHeaders, HttpMethod.POST, orgIdForLog);
        } catch (Exception e) {
            log.error("Error uploading to DMS org: {}", e.getMessage(), e);
            return new ResponseEntity<>("Error uploading to DMS: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Plain GET of a document URL (e.g. a DMS file URL returned at upload
     * time). No auth headers — mirrors the CMS template-URL fetch pattern.
     */
    public ResponseEntity<String> fetchTextFromUrl(String url) {
        try {
            String body = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(String.class);
            return ResponseEntity.ok(body);
        } catch (RestClientResponseException e) {
            log.warn("Fetch of {} returned {}: {}", url, e.getStatusCode(), e.getResponseBodyAsString());
            return new ResponseEntity<>(e.getResponseBodyAsString(), e.getStatusCode());
        } catch (Exception e) {
            log.error("Error fetching text from URL {}: {}", url, e.getMessage());
            return new ResponseEntity<>("Error fetching from URL: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Get a document from DMS
     *
     * @param documentId  DMS document ID
     * @param authToken   Authorization token
     * @param orgIdForLog Organization ID for logging
     * @return ResponseEntity with DMS response
     */
    public ResponseEntity<String> getFromDms(String documentId, String authToken, Long orgIdForLog) {
        try {
            String dmsGetUrl = webConstants.getDmsServiceUrl() + "/dms/files/org/" + documentId;

            Map<String, String> headers = buildJsonHeaders(authToken);

            return coreRestCall(dmsGetUrl, null, headers, HttpMethod.GET, orgIdForLog);
        } catch (Exception e) {
            log.error("Error getting from DMS: {}", e.getMessage(), e);
            return new ResponseEntity<>("Error getting from DMS: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Delete a document from DMS
     *
     * @param documentId  DMS document ID
     * @param authToken   Authorization token
     * @param orgIdForLog Organization ID for logging
     * @return ResponseEntity with DMS response
     */
    public ResponseEntity<String> deleteFromDms(String documentId, String authToken, Long orgIdForLog) {
        try {
            String dmsDeleteUrl = webConstants.getDmsServiceUrl() + "/dms/files/org/" + documentId;

            Map<String, String> headers = buildJsonHeaders(authToken);

            return coreRestCall(dmsDeleteUrl, null, headers, HttpMethod.DELETE, orgIdForLog);
        } catch (Exception e) {
            log.error("Error deleting from DMS: {}", e.getMessage(), e);
            return new ResponseEntity<>("Error deleting from DMS: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ============================================
    // Convenience HTTP methods for common REST calls
    // ============================================

    /**
     * POST request with JSON body, returning parsed response as Map
     */
    public ResponseEntity<Map<String, Object>> post(String url, Object payload, Map<String, String> headers,
                                                    Long orgId) {
        ResponseEntity<String> response = coreRestCall(url, payload, headers, HttpMethod.POST, orgId);
        Map<String, Object> body = parseJsonResponse(response.getBody());
        return ResponseEntity.status(response.getStatusCode()).body(body);
    }

    /**
     * POST request with JSON body, returning parsed response as specific type
     */
    public <T> ResponseEntity<T> post(String url, Object payload, Map<String, String> headers, Class<T> targetType,
                                      Long orgId) {
        ResponseEntity<String> response = coreRestCall(url, payload, headers, HttpMethod.POST, orgId);
        T body = parseJsonResponse(response.getBody(), targetType);
        return ResponseEntity.status(response.getStatusCode()).body(body);
    }

    /**
     * GET request, returning parsed response as Map
     */
    public ResponseEntity<Map<String, Object>> get(String url, Map<String, String> headers, Long orgId) {
        ResponseEntity<String> response = coreRestCall(url, null, headers, HttpMethod.GET, orgId);
        Map<String, Object> body = parseJsonResponse(response.getBody());
        return ResponseEntity.status(response.getStatusCode()).body(body);
    }

    /**
     * GET request, returning parsed response as specific type
     */
    public <T> ResponseEntity<T> get(String url, Map<String, String> headers, Class<T> targetType, Long orgId) {
        ResponseEntity<String> response = coreRestCall(url, null, headers, HttpMethod.GET, orgId);
        T body = parseJsonResponse(response.getBody(), targetType);
        return ResponseEntity.status(response.getStatusCode()).body(body);
    }

    /**
     * PUT request with JSON body, returning parsed response as Map
     */
    public ResponseEntity<Map<String, Object>> put(String url, Object payload, Map<String, String> headers,
                                                   Long orgId) {
        ResponseEntity<String> response = coreRestCall(url, payload, headers, HttpMethod.PUT, orgId);
        Map<String, Object> body = parseJsonResponse(response.getBody());
        return ResponseEntity.status(response.getStatusCode()).body(body);
    }

    /**
     * PUT request with JSON body, returning parsed response as specific type
     */
    public <T> ResponseEntity<T> put(String url, Object payload, Map<String, String> headers, Class<T> targetType,
                                     Long orgId) {
        ResponseEntity<String> response = coreRestCall(url, payload, headers, HttpMethod.PUT, orgId);
        T body = parseJsonResponse(response.getBody(), targetType);
        return ResponseEntity.status(response.getStatusCode()).body(body);
    }

    /**
     * DELETE request, returning parsed response as Map
     */
    public ResponseEntity<Map<String, Object>> delete(String url, Map<String, String> headers, Long orgId) {
        ResponseEntity<String> response = coreRestCall(url, null, headers, HttpMethod.DELETE, orgId);
        Map<String, Object> body = parseJsonResponse(response.getBody());
        return ResponseEntity.status(response.getStatusCode()).body(body);
    }

    /**
     * DELETE request, returning parsed response as specific type
     */
    public <T> ResponseEntity<T> delete(String url, Map<String, String> headers, Class<T> targetType, Long orgId) {
        ResponseEntity<String> response = coreRestCall(url, null, headers, HttpMethod.DELETE, orgId);
        T body = parseJsonResponse(response.getBody(), targetType);
        return ResponseEntity.status(response.getStatusCode()).body(body);
    }
}