package com.future.my.home.web;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.future.my.customer.Customer;
import com.future.my.home.service.HomeService;
import com.future.my.home.vo.HomeDashboardVO;
import com.future.my.map.vo.CustSysVO;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final HomeService homeService;

    // Landing Page
    @GetMapping("/")
    public String home() {
        return "index";
    }

    // Dashboard Page
    @GetMapping("/home")
    public String dashboard(HttpSession session, Model model) {
        Customer loginUser = (Customer) session.getAttribute("loginCustomer");

        // If guest, just show static/demo dashboard
        if (loginUser == null) {
            return "redirect:/login";
        }

        // Logged in: Fetch Systems
        List<CustSysVO> systemList = homeService.getSystemList(loginUser.getCustomerId());
        model.addAttribute("systemList", systemList);

        if (systemList == null || systemList.isEmpty()) {
            // No registered systems
            model.addAttribute("noSystem", true);
            return "home";
        }

        // Determine Selected System
        String selectedSysId = (String) session.getAttribute("selectedSystemId");

        // If selection is invalid (e.g. from previous session but user deleted it, or
        // first load), reset
        boolean isValid = false;
        if (selectedSysId != null) {
            for (CustSysVO sys : systemList) {
                if (sys.getCustSysId().equals(selectedSysId)) {
                    isValid = true;
                    break;
                }
            }
        }

        if (!isValid) {
            selectedSysId = systemList.get(0).getCustSysId();
            session.setAttribute("selectedSystemId", selectedSysId);
        }

        // Fetch Dashboard Data
        HomeDashboardVO dashboardData = homeService.getDashboardData(selectedSysId, loginUser.getCustomerId());
        model.addAttribute("dashboard", dashboardData);

        // Pass JSON for Chart
        // We can use ObjectMapper or just let Thymeleaf handle simple list if we format
        // it right or use th:inline="javascript"
        // But Controller shouldn't assume view tech specifics too much. Model is fine.

        return "home";
    }

    // Change System
    @PostMapping("/home/selectSystem")
    public String selectSystem(@RequestParam("systemId") String systemId, HttpSession session) {
        session.setAttribute("selectedSystemId", systemId);
        return "redirect:/home";
    }
}
