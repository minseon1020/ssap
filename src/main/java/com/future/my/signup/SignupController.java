package com.future.my.signup;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;

@Controller
public class SignupController {

    private final RegisterService registerService;
    private final JavaMailSender mailSender;
    private final com.future.my.system.SystemService systemService;

    public SignupController(RegisterService registerService, JavaMailSender mailSender,
            com.future.my.system.SystemService systemService) {
        this.registerService = registerService;
        this.mailSender = mailSender;
        this.systemService = systemService;
    }

    @Value("${spring.mail.username:}")
    private String fromEmail;

    // ===== 세션 키 (이름 고정) =====
    private static final String SES_EMAIL = "signupEmail";
    private static final String SES_CODE = "signupCode";
    private static final String SES_TIME = "signupCodeTime";
    private static final String SES_VERIFIED = "signupVerified";

    // 5분 만료
    private static final long EXPIRE_MS = 5 * 60 * 1000L;

    private final SecureRandom random = new SecureRandom();

    // ===== 회원가입 화면 =====
    @GetMapping("/signup")
    public String showSignupForm(Model model) {
        model.addAttribute("pageTitle", "SSAP 회원가입 페이지");
        model.addAttribute("registerForm", new RegisterForm());
        model.addAttribute("countries", systemService.getCountrysList());
        return "signup";
    }

    // 1) 인증 이메일 보내기
    @PostMapping(value = "/signup/send-code", produces = "text/plain;charset=UTF-8")
    @ResponseBody
    public String sendCode(@RequestParam("email") String email, HttpSession session) {
        if (email == null)
            return "INVALID";
        email = email.trim();
        if (email.isEmpty())
            return "INVALID";

        // 중복 이메일 체크(이미 가입된 이메일이면 인증 발송 X)
        if (registerService.isDuplicateEmail(email)) {
            return "DUPLICATE";
        }

        // 6자리 인증코드 생성
        String code = String.format("%06d", random.nextInt(1_000_000));

        // 세션 저장
        session.setAttribute(SES_EMAIL, email);
        session.setAttribute(SES_CODE, code);
        session.setAttribute(SES_TIME, System.currentTimeMillis());
        session.setAttribute(SES_VERIFIED, false);

        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(email);
            if (fromEmail != null && !fromEmail.isBlank()) {
                msg.setFrom(fromEmail);
            }
            msg.setSubject("[SSAP] 회원가입 이메일 인증번호");
            msg.setText(
                    "SSAP 회원가입 인증번호입니다.\n\n" +
                            "인증번호: " + code + "\n\n" +
                            "※ 유효시간: 5분");

            mailSender.send(msg);
            return "OK";
        } catch (Exception e) {
            e.printStackTrace();
            return "FAIL";
        }
    }

    // 2) 인증번호 확인
    @PostMapping(value = "/signup/verify-code", produces = "text/plain;charset=UTF-8")
    @ResponseBody
    public String verifyCode(@RequestParam("code") String code, HttpSession session) {
        if (code == null)
            code = "";
        code = code.trim();

        String savedEmail = (String) session.getAttribute(SES_EMAIL);
        String savedCode = (String) session.getAttribute(SES_CODE);
        Long savedTime = (Long) session.getAttribute(SES_TIME);

        if (savedEmail == null || savedCode == null || savedTime == null) {
            return "NO_CODE";
        }

        long now = System.currentTimeMillis();
        if (now - savedTime > EXPIRE_MS) {
            session.setAttribute(SES_VERIFIED, false);
            return "EXPIRED";
        }

        if (!savedCode.equals(code)) {
            session.setAttribute(SES_VERIFIED, false);
            return "MISMATCH";
        }

        // 인증 성공
        session.setAttribute(SES_VERIFIED, true);
        return "OK";
    }

    // 3) 회원가입 처리 (메일 인증 완료 후에만 가입 가능)
    // 가입 성공하면 /login 으로 이동
    @PostMapping("/signup")
    public String doSignup(@ModelAttribute("registerForm") RegisterForm form,
            HttpSession session,
            Model model) {

        model.addAttribute("pageTitle", "SSAP 회원가입 페이지");

        // 기본 검증 (너가 하던 방식 그대로)
        if (form.getEmail() == null || form.getEmail().trim().isEmpty()) {
            model.addAttribute("errorMessage", "이메일을 입력하세요.");
            return "signup";
        }
        if (form.getName() == null || form.getName().trim().isEmpty()) {
            model.addAttribute("errorMessage", "이름을 입력하세요.");
            return "signup";
        }
        if (form.getPassword() == null || form.getPassword().trim().isEmpty()) {
            model.addAttribute("errorMessage", "비밀번호를 입력하세요.");
            return "signup";
        }
        if (form.getPasswordConfirm() == null || form.getPasswordConfirm().trim().isEmpty()) {
            model.addAttribute("errorMessage", "비밀번호 확인을 입력하세요.");
            return "signup";
        }
        if (!form.getPassword().equals(form.getPasswordConfirm())) {
            model.addAttribute("errorMessage", "비밀번호와 비밀번호 확인이 일치하지 않습니다.");
            return "signup";
        }

        String email = form.getEmail().trim();

        // "메일 인증 완료" 서버 체크 (중요)
        Boolean verified = (Boolean) session.getAttribute(SES_VERIFIED);
        String verifiedEmail = (String) session.getAttribute(SES_EMAIL);

        if (!Boolean.TRUE.equals(verified) || verifiedEmail == null || !verifiedEmail.equals(email)) {
            model.addAttribute("errorMessage", "이메일 인증을 먼저 완료해 주세요.");
            return "signup";
        }

        // 중복 체크
        if (registerService.isDuplicateEmail(email)) {
            model.addAttribute("errorMessage", "이미 사용 중인 이메일입니다.");
            return "signup";
        }

        // 저장
        registerService.registerNewUser(form);

        // (선택) 세션 정리
        session.removeAttribute(SES_EMAIL);
        session.removeAttribute(SES_CODE);
        session.removeAttribute(SES_TIME);
        session.removeAttribute(SES_VERIFIED);

        // 회원가입 성공 → 로그인창 이동
        return "redirect:/login";
    }
}
