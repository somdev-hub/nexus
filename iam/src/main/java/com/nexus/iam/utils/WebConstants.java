package com.nexus.iam.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import lombok.Data;

@Data
@Component
@PropertySource("classpath:application-urls.properties")
public class WebConstants {

  // ============================================
  // SERVICE BASE URLS
  // ============================================
  @Value("${dms.service.url}")
  private String dmsService;

  @Value("${hr.service.url}")
  private String hrService;

  @Value("${cms.service.url}")
  private String cmsService;

  @Value("${core.service.url}")
  private String coreService;

  @Value("${pms.service.url}")
  private String pmsService;

  @Value("${nexus-buddy.service.url}")
  private String nexusBuddyService;

  // Foundation/root URLs referenced directly by services
  @Value("${core.catalog.browse.url}")
  private String coreCatalogBrowse;

  @Value("${hr.get-payroll-employees.url}")
  private String hrGetPayrollEmployees;

  @Value("${generic.user.id}")
  private String genericUserId;

  @Value("${generic.password}")
  private String genericPassword;

  @Value("${keycloak.server-url:http://localhost:9090}")
  private String keycloakServerUrl;

  @Value("${keycloak.realm:nexus}")
  private String keycloakRealm;

  @Value("${keycloak.client-id:iam-client}")
  private String keycloakClientId;

  @Value("${keycloak.client-secret:}")
  private String keycloakClientSecret;

  @Value("${keycloak.admin-client-id:admin-cli}")
  private String keycloakAdminClientId;

  @Value("${keycloak.admin-client-secret:}")
  private String keycloakAdminClientSecret;

  @Value("${keycloak.admin-grant-type:client_credentials}")
  private String keycloakAdminGrantType;

  @Value("${keycloak.role-client-id:iam-client}")
  private String keycloakRoleClientId;

  @Value("${keycloak.oauth2.client-id:iam-client}")
  private String keycloakOAuth2ClientId;

  @Value("${keycloak.oauth2.client-secret:}")
  private String keycloakOAuth2ClientSecret;

  @Value("${keycloak.oauth2.redirect-uri:http://localhost:3000/auth/callback}")
  private String keycloakOAuth2RedirectUri;

  @Value("${keycloak.oauth2.enabled:true}")
  private boolean keycloakOAuth2Enabled;

  public String getKeycloakAdminUrl() {
    return keycloakServerUrl + "/admin/realms/" + keycloakRealm;
  }

  public String getKeycloakTokenUrl() {
    return keycloakServerUrl + "/realms/" + keycloakRealm + "/protocol/openid-connect/token";
  }

  public String getKeycloakJwksUrl() {
    return keycloakServerUrl + "/realms/" + keycloakRealm + "/protocol/openid-connect/certs";
  }

  public String getKeycloakUserInfoUrl() {
    return keycloakServerUrl + "/realms/" + keycloakRealm + "/protocol/openid-connect/userinfo";
  }

  public String getKeycloakAuthorizationUrl() {
    return keycloakServerUrl + "/realms/" + keycloakRealm + "/protocol/openid-connect/auth";
  }

  public String getKeycloakLogoutUrl() {
    return keycloakServerUrl + "/realms/" + keycloakRealm + "/protocol/openid-connect/logout";
  }

  /**
   * Resolves '#' placeholders in a URL template in order and normalises the result through
   * UriComponentsBuilder.
   */
  public String buildUrl(String template, Object... pathVariables) {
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
