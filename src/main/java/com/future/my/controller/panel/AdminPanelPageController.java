package com.future.my.controller.panel;

import com.future.my.service.PanelWorkflowService;
import com.future.my.vo.PanelRequestVO;
import com.future.my.vo.PanelManageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/panel")  // 클래스 레벨 매핑
public class AdminPanelPageController {

    private final PanelWorkflowService panelWorkflowService;

    @GetMapping("/panels")  // 전체 URL: /admin/panel/panels
    public String adminPanels(Model model) {
        model.addAttribute("pendingRequests", panelWorkflowService.getPendingRequests());
        model.addAttribute("activePanels", panelWorkflowService.getActivePanels());
        return "admin/panels";  // 템플릿 경로
    }
}
