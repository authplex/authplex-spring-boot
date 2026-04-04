package com.authplex.demo.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class AuthPlexJwtConverterTest {

    private AuthPlexJwtConverter converter;

    @BeforeEach
    void setUp() {
        converter = new AuthPlexJwtConverter();
    }

    @Test
    void shouldMapRolesToRolePrefixedAuthorities() {
        Jwt jwt = buildJwt(Map.of(
                "roles", List.of("admin", "user"),
                "sub", "user-123"
        ));

        AbstractAuthenticationToken token = converter.convert(jwt);

        assertNotNull(token);
        Set<String> authorities = token.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        assertTrue(authorities.contains("ROLE_admin"));
        assertTrue(authorities.contains("ROLE_user"));
    }

    @Test
    void shouldMapPermissionsToDirectAuthorities() {
        Jwt jwt = buildJwt(Map.of(
                "permissions", List.of("data:read", "data:write"),
                "sub", "user-123"
        ));

        AbstractAuthenticationToken token = converter.convert(jwt);

        assertNotNull(token);
        Set<String> authorities = token.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        assertTrue(authorities.contains("data:read"));
        assertTrue(authorities.contains("data:write"));
    }

    @Test
    void shouldCombineRolesAndPermissions() {
        Jwt jwt = buildJwt(Map.of(
                "roles", List.of("super_admin"),
                "permissions", List.of("data:read", "users:manage"),
                "sub", "user-456"
        ));

        AbstractAuthenticationToken token = converter.convert(jwt);

        assertNotNull(token);
        Collection<GrantedAuthority> authorities = token.getAuthorities();
        assertEquals(3, authorities.size());

        Set<String> authorityStrings = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        assertTrue(authorityStrings.contains("ROLE_super_admin"));
        assertTrue(authorityStrings.contains("data:read"));
        assertTrue(authorityStrings.contains("users:manage"));
    }

    @Test
    void shouldHandleMissingRolesAndPermissions() {
        Jwt jwt = buildJwt(Map.of("sub", "user-789"));

        AbstractAuthenticationToken token = converter.convert(jwt);

        assertNotNull(token);
        assertTrue(token.getAuthorities().isEmpty());
    }

    @Test
    void shouldSetSubjectAsName() {
        Jwt jwt = buildJwt(Map.of("sub", "user-abc"));

        AbstractAuthenticationToken token = converter.convert(jwt);

        assertNotNull(token);
        assertEquals("user-abc", token.getName());
    }

    private Jwt buildJwt(Map<String, Object> claims) {
        Jwt.Builder builder = Jwt.withTokenValue("mock-token")
                .header("alg", "RS256")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600));

        claims.forEach(builder::claim);

        return builder.build();
    }
}
