package com.future.my.login;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class LoginController {

    /**
     * 로그인 폼 이동
     * 
     * @param redirectURL    서버(.r91)에서 추가된 기능: 로그인 후 되돌아갈 주소
     * @param authentication Spring Security 인증 객체
     */
    @GetMapping("/login")
    public String loginForm(
            @RequestParam(value = "redirectURL", defaultValue = "/") String redirectURL,
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model,
            Authentication authentication) {

        // 1. 이미 로그인된 상태라면 홈으로 리다이렉트 (Security 방식)
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/home";
        }

        // 2. 에러 또는 로그아웃 메시지 처리
        if (error != null) {
            model.addAttribute("errorMessage", "아이디 또는 비밀번호가 올바르지 않습니다.");
        }
        if (logout != null) {
            model.addAttribute("successMessage", "성공적으로 로그아웃되었습니다.");
        }

        // 3. 뷰에서 필요한 데이터 전달
        model.addAttribute("pageTitle", "SSAP 로그인 페이지");
        model.addAttribute("loginForm", new LoginForm());
        model.addAttribute("redirectURL", redirectURL); // r91에서 추가된 파라미터 유지

        return "login";
    }

    // [디버깅] 스프링 시큐리티가 가로채야 할 POST /login이 컨트롤러로 오는지 확인
    @PostMapping("/login")
    @ResponseBody
    public String loginPostDebug() {
        System.out.println(">>> Critical Error: POST /login reached LoginController!");
        return "Critical Error: Spring Security failed to intercept POST /login. Check SecurityConfig.";
    }
}