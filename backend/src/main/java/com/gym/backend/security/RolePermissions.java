package com.gym.backend.security;

import com.gym.backend.domain.UserRole;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class RolePermissions {
    private static final Map<UserRole, Set<Permission>> PERMISSIONS;

    static {
        Map<UserRole, Set<Permission>> permissions = new HashMap<>();
        permissions.put(UserRole.ADMIN, EnumSet.of(
                Permission.MEMBER_READ,
                Permission.MEMBER_WRITE,
                Permission.MEASUREMENT_READ,
                Permission.MEASUREMENT_WRITE,
                Permission.PLAN_READ,
                Permission.PLAN_WRITE,
                Permission.REPORT_READ
        ));
        permissions.put(UserRole.COACH, EnumSet.of(
                Permission.MEMBER_READ,
                Permission.MEMBER_WRITE,
                Permission.MEASUREMENT_READ,
                Permission.MEASUREMENT_WRITE,
                Permission.PLAN_READ,
                Permission.PLAN_WRITE,
                Permission.REPORT_READ
        ));
        permissions.put(UserRole.MEMBER, EnumSet.of(
                Permission.MEMBER_READ,
                Permission.MEASUREMENT_READ,
                Permission.PLAN_READ,
                Permission.REPORT_READ
        ));
        PERMISSIONS = Collections.unmodifiableMap(permissions);
    }

    private RolePermissions() {
    }

    public static Set<Permission> getPermissions(UserRole role) {
        return PERMISSIONS.getOrDefault(role, EnumSet.noneOf(Permission.class));
    }
}
