package com.future.my.security;

import com.future.my.customer.Customer;
import com.future.my.login.LoginService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.Collection;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final LoginService loginService;

    // LoginService를 주입받아 DB에서 사용자 정보를 가져올 수 있게 합니다.
    public CustomAuthenticationSuccessHandler(LoginService loginService) {
        this.loginService = loginService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        System.out.println(">>> Login Success for: " + authentication.getName());

        // 1. Spring Security가 인증한 사용자의 아이디(Username)를 가져옵니다.
        String loginId = authentication.getName();

        // 2. DB에서 해당 아이디를 가진 실제 Customer 객체를 조회합니다.
        Customer customer = loginService.findByLoginId(loginId);

        if (customer != null) {
            System.out.println(">>> Saving user to session: " + customer.getName());
            // 3. [핵심] 기존 화면들이 사용하는 "loginCustomer"라는 이름으로 Customer 객체를 세션에 저장합니다.
            request.getSession().setAttribute("loginCustomer", customer);
        } else {
            System.out.println(">>> Error: Customer not found in DB after authentication success!");
        }

        // 4. 권한에 따른 페이지 이동 로직
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        for (GrantedAuthority authority : authorities) {
            // ROLE_ADMIN 권한이 있다면 관리자 대시보드로 이동
            if (authority.getAuthority().equals("ROLE_ADMIN")) {
                System.out.println(">>> Redirecting to Admin Dashboard");
                response.sendRedirect("/admin/dashboard?loginSuccess=true");
                return;
            }
        }

        // 일반 유저는 홈으로 이동
        System.out.println(">>> Redirecting to /home");
        response.sendRedirect("/home");
    }
}