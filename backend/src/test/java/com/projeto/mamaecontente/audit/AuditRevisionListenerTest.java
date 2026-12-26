package com.projeto.mamaecontente.audit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AuditRevisionListenerTest {

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void newRevision_shouldExtractActorFromJwtClaims() {
        Jwt jwt = new Jwt(
                "token-value",
                Instant.now(),
                Instant.now().plusSeconds(300),
                Map.of("alg", "RS256"),
                Map.of(
                        "sub", "user-sub-123",
                        "preferred_username", "maria.silva",
                        "name", "Maria Silva"
                )
        );
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, List.of()));

        AuditRevisionEntity rev = new AuditRevisionEntity();
        new AuditRevisionListener().newRevision(rev);

        assertThat(rev.getActorUsername()).isEqualTo("maria.silva");
        assertThat(rev.getActorName()).isEqualTo("Maria Silva");
        assertThat(rev.getActorSub()).isEqualTo("user-sub-123");
    }

    @Test
    void newRevision_shouldFallbackToUsernameWhenNonJwtAuth() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin.local", "N/A", List.of())
        );

        AuditRevisionEntity rev = new AuditRevisionEntity();
        new AuditRevisionListener().newRevision(rev);

        assertThat(rev.getActorUsername()).isEqualTo("admin.local");
        assertThat(rev.getActorName()).isEqualTo("admin.local");
        assertThat(rev.getActorSub()).isNull();
    }

    @Test
    void newRevision_shouldFallbackToSistemaWhenUnauthenticated() {
        SecurityContextHolder.clearContext();

        AuditRevisionEntity rev = new AuditRevisionEntity();
        new AuditRevisionListener().newRevision(rev);

        assertThat(rev.getActorUsername()).isEqualTo("sistema");
        assertThat(rev.getActorName()).isEqualTo("Sistema");
        assertThat(rev.getActorSub()).isNull();
    }
}
