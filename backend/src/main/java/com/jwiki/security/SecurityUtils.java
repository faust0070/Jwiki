package com.jwiki.security;

import com.jwiki.common.Constants;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {

    public static LoginUser getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LoginUser) {
            return (LoginUser) auth.getPrincipal();
        }
        return null;
    }

    public static Long getCurrentUserId() {
        LoginUser user = getCurrentUser();
        return user != null ? user.getUserId() : null;
    }

    public static String getCurrentRole() {
        LoginUser user = getCurrentUser();
        return user != null ? user.getRole() : null;
    }

    public static boolean isAdmin() {
        return Constants.ROLE_ADMIN.equals(getCurrentRole());
    }

    public static boolean isEditorOrAbove() {
        String role = getCurrentRole();
        return Constants.ROLE_ADMIN.equals(role) || Constants.ROLE_EDITOR.equals(role);
    }
}
