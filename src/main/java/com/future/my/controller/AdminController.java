package com.future.my.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.future.my.customer.Customer;
import com.future.my.service.AdminService;
import com.future.my.system.CustSysDetailDto; // [중요] DTO 패키지 경로 확인 (vo 또는 system)
import com.future.my.vo.AlertLogVO;
import com.future.my.vo.DashboardKpiVO;
import com.future.my.vo.MemberVO;
import com.future.my.vo.PanelManageVO;

import jakarta.servlet.http.HttpSession;

@Controller
// [중요] 클래스 상단의 @RequestMapping("/admin")은 제거했습니다.
// (메서드별로 명확하게 주소를 지정하여 충돌을 방지하기 위함입니다.)
public class AdminController {

    @Autowired
    private AdminService adminService; // DB 데이터를 가져오는 서비스

    // 1. 로그인 페이지 리다이렉트
    @GetMapping("/admin/login")
    public String login() {
        return "redirect:/login";
    }

    // ==================================================================
    // 2. 관리자 대시보드
    // ==================================================================
    @GetMapping("/admin/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";

        model.addAttribute("adminName", getAdminName(session));

        // 1. KPI 카드 데이터
        DashboardKpiVO kpi = adminService.getDashboardKpi();
        if (kpi == null) kpi = new DashboardKpiVO(); 
        model.addAttribute("kpi", kpi);

        // 2. 패널 상태 모니터링 (차트용)
        Map<String, Object> panelStatus = adminService.getPanelStatus();
        if (panelStatus == null) panelStatus = new HashMap<>();

        panelStatus.putIfAbsent("normal", 0);
        panelStatus.putIfAbsent("check", 0);
        panelStatus.putIfAbsent("error", 0);

        int normal = ((Number) panelStatus.get("normal")).intValue();
        int check = ((Number) panelStatus.get("check")).intValue();
        int error = ((Number) panelStatus.get("error")).intValue();
        int total = normal + check + error;

        // 퍼센트 계산
        if (total > 0) {
            panelStatus.put("normalPercent", (double) normal / total * 100.0);
            panelStatus.put("checkPercent", (double) check / total * 100.0);
            panelStatus.put("errorPercent", (double) error / total * 100.0);
        } else {
            panelStatus.put("normalPercent", 0.0);
            panelStatus.put("checkPercent", 0.0);
            panelStatus.put("errorPercent", 0.0);
        }
        model.addAttribute("panelStatus", panelStatus);

        // 3. 최근 고장 알림 & 가입 회원
        List<AlertLogVO> recentAlerts = adminService.getRecentAlerts();
        model.addAttribute("recentAlerts", recentAlerts);

        List<MemberVO> recentMembers = adminService.getRecentMembers();
        model.addAttribute("recentMembers", recentMembers);

        return "admin/dashboard";
    }

    // ==================================================================
    // 3. AI 성능 관리
    // ==================================================================
    @GetMapping("/admin/ai")
    public String ai(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("adminName", getAdminName(session));

        // 더미 데이터 (추후 DB 연동)
        Map<String, Object> aiKpi = new HashMap<>();
        aiKpi.put("mape", 3.4);
        aiKpi.put("mapeDiff", -0.2);
        aiKpi.put("datasetSize", "1.2M");
        aiKpi.put("lastTrainDate", "2026-01-04 03:00");
        aiKpi.put("failCount", 2);
        model.addAttribute("aiKpi", aiKpi);

        List<Integer> actualData = Arrays.asList(0, 0, 12, 58, 48, 8, 0);
        List<Integer> predData = Arrays.asList(0, 0, 15, 65, 50, 10, 0);
        model.addAttribute("actualGen", actualData);
        model.addAttribute("predGen", predData);

        return "admin/ai"; 
    }

    // ==================================================================
    // 4. 회원 관리
    // ==================================================================
    @GetMapping("/admin/members")
    public String members(HttpSession session, Model model,
                          @RequestParam(value = "page", defaultValue = "1") int page,
                          @RequestParam(value = "keyword", defaultValue = "") String keyword) { // q -> keyword 통일
        
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("adminName", getAdminName(session));

        List<MemberVO> members = adminService.getMemberList(page, keyword);
        int totalCount = adminService.getMemberCount(keyword);
        
        int pageSize = 10;
        int totalPages = (int) Math.ceil((double) totalCount / pageSize);

        model.addAttribute("members", members);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("keyword", keyword);
        model.addAttribute("totalCount", totalCount);

        return "admin/members";
    }

    // ==================================================================
    // 5. 패널 통합 관리 (리스트 조회)
    // ==================================================================
    @GetMapping("/admin/panels")
    public String panels(HttpSession session, Model model,
                         @RequestParam(value = "status", defaultValue = "ALL") String status, 
                         @RequestParam(value = "keyword", defaultValue = "") String keyword, // q -> keyword       
                         @RequestParam(value = "page", defaultValue = "1") int page) {
        
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("adminName", getAdminName(session));

        Map<String, Object> params = new HashMap<>();
        params.put("status", status); 
        params.put("keyword", keyword);
        params.put("page", page);
        
        List<PanelManageVO> panelList = adminService.getPanelList(params);
        
        int totalCount = panelList.size(); // 페이징 쿼리 적용 시 수정 필요
        int pageSize = 10;
        int totalPages = (int) Math.ceil((double) totalCount / pageSize);

        model.addAttribute("panels", panelList);
        model.addAttribute("status", status); 
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        
        return "admin/panels";
    }

    // ==================================================================
    // 6. [핵심] 패널 상세 정보 (모달 데이터 요청 처리)
    // ==================================================================
    // ★ 이 메서드가 없어서 404 에러가 났던 것입니다.
    @GetMapping("/admin/panels/detail")
    @ResponseBody // 화면(HTML)이 아니라 데이터(JSON)를 리턴합니다.
    public CustSysDetailDto getPanelDetail(@RequestParam("custSysId") String custSysId) {
        System.out.println("▶ [Controller] 상세정보 요청 받음. ID: " + custSysId);
        return adminService.getPanelDetail(custSysId);
    }

    // ==================================================================
    // 7. 알림 로그
    // ==================================================================
    @GetMapping("/admin/alerts")
    public String alerts(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("adminName", getAdminName(session));
        
        List<AlertLogVO> alerts = adminService.getRecentAlerts();
        model.addAttribute("alerts", alerts);
        return "admin/alerts";
    }
    
    // ==================================================================
    // 8. 테스트용
    // ==================================================================
    @GetMapping("/admin/test")
    @ResponseBody
    public String test() {
    	return "관리자 컨트롤러 정상 작동 중! (AdminController OK)";
    }

    // ==================================================================
    // 헬퍼 메소드
    // ==================================================================
    private boolean isAdmin(HttpSession session) {
        Object obj = session.getAttribute("loginCustomer");
        if (!(obj instanceof Customer)) return false;
        Customer c = (Customer) obj;
        return c.getRoleId() != null && c.getRoleId() == 0;
    }

    private String getAdminName(HttpSession session) {
        Object obj = session.getAttribute("loginCustomer");
        if (obj instanceof Customer) {
            return ((Customer) obj).getName();
        }
        return "관리자";
    }
    // ==================================================================
    // 9. 패널 승인/반려 처리 (POST)
    // ==================================================================
    @PostMapping("/admin/panels/process")
    @ResponseBody
    public String processPanel(@RequestParam("id") String reqId, 
                               @RequestParam("action") String action) {
        
        System.out.println("▶ 패널 처리 요청: ID=" + reqId + ", Action=" + action);
        
        try {
            if ("APPROVE".equals(action)) {
                adminService.approvePanel(reqId); // 승인 로직 (서비스 구현 필요)
            } else if ("REJECT".equals(action)) {
                adminService.rejectPanel(reqId);  // 반려 로직 (서비스 구현 필요)
            }
            return "ok"; // 성공 시 'ok' 리턴
        } catch (Exception e) {
            e.printStackTrace();
            return "fail"; // 실패 시 'fail' 리턴
        }
    }

    // ==================================================================
    // 10. 패널 삭제 처리 (POST)
    // ==================================================================
    @PostMapping("/admin/panels/delete")
    @ResponseBody
    public String deletePanel(@RequestParam("id") String custSysId) {
        
        System.out.println("▶ 패널 삭제 요청: ID=" + custSysId);
        
        try {
            adminService.deletePanel(custSysId); // 삭제 로직 (서비스 구현 필요)
            return "ok";
        } catch (Exception e) {
            e.printStackTrace();
            return "fail";
        }
    }
    // 반려 사유 저장 (POST)
    @PostMapping("/admin/panels/reason")
    @ResponseBody
    public String saveReason(@RequestParam("id") String reqId, 
                             @RequestParam("reason") String reason) {
        try {
            adminService.saveRejectReason(reqId, reason);
            return "ok";
        } catch (Exception e) {
            e.printStackTrace();
            return "fail";
        }
    }

    // 신청 내역 삭제 (POST)
    @PostMapping("/admin/request/delete")
    @ResponseBody
    public String deleteRequest(@RequestParam("id") String reqId) {
        try {
            adminService.deleteRequest(reqId);
            return "ok";
        } catch (Exception e) {
            e.printStackTrace();
            return "fail";
        }
    }
    
}