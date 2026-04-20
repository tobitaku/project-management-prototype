package com.iufallstudie.pm.common.security;

import com.iufallstudie.pm.user.domain.UserRole;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

public final class CurrentUser {

    private CurrentUser() {
    }

    public static Optional<PmUserDetails> principal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return Optional.empty();
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof PmUserDetails pm) {
            return Optional.of(pm);
        }
        return Optional.empty();
    }

    public static UUID id() {
        return principal()
                .map(PmUserDetails::getId)
                .orElseThrow(() -> new IllegalStateException("Keine Authentifizierung im SecurityContext"));
    }

    public static UserRole role() {
        return principal()
                .map(PmUserDetails::getRole)
                .orElseThrow(() -> new IllegalStateException("Keine Authentifizierung im SecurityContext"));
    }
}
