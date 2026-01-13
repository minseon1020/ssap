package com.future.my.config;

import com.future.my.security.CustomAuthenticationSuccessHandler;
import com.future.my.security.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        private final CustomAuthenticationSuccessHandler successHandler;
        private final CustomUserDetailsService userDetailsService;

        public SecurityConfig(CustomAuthenticationSuccessHandler successHandler,
                        CustomUserDetailsService userDetailsService) {
                this.successHandler = successHandler;
                this.userDetailsService = userDetailsService;
        }

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
                http
                                .csrf(csrf -> csrf.disable()) // 개발 편의상 비활성화
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/admin/**").hasRole("ADMIN")
                                                .requestMatchers("/", "/login", "/signup/**", "/password-reset/**",
                                                                "/css/**", "/js/**", "/img/**", "/images/**",
                                                                "/video/**",
                                                                "/favicon.ico",
                                                                "/map", "/home", "/map/**", "/ai/**", "/solar/**")
                                                .permitAll()
                                                .anyRequest().authenticated())
                                .formLogin(form -> form
                                                .loginPage("/login")
                                                .loginProcessingUrl("/login") // HTML form의 action
                                                .usernameParameter("loginId") // HTML input의 name
                                                .passwordParameter("password") // HTML input의 name
                                                .successHandler(successHandler)
                                                .permitAll())
                                .logout(logout -> logout
                                                .logoutUrl("/logout")
                                                .logoutSuccessUrl("/")
                                                .invalidateHttpSession(true));

                return http.build();
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
                // DB 비밀번호가 암호화되어 있지 않은 경우 사용
                return NoOpPasswordEncoder.getInstance();
        }
}