package com.nexus.iam.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.iam.entities.Logs;
import com.nexus.iam.exception.ServiceLevelException;
import com.nexus.iam.repository.LogsRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;

@Service
@RequiredArgsConstructor
public class Logger {

    private final LogsRepo logsRepo;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Save logs to database Handles both request and response objects Serializes objects to JSON if
     * they're not already serialized
     *
     * @param requestUrl The API endpoint URL
     * @param httpMethod The HTTP method (GET, POST, PUT, DELETE, etc.)
     * @param httpStatus The HTTP response status code
     * @param request    The request body (can be a DTO object or String)
     * @param response   The response body (can be any object or String)
     * @param userId     The ID of the document (if available)
     */
    public void saveLogs(
            String requestUrl,
            HttpMethod httpMethod,
            HttpStatus httpStatus,
            Object request,
            Object response,
            Long userId) {
        try {
            Logs log = new Logs();
            log.setRequestUrl(requestUrl);
            log.setHttpMethod(httpMethod.name());
            log.setRequest(serializeObject(request));
            log.setResponse(serializeObject(response));
            log.setResponseStatus(httpStatus.value());
            log.setUserId(userId != null ? userId : 0L);
            log.setCreatedOn(new Timestamp(System.currentTimeMillis()));
            logsRepo.save(log);
        } catch (Exception e) {
            throw new ServiceLevelException(
                    "Logger",
                    "Failed to save logs",
                    "saveLogs",
                    e.getClass().getSimpleName(),
                    e.getLocalizedMessage());
        }
    }

    /**
     * Helper method to serialize objects to JSON If object is already a String, returns it as-is
     * Otherwise, serializes the object to JSON
     *
     * @param obj The object to serialize
     * @return JSON string or null if object is null
     */
    private String serializeObject(Object obj) {
        if (obj == null) {
            return null;
        }

        // If already a string, validate it is JSON before returning as-is.
        // The request/response columns are jsonb, so a non-JSON string (e.g. a
        // JWT fragment like "{sub...") would fail the insert with
        // "invalid input syntax for type json".
        if (obj instanceof String text) {
            String trimmed = text.trim();
            if (trimmed.isEmpty()) {
                return null;
            }
            try {
                objectMapper.readTree(trimmed);
                return trimmed; // already valid JSON
            } catch (Exception notJson) {
                // Wrap non-JSON strings as a JSON string so the jsonb insert succeeds
                try {
                    return objectMapper.writeValueAsString(text);
                } catch (JsonProcessingException e) {
                    return "\"[unserializable string]\"";
                }
            }
        }

        // Otherwise, serialize to JSON
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException ex) {
            // Never fall back to toString() for a jsonb column - it is not valid JSON
            // (e.g. "{file=[...]}" for uploads). Store a JSON placeholder instead.
            try {
                return objectMapper.writeValueAsString("[unserializable payload omitted]");
            } catch (JsonProcessingException e) {
                return "[]";
            }
        }
    }
}
