package com.future.my.controller;

import com.future.my.mapper.MessageMapper;
import com.future.my.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class NotificationViewController {

    private final MessageMapper messageMapper;

    @GetMapping("/notifications") // ✅ 여기가 브라우저 주소창 주소
    public String notificationPage(Model model) {
        
        String userId = SecurityUtil.currentLoginId();
        
        // 로그인 안 했으면 로그인 페이지로 튕겨내기 (선택사항)
        if(userId == null) {
            return "redirect:/login";
        }

        // DB에서 내 알림 목록 가져오기
        List<Map<String, Object>> notis = messageMapper.findMyNotifications(userId);
        
        // 화면에 전달
        model.addAttribute("notifications", notis);
        
        return "notifications"; // ✅ templates/notifications.html을 찾아감
    }
}