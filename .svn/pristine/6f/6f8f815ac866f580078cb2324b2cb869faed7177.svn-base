package com.future.my.service;

import com.future.my.mapper.MessageMapper;
import com.future.my.mapper.PanelRequestMapper;
import com.future.my.vo.PanelManageVO;
import com.future.my.vo.PanelRequestVO;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PanelWorkflowService {

    private final PanelRequestMapper panelRequestMapper;
    private final MessageMapper messageMapper;

    @Value("${app.admin.id:admin}")
    private String adminId;

    @Transactional
    public void requestPanel(String userId, String manufacturer, String modelName, String panelName, String installAddress) {
        panelRequestMapper.insert(userId, manufacturer, modelName, panelName, installAddress);

        // ✅ 관리자에게 알림
        messageMapper.insert(
                userId,
                adminId,
                "PANEL_REQUEST",
                "새 패널 등록 요청이 접수되었습니다. (요청자: " + userId + ", 모델: " + modelName + ")"
        );
    }

    @Transactional
    public boolean approve(long requestId, String reviewedByAdminId) {
        Map<String, Object> row = panelRequestMapper.findById(requestId);
        if (row == null) return false;

        int updated = panelRequestMapper.approve(requestId, reviewedByAdminId);
        if (updated == 1) {
            String userId = String.valueOf(row.get("USER_ID"));
            String modelName = String.valueOf(row.get("MODEL_NAME"));
            messageMapper.insert(
                    reviewedByAdminId,
                    userId,
                    "PANEL_APPROVED",
                    "패널 등록 요청이 승인되었습니다. (모델: " + modelName + ")"
            );
            return true;
        }
        return false;
    }

    @Transactional
    public boolean reject(long requestId, String reviewedByAdminId, String reason) {
        Map<String, Object> row = panelRequestMapper.findById(requestId);
        if (row == null) return false;

        if (reason == null || reason.isBlank()) reason = "사유 없음";

        int updated = panelRequestMapper.reject(requestId, reviewedByAdminId, reason);
        if (updated == 1) {
            String userId = String.valueOf(row.get("USER_ID"));
            String modelName = String.valueOf(row.get("MODEL_NAME"));
            messageMapper.insert(
                    reviewedByAdminId,
                    userId,
                    "PANEL_REJECTED",
                    "패널 등록 요청이 반려되었습니다. (모델: " + modelName + ", 사유: " + reason + ")"
            );
            return true;
        }
        return false;
    }
    public List<PanelRequestVO> getPendingRequests() {  // 이미 있는 메서드
        return panelRequestMapper.selectPendingList();
    }

    // getActivePanels() 는 일단 제거하거나 타입 변경
    public List<PanelRequestVO> getActivePanels() {  // PanelManageVO 필요시 나중에
        return panelRequestMapper.selectPendingList();
    }

}
