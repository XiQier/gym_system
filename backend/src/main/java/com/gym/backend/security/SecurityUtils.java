package com.gym.backend.security;

import com.gym.backend.domain.Member;
import com.gym.backend.domain.UserRole;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {
    private SecurityUtils() {
    }

    public static Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            return null;
        }
        try {
            return Long.valueOf(auth.getName());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static UserRole getCurrentRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        return auth.getAuthorities().stream()
                .map(granted -> granted.getAuthority())
                .filter(role -> role.startsWith("ROLE_"))
                .map(role -> role.replace("ROLE_", ""))
                .map(UserRole::valueOf)
                .findFirst()
                .orElse(null);
    }

    public static boolean isAdmin() {
        return getCurrentRole() == UserRole.ADMIN;
    }

    public static boolean isCoach() {
        return getCurrentRole() == UserRole.COACH;
    }

    public static boolean isMember() {
        return getCurrentRole() == UserRole.MEMBER;
    }

    public static void assertCanAccessMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("会员不存在");
        }
        if (isAdmin()) {
            return;
        }
        if (isCoach()) {
            throw new IllegalArgumentException("无权限访问该会员");
        }
        if (isMember()) {
            Long memberUserId = member.getUserId();
            if (memberUserId == null || !memberUserId.equals(getCurrentUserId())) {
                throw new IllegalArgumentException("无权限访问该会员");
            }
            return;
        }
        throw new IllegalArgumentException("无权限访问该会员");
    }
}
