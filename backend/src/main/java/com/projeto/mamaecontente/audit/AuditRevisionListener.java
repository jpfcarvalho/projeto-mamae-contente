package com.projeto.mamaecontente.audit;

import org.hibernate.envers.RevisionListener;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

public class AuditRevisionListener implements RevisionListener {

    @Override
    public void newRevision(Object revisionEntity) {
        if (!(revisionEntity instanceof AuditRevisionEntity rev)) {
            return;
        }
        ActorInfo actor = resolveCurrentActor();
        rev.setActorUsername(actor.username());
        rev.setActorName(actor.displayName());
        rev.setActorSub(actor.subject());
    }

    public static ActorInfo resolveCurrentActor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return new ActorInfo("sistema", "Sistema", null);
        }

        Object principal = auth.getPrincipal();
        if (principal instanceof Jwt jwt) {
            String username = firstNonBlank(jwt.getClaimAsString("preferred_username"), jwt.getSubject(), "sistema");
            String name = firstNonBlank(jwt.getClaimAsString("name"), username);
            return new ActorInfo(username, name, jwt.getSubject());
        }

        String name = firstNonBlank(auth.getName(), "sistema");
        if ("anonymousUser".equals(name)) {
            return new ActorInfo("sistema", "Sistema", null);
        }
        return new ActorInfo(name, name, null);
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                return v.trim();
            }
        }
        return "sistema";
    }

    public record ActorInfo(String username, String displayName, String subject) {}
}
