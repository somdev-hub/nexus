package com.nexus.nexusbuddy.security;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

/**
 * Maps Keycloak realm and client roles to Spring Security authorities.
 *
 * <p>The default converter only maps {@code scope}/{@code scp} claims, so a {@code client_credentials}
 * token would carry no {@code ROLE_*} authority even when its service account owns the realm role.
 * This converter reads {@code realm_access.roles} (and every {@code resource_access.*.roles}) and
 * prefixes them with {@code ROLE_}, which is what {@code hasAuthority("ROLE_INTERNAL_SERVICE")}
 * expects.
 */
public class KeycloakRoleAuthoritiesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private final JwtGrantedAuthoritiesConverter scopeConverter = new JwtGrantedAuthoritiesConverter();

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        List<GrantedAuthority> authorities = new ArrayList<>(scopeConverter.convert(jwt));

        addRoles(authorities, jwt.getClaimAsMap("realm_access"));

        Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
        if (resourceAccess != null) {
            for (Object value : resourceAccess.values()) {
                if (value instanceof Map<?, ?> client) {
                    addRoles(authorities, client);
                }
            }
        }
        return authorities;
    }

    private void addRoles(List<GrantedAuthority> authorities, Map<?, ?> access) {
        if (access == null) {
            return;
        }
        Object roles = access.get("roles");
        if (roles instanceof Collection<?> collection) {
            for (Object role : collection) {
                if (role != null) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
                }
            }
        }
    }
}
