package com.future.my.settings;

import com.future.my.customer.Customer;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Controller
public class SettingsController {

    private final SettingsService settingsService;
    private final com.future.my.system.SystemService systemService;

    public SettingsController(SettingsService settingsService, com.future.my.system.SystemService systemService) {
        this.settingsService = settingsService;
        this.systemService = systemService;
    }

    @GetMapping("/settings")
    public String settingsPage(HttpSession session, Model model) {
        Customer loginCustomer = (Customer) session.getAttribute("loginCustomer");
        if (loginCustomer == null)
            return "redirect:/login";

        SettingsForm form = new SettingsForm();
        form.setLogId(loginCustomer.getLogId());
        form.setName(loginCustomer.getName());
        form.setCountry(loginCustomer.getAlpha2()); // DB의 국가 코드(ALPHA2) 세팅

        model.addAttribute("settingsForm", form);
        model.addAttribute("passwordChangeForm", new PasswordChangeForm());
        model.addAttribute("pageTitle", "개인정보 관리");

        // 국가 목록 로드
        model.addAttribute("countries", systemService.getCountrysList());

        return "settings";
    }

    // 정보 수정(이름/국가 + 현재비밀번호 확인)
    @PostMapping("/settings/update")
    public String updateProfile(
            @ModelAttribute("settingsForm") SettingsForm form,
            HttpSession session,
            Model model) {
        Customer loginCustomer = (Customer) session.getAttribute("loginCustomer");
        if (loginCustomer == null)
            return "redirect:/login";

        model.addAttribute("pageTitle", "개인정보 관리");
        model.addAttribute("passwordChangeForm", new PasswordChangeForm());
        model.addAttribute("countries", systemService.getCountrysList());

        // 검증
        if (form.getName() == null || form.getName().trim().isEmpty()) {
            model.addAttribute("errorMessage", "이름을 입력해 주세요.");
            return "settings";
        }
        if (form.getCurrentPassword() == null || form.getCurrentPassword().trim().isEmpty()) {
            model.addAttribute("errorMessage", "정보 수정하려면 현재 비밀번호를 입력해 주세요.");
            return "settings";
        }

        // 현재비번 확인
        Customer verified = settingsService.verifyPassword(loginCustomer.getLogId(), form.getCurrentPassword());
        if (verified == null) {
            model.addAttribute("errorMessage", "현재 비밀번호가 올바르지 않습니다.");
            return "settings";
        }

        // 이름 및 국가 DB 반영
        settingsService.updateProfile(loginCustomer.getCustomerId(), form.getName().trim(), form.getCountry());

        // 세션도 갱신
        loginCustomer.setName(form.getName().trim());
        loginCustomer.setAlpha2(form.getCountry());
        session.setAttribute("loginCustomer", loginCustomer);

        // 다시 화면용 값 세팅
        form.setLogId(loginCustomer.getLogId());
        model.addAttribute("successMessage", "정보가 수정되었습니다.");
        return "settings";
    }

    // 비밀번호 변경(현재비번 확인 + 새 비번 저장)
    @PostMapping("/settings/password")
    public String changePassword(
            @ModelAttribute("passwordChangeForm") PasswordChangeForm pwForm,
            HttpSession session,
            Model model) {
        Customer loginCustomer = (Customer) session.getAttribute("loginCustomer");
        if (loginCustomer == null)
            return "redirect:/login";

        model.addAttribute("pageTitle", "개인정보 관리");

        // settingsForm도 같이 다시 채워줘야 settings.html에서 에러 안남
        SettingsForm settingsForm = new SettingsForm();
        settingsForm.setLogId(loginCustomer.getLogId());
        settingsForm.setName(loginCustomer.getName());
        settingsForm.setCountry(loginCustomer.getAlpha2());
        model.addAttribute("settingsForm", settingsForm);
        model.addAttribute("countries", systemService.getCountrysList());

        if (pwForm.getCurrentPassword() == null || pwForm.getCurrentPassword().trim().isEmpty()) {
            model.addAttribute("errorMessage", "비밀번호 변경하려면 현재 비밀번호를 입력해 주세요.");
            return "settings";
        }
        if (pwForm.getNewPassword() == null || pwForm.getNewPassword().trim().isEmpty()) {
            model.addAttribute("errorMessage", "새 비밀번호를 입력해 주세요.");
            return "settings";
        }
        if (!pwForm.getNewPassword().equals(pwForm.getNewPasswordConfirm())) {
            model.addAttribute("errorMessage", "새 비밀번호와 확인이 일치하지 않습니다.");
            return "settings";
        }

        Customer verified = settingsService.verifyPassword(loginCustomer.getLogId(), pwForm.getCurrentPassword());
        if (verified == null) {
            model.addAttribute("errorMessage", "현재 비밀번호가 올바르지 않습니다.");
            return "settings";
        }

        settingsService.changePassword(loginCustomer.getCustomerId(), pwForm.getNewPassword());

        // 세션 갱신(필요시)
        loginCustomer.setLogPass(pwForm.getNewPassword());
        session.setAttribute("loginCustomer", loginCustomer);

        model.addAttribute("successMessage", "비밀번호가 변경되었습니다.");
        // 폼 리셋
        model.addAttribute("passwordChangeForm", new PasswordChangeForm());
        return "settings";
    }

    // 회원 탈퇴
    @PostMapping("/settings/withdraw")
    public String withdraw(HttpSession session) {
        Customer loginCustomer = (Customer) session.getAttribute("loginCustomer");
        if (loginCustomer != null) {
            settingsService.withdraw(loginCustomer.getCustomerId());
            session.invalidate(); // 세션 무효화
        }
        return "redirect:/?withdraw=true";
    }

    // 프로필 이미지 업로드 (AJAX)
    @PostMapping("/settings/profile/upload")
    @ResponseBody
    public Map<String, Object> uploadProfileImage(
            @RequestParam("profileFile") MultipartFile file,
            HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Customer loginCustomer = (Customer) session.getAttribute("loginCustomer");

        if (loginCustomer == null) {
            response.put("success", false);
            response.put("message", "로그인이 필요합니다.");
            return response;
        }

        if (file.isEmpty()) {
            response.put("success", false);
            response.put("message", "파일이 비어있습니다.");
            return response;
        }

        try {
            // 저장 경로 설정: 프로젝트 하위의 uploads/profile 폴더
            String uploadBaseDir = System.getProperty("user.dir") + File.separator + "uploads" + File.separator
                    + "profile" + File.separator;
            File dir = new File(uploadBaseDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 파일명 생성 (UUID 사용)
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String savedFilename = UUID.randomUUID().toString() + extension;

            // 파일 물리적 저장
            File dest = new File(uploadBaseDir + savedFilename);
            file.transferTo(dest);

            // DB 경로 저장용 URL (ResourceHandler에서 매핑할 경로)
            String profileUrl = "/uploads/profile/" + savedFilename;
            settingsService.updateProfileImage(loginCustomer.getCustomerId(), profileUrl);

            // 세션 갱신
            loginCustomer.setProfileImg(profileUrl);
            session.setAttribute("loginCustomer", loginCustomer);

            response.put("success", true);
            response.put("profileUrl", profileUrl);
        } catch (IOException e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "파일 서버 저장 중 오류가 발생했습니다.");
        }

        return response;
    }
}
