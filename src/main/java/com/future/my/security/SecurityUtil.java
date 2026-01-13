package com.future.my.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtil {

    private SecurityUtil() {}

    /** 현재 로그인한 사용자의 loginId(=customer.getLogId()) */
    public static String currentLoginId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }

        // ✅ 너 구조에서는 여기 값이 customer.getLogId()로 들어감
        return auth.getName();
    }

    /** ROLE_ADMIN / ROLE_CUSTOMER 같은 권한 보유 여부 */
    public static boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;

        String normalized = role.startsWith("ROLE_") ? role : "ROLE_" + role;

        return auth.getAuthorities().stream()
                .anyMatch(a -> normalized.equals(a.getAuthority()));
    }

    /** 지금 로그인한 사용자가 ADMIN인지 */
    public static boolean isAdmin() {
        return hasRole("ADMIN");
    }
}
