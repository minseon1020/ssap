package com.future.my.security;

import com.future.my.customer.Customer;
import com.future.my.login.LoginService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final LoginService loginService;

    public CustomUserDetailsService(LoginService loginService) {
        this.loginService = loginService;
    }

    @Override
    public UserDetails loadUserByUsername(String loginId) throws UsernameNotFoundException {
        System.out.println(">>> Load user by username: " + loginId);
        // 1. DB에서 사용자 조회 (파라미터 이름 loginId는 그대로 써도 무방합니다)
        Customer customer = loginService.findByLoginId(loginId);

        if (customer == null) {
            System.out.println(">>> User not found in DB: " + loginId);
            throw new UsernameNotFoundException("존재하지 않는 사용자입니다: " + loginId);
        }

        // 2. 권한 설정 (roleId가 Integer이므로 null 체크를 해주는 것이 안전합니다)
        String role = (customer.getRoleId() != null && customer.getRoleId() == 0) ? "ADMIN" : "CUSTOMER";
        System.out.println(">>> User found: " + customer.getName() + ", Role: " + role);

        // 3. 필드명에 맞춰서 수정: getLogId(), getLogPass() 호출
        return User.builder()
                .username(customer.getLogId()) // loginId -> logId로 변경
                .password(customer.getLogPass()) // password -> logPass로 변경
                .roles(role)
                .build();
    }
}