package com.nexus.iam.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.iam.security.AuthenticationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommonUtils {

    private final AuthenticationUtil authenticationUtil;

    public String jsonValidator(String jsonString) {
        if (ObjectUtils.isEmpty(jsonString)) {
            return "{}";
        }
        JsonNode jsonNode;
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            jsonNode = objectMapper.readTree(jsonString);
        } catch (JsonProcessingException ex) {
            jsonNode = objectMapper.createObjectNode().put("message", jsonString);
        }
        try {
            return objectMapper.writeValueAsString(jsonNode);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    public Map<String, String> buildJsonHeaders(String authToken) {
        return authenticationUtil.buildJsonHeaders(authToken);
    }

    public Map<String, String> buildMultipartHeaders(String authToken) {
        return authenticationUtil.buildMultipartHeaders(authToken);
    }

    /**
     * Resolves '#' placeholders in a URL template in order and normalises the result through
     * UriComponentsBuilder.
     */
    public static String buildUrl(String template, Object... pathVariables) {
        String resolved = template;
        for (Object value : pathVariables) {
            int index = resolved.indexOf('#');
            if (index < 0) {
                break;
            }
            resolved = resolved.substring(0, index) + value + resolved.substring(index + 1);
        }
        return UriComponentsBuilder.fromUriString(resolved).build(true).toUriString();
    }
}
