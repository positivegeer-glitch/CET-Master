package com.cet.util;

import com.cet.security.UserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtil {
    private SecurityUtil() {}

    public static UserPrincipal currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal)) {
            return null;
        }
        return (UserPrincipal) auth.getPrincipal();
    }

    public static Long currentUserId() {
        UserPrincipal u = currentUser();
        return u == null ? null : u.getId();
    }

    public static String currentRole() {
        UserPrincipal u = currentUser();
        return u == null ? null : u.getAuthorities().stream().findFirst().map(a -> a.getAuthority()).orElse(null);
    }
}
