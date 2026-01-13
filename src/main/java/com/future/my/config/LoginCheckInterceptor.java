package com.future.my.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginCheckInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        HttpSession session = request.getSession();

        // 세션에 로그인 정보가 없으면
        if (session.getAttribute("loginCustomer") == null) {

            // 현재 요청 URL을 구함
            String requestURI = request.getRequestURI();
            String query = request.getQueryString();

            if (StringUtils.hasText(query)) {
                requestURI += "?" + query;
            }

            // 로그인 페이지로 리다이렉트 (redirectURL 파라미터 포함)
            response.sendRedirect("/login?redirectURL=" + requestURI);
            return false;
        }

        return true;
    }
}
