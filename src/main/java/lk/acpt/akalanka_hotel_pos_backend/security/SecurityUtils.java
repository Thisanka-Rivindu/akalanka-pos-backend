package lk.acpt.akalanka_hotel_pos_backend.security;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Access to the logged-in user from services (for data-dependent permission rules). */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static AuthUserPrincipal currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthUserPrincipal principal)) {
            throw new AuthenticationCredentialsNotFoundException("Not logged in");
        }
        return principal;
    }

    public static Long currentUserId() {
        return currentUser().getId();
    }

    public static boolean isAdmin() {
        return currentUser().isAdmin();
    }
}
