
package com.future.my.system;

import com.future.my.customer.Customer;
import jakarta.servlet.http.HttpSession;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/system")
public class SystemController {

    private final SystemService systemService;
    private final com.future.my.home.service.HomeService homeService;

    public SystemController(SystemService systemService, com.future.my.home.service.HomeService homeService) {
        this.systemService = systemService;
        this.homeService = homeService;
    }

    // 시스템 관리 페이지: GET /system
    @GetMapping("")
    public String systemPage(Model model, HttpSession session) {
        Customer loginUser = (Customer) session.getAttribute("loginCustomer");
        if (loginUser == null) {
            return "redirect:/login";
        }

        // 로그인된 사용자의 시스템 목록 조회
        List<CustSysDto> systems = systemService.getSystemsList(loginUser.getCustomerId());
        model.addAttribute("systems", systems);
        model.addAttribute("allSystems", systems); // 호환성을 위해 둘 다 제공

        return "system/system";
    }

    // 등록 페이지: GET /system/register
    @GetMapping("/register")
    public String registerPage(Model model, HttpSession session,
            @RequestParam(value = "lat", required = false) Double lat,
            @RequestParam(value = "lon", required = false) Double lon,
            @RequestParam(value = "country", required = false) String country,
            @RequestParam(value = "zipcode", required = false) String zipcode) {
        // 로그인 체크
        if (session.getAttribute("loginCustomer") == null) {
            return "redirect:/login";
        }
        
        
        System.out.println(session.getAttribute("loginCustomer"));

        // 1) 제조사 목록 (MF_ID, MF_NAME)
        model.addAttribute("manufacturers", systemService.getPanelManufacturers());
        // 2) 패널 모델 목록: 처음엔 빈 리스트 (AJAX로 제조사 선택 시 로딩)
        model.addAttribute("panelTypes", List.of());

        // 국가 목록 로드
        model.addAttribute("countries", systemService.getCountrysList());

        // th:object 바인딩용 폼 객체 필수
        Customer customer = (Customer)session.getAttribute("loginCustomer");
        SystemRegisterForm form = new SystemRegisterForm();
        form.setUserKey(customer.getCustomerId()); // 임시
        form.setCountry("South Korea");

        // Auto-fill coordinates and address info if provided
        if (lat != null)
            form.setLat(lat);
        if (lon != null)
            form.setLon(lon);
        if (country != null && !country.isEmpty())
            form.setCountry(country);
        if (zipcode != null && !zipcode.isEmpty())
            form.setPostalCode(zipcode);

        model.addAttribute("systemRegisterForm", form);

        return "system/system_register"; // templates/system/system_register.html
    }

    // [AJAX] 제조사 ID에 따른 패널 목록 반환
    @GetMapping("/api/panels")
    @ResponseBody
    public List<String> getPanelModels(@RequestParam("mfId") String mfId) {
        return systemService.getPanelModels(mfId);
    }

    // 상세 페이지: GET /system/detail/{id}
    @GetMapping("/detail/{id}")
    public String systemDetail(@PathVariable("id") String custSysId, Model model, HttpSession session) {
        if (session.getAttribute("loginCustomer") == null) {
            return "redirect:/login";
        }

        CustSysDetailDto system = systemService.getSystemDetail(custSysId);
        model.addAttribute("system", system);

        return "system/system_detail";
    }

    // 발전량 관리 페이지: GET /system/power/{id}
    @GetMapping("/power/{id}")
    public String powerGeneration(@PathVariable("id") String custSysId, Model model, HttpSession session) {
        Customer loginUser = (Customer) session.getAttribute("loginCustomer");
        if (loginUser == null) {
            return "redirect:/login";
        }

        // 1. 해당 시스템 상세 정보 조회
        CustSysDetailDto system = systemService.getSystemDetail(custSysId);

        // 시스템이 없거나 권한이 없는 경우 처리
        if (system == null) {
            return "redirect:/system";
        }

        // 보안 체크: 로그인한 사용자와 시스템 소유자가 일치하는지 확인 (공백 제거 적용)
        if (!system.getCustId().trim().equals(loginUser.getCustomerId().trim())) {
            return "redirect:/system";
        }

        model.addAttribute("system", system);

        // 2. 발전량 리스트 가져오기
        List<DailyLogVO> logs = systemService.getDailyLogList(custSysId);
        model.addAttribute("dailyLogs", logs);

        // 3. 사용자의 전체 시스템 목록 추가 (드롭다운 전환용)
        // [핵심] 대시보드와 동일한 HomeService를 사용하여 리스트 누락 문제를 완벽히 해결합니다.
        List<com.future.my.map.vo.CustSysVO> verifiedSystems = homeService.getSystemList(loginUser.getCustomerId());
        model.addAttribute("allSystems", verifiedSystems);
        model.addAttribute("systems", verifiedSystems);

        return "system/system_power";
    }

    // 등록 처리: POST /system/register
    @PostMapping("/register")
    public String registerSubmit(@ModelAttribute("systemRegisterForm") SystemRegisterForm form,
            HttpSession session) {
        Customer loginCustomer = (Customer) session.getAttribute("loginCustomer");
        if (loginCustomer == null) {
            return "redirect:/login";
        }

        try {
            // 세션의 사용자 ID 주입
            form.setCustId(loginCustomer.getCustomerId());

            // 기본값 처리 (DB Not Null 또는 Type 에러 방지)
            if (form.getPanelCount() == null)
                form.setPanelCount(0);
            if (form.getLat() == null)
                form.setLat(0.0);
            if (form.getLon() == null)
                form.setLon(0.0);
            if (form.getInstallDate() == null)
                form.setInstallDate(java.time.LocalDate.now());
            if (form.getCountry() == null || form.getCountry().isEmpty())
                form.setCountry("KR");

            // DB 등록
            systemService.registerSystem(form);
        } catch (Exception e) {
            e.printStackTrace();
            // 에러 발생 시 로그 찍고 다시 등록 페이지로 (가능하면 에러 메시지 전달)
            return "redirect:/system/register?error=true";
        }

        return "redirect:/system";
    }

    // 발전량 등록 처리: POST /system/power/register
    @PostMapping("/power/register")
    public String registerPowerLog(@ModelAttribute DailyLogVO dailyLog, HttpSession session) {
        if (session.getAttribute("loginCustomer") == null) {
            return "redirect:/login";
        }

        // 실제 DB 등록 실행
        systemService.registerDailyLog(dailyLog);

        return "redirect:/system/power/" + dailyLog.getCustSysId();
    }

    // 발전량 삭제 처리: POST /system/power/delete
    @PostMapping("/power/delete")
    public String deletePowerLog(@RequestParam("dailyLogId") String dailyLogId,
            @RequestParam("custSysId") String custSysId,
            HttpSession session) {
        if (session.getAttribute("loginCustomer") == null) {
            return "redirect:/login";
        }

        systemService.deleteDailyLog(dailyLogId);

        return "redirect:/system/power/" + custSysId;
    }

    // 시스템 삭제 처리: POST /system/delete
    @PostMapping("/delete")
    public String deleteSystem(@RequestParam("custSysId") String custSysId, HttpSession session) {
        if (session.getAttribute("loginCustomer") == null) {
            return "redirect:/login";
        }

        systemService.deleteSystem(custSysId);

        return "redirect:/system";
    }

    // 수정 페이지 이동: GET /system/edit/{id}
    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable("id") String custSysId, Model model, HttpSession session) {
        if (session.getAttribute("loginCustomer") == null) {
            return "redirect:/login";
        }

        SystemRegisterForm form = systemService.getSystemRegisterForm(custSysId);
        if (form == null) {
            return "redirect:/system";
        }

        // 공통 데이터 로드
        model.addAttribute("manufacturers", systemService.getPanelManufacturers());
        model.addAttribute("panelTypes", List.of());
        model.addAttribute("countries", systemService.getCountrysList());

        model.addAttribute("systemRegisterForm", form);
        model.addAttribute("isEditMode", true);

        return "system/system_register";
    }

    // 수정 처리: POST /system/edit
    @PostMapping("/edit")
    public String editSubmit(@ModelAttribute("systemRegisterForm") SystemRegisterForm form, HttpSession session) {
        if (session.getAttribute("loginCustomer") == null) {
            return "redirect:/login";
        }

        try {
            if (form.getPanelCount() == null)
                form.setPanelCount(0);
            if (form.getLat() == null)
                form.setLat(0.0);
            if (form.getLon() == null)
                form.setLon(0.0);
            if (form.getInstallDate() == null)
                form.setInstallDate(java.time.LocalDate.now());
            if (form.getCountry() == null || form.getCountry().isEmpty())
                form.setCountry("KR");

            systemService.updateSystem(form);
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/system/edit/" + form.getCustSysId() + "?error=true";
        }

        return "redirect:/system/detail/" + form.getCustSysId();
    }
}
