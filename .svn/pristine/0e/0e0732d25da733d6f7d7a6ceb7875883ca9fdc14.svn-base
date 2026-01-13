package com.future.my.controller;

import com.future.my.mapper.MessageMapper;
import com.future.my.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class NotificationController {

    private final MessageMapper messageMapper;

    // 프론트엔드 JS가 요청할 주소
    @GetMapping("/api/notifications/unread-count")
    public int getUnreadCount() {
        // 1. 현재 로그인한 사용자 ID 가져오기
        String currentUserId = SecurityUtil.currentLoginId();
        
        // 2. 로그인 안 했으면 0 반환
        if (currentUserId == null) {
            return 0;
        }

        // 3. DB에서 개수 조회해서 반환
        // (이미 MessageMapper에 구현된 countUnread 메서드 호출)
        return messageMapper.countUnread(currentUserId);
    }
    @PostMapping("/api/notifications/{msgId}/read")
    public String markAsRead(@PathVariable String msgId) {
        String currentUserId = SecurityUtil.currentLoginId();
        if (currentUserId == null) {
            return "FAIL";
        }
        
        // DB에서 해당 메시지 상태를 'READ'로 변경
        messageMapper.markRead(msgId, currentUserId);
        
        return "SUCCESS";
    }
    @GetMapping("/api/notifications/list")
    public List<Map<String, Object>> getNotificationList() {
        String currentUserId = SecurityUtil.currentLoginId();
        if (currentUserId == null) {
            return List.of(); // 빈 리스트 반환
        }
        // MessageMapper에 이미 만들어둔 목록 조회 메서드 재사용
        return messageMapper.findMyNotifications(currentUserId);
    }
    // ✅ 추가: 모든 알림 읽음 처리 API
    @PostMapping("/api/notifications/read-all")
    public String markAllAsRead() {
        String currentUserId = SecurityUtil.currentLoginId();
        if (currentUserId == null) {
            return "FAIL";
        }
        
        // DB 업데이트 실행
        messageMapper.markAllRead(currentUserId);
        
        return "SUCCESS";
    }
}