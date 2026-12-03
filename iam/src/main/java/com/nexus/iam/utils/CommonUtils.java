package com.nexus.iam.utils;

import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.iam.security.AuthenticationUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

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
}
