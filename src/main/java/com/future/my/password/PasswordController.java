package com.future.my.password;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class PasswordController {

    private final com.future.my.mapper.CustomerMapper customerMapper;
    private final com.future.my.mail.EmailAuthService emailAuthService;

    public PasswordController(com.future.my.mapper.CustomerMapper customerMapper,
            com.future.my.mail.EmailAuthService emailAuthService) {
        this.customerMapper = customerMapper;
        this.emailAuthService = emailAuthService;
    }

    @GetMapping("/password-reset")
    public String showPasswordPage(Model model) {
        model.addAttribute("passwordForm", new PasswordForm());
        return "password"; // password.html
    }

    @PostMapping("/password-reset")
    public String handlePasswordReset(
            @ModelAttribute("passwordForm") PasswordForm form,
            Model model) {
        String email = form.getEmail();

        if (email == null || email.trim().isEmpty()) {
            model.addAttribute("errorMessage", "이메일 주소를 입력해주세요.");
            return "password";
        }

        com.future.my.customer.Customer customer = customerMapper.selectCustomerByEmail(email);
        if (customer == null) {
            model.addAttribute("errorMessage", "해당 이메일로 가입된 사용자 정보가 없습니다.");
        } else {
            // 임시 비밀번호 생성 (8자리)
            String tempPw = java.util.UUID.randomUUID().toString().substring(0, 8);

            // DB 업데이트 (단순 텍스트 저장. SecurityConfig에서 NoOpPasswordEncoder 사용 중이므로 암호화 불필요)
            customerMapper.updateCustomerPassword(customer.getCustomerId(), tempPw);

            // 실제 이메일 발송
            try {
                emailAuthService.sendTempPassword(email, tempPw);
                model.addAttribute("successMessage", "임시 비밀번호가 가입하신 이메일로 발송되었습니다.\n메일함을 확인해 주세요.");
            } catch (Exception e) {
                e.printStackTrace();
                model.addAttribute("errorMessage", "이메일 발송 중 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.");
            }

            // 콘솔 출력 (로그용 유지)
            System.out.println("=============================================");
            System.out.println("[Password Reset] Email: " + email);
            System.out.println("[Password Reset] Temp PW: " + tempPw);
            System.out.println("=============================================");
        }

        return "password";
    }
}
