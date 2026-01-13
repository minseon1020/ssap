package com.future.my.controller.admin;

import com.future.my.mapper.PanelRequestMapper;
import com.future.my.security.SecurityUtil;
import com.future.my.service.PanelWorkflowService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // ✅ 필수 import

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminPanelController {

    private final PanelRequestMapper panelRequestMapper;
    private final PanelWorkflowService panelWorkflowService;

    // 목록 조회 (기존과 동일)
    @GetMapping("/panels-list")
    public String panels(@RequestParam(value = "q", required = false) String q,
                         @RequestParam(value = "status", required = false, defaultValue = "ALL") String status,
                         @RequestParam(value = "page", required = false, defaultValue = "0") int page,
                         Model model) {

        int size = 10;
        int offset = Math.max(page, 0) * size;
        
        int total = panelRequestMapper.countAdminList(q, status);
        List<Map<String, Object>> rows = panelRequestMapper.findAdminList(q, status, offset, size);
        
        boolean hasPrev = page > 0;
        boolean hasNext = (long)(page + 1) * size < total;

        model.addAttribute("rows", rows);
        model.addAttribute("total", total);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("limit", size);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("status", status);
        model.addAttribute("hasPrev", hasPrev);
        model.addAttribute("hasNext", hasNext);
        model.addAttribute("activeMenu", "panels");
        
        return "admin/panels";
    }

    // ✅ 승인 처리 (수정됨: RedirectAttributes 추가)
    @PostMapping("/panels/{id}/approve")
    public String approve(@PathVariable("id") long requestId,
                          @RequestParam(value = "q", required = false) String q,
                          @RequestParam(value = "status", required = false, defaultValue = "ALL") String status,
                          @RequestParam(value = "page", required = false, defaultValue = "0") int page,
                          RedirectAttributes ra) { // 1. 파라미터 추가

        String adminId = SecurityUtil.currentLoginId(); 
        panelWorkflowService.approve(requestId, adminId);
        
        // 2. 메시지 담기 (리다이렉트 후에도 1회 유지됨)
        ra.addFlashAttribute("msg", "승인 처리가 완료되었습니다.");
        
        return "redirect:/admin/panels-list?q=" + (q == null ? "" : q) + "&status=" + status + "&page=" + page;
    }

    // ✅ 반려 처리 (수정됨: RedirectAttributes 추가)
    @PostMapping("/panels/{id}/reject")
    public String reject(@PathVariable("id") long requestId,
                         @RequestParam("reason") String reason,
                         @RequestParam(value = "q", required = false) String q,
                         @RequestParam(value = "status", required = false, defaultValue = "ALL") String status,
                         @RequestParam(value = "page", required = false, defaultValue = "0") int page,
                         RedirectAttributes ra) { // 1. 파라미터 추가

        String adminId = SecurityUtil.currentLoginId(); 
        panelWorkflowService.reject(requestId, adminId, reason);
        
        // 2. 메시지 담기
        ra.addFlashAttribute("msg", "반려 처리가 완료되었습니다.");
        
        return "redirect:/admin/panels-list?q=" + (q == null ? "" : q) + "&status=" + status + "&page=" + page;
    }
}