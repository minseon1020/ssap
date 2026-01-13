package com.future.my.service;

import com.future.my.mapper.AdminMapper;
import com.future.my.system.CustSysDetailDto;
import com.future.my.vo.AlertLogVO;
import com.future.my.vo.DashboardKpiVO;
import com.future.my.vo.MemberVO;
import com.future.my.vo.PanelManageVO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    @Autowired
    private AdminMapper adminMapper;
    
    // [상세 정보] 패널 상세 조회
    public CustSysDetailDto getPanelDetail(String custSysId) {
        return adminMapper.selectPanelDetail(custSysId);
    }

    // 1. KPI 데이터 가져오기
    public DashboardKpiVO getDashboardKpi() {
        DashboardKpiVO kpi = adminMapper.selectDashboardKpi();
        if (kpi == null) {
            kpi = new DashboardKpiVO(); // Null 방지
        }
        // 전월 대비 성장률 등은 여기서 계산 로직 추가 가능 (일단 0으로 설정)
        kpi.setMemberGrowth(0); 
        kpi.setPanelGrowth(0);
        return kpi;
    }

    // 2. 패널 상태 비율
    public Map<String, Object> getPanelStatus() {
        return adminMapper.selectPanelStatusCount();
    }

    // 3. 최근 알림 (+ 시간 포맷팅)
    public List<AlertLogVO> getRecentAlerts() {
        List<AlertLogVO> alerts = adminMapper.selectRecentAlerts();
        for (AlertLogVO alert : alerts) {
            alert.setTimeAgo(calculateTimeAgo(alert.getCreatedAt())); // "2시간 전" 계산
        }
        return alerts;
    }

    // 4. 최근 회원
    public List<MemberVO> getRecentMembers() {
        return adminMapper.selectRecentMembers();
    }

    // [유틸] 시간 차이 계산 메소드
    private String calculateTimeAgo(Date date) {
        if (date == null) return "-";
        long diff = new Date().getTime() - date.getTime();
        long minutes = diff / (60 * 1000);
        long hours = minutes / 60;
        long days = hours / 24;

        if (minutes < 1) return "방금 전";
        if (minutes < 60) return minutes + "분 전";
        if (hours < 24) return hours + "시간 전";
        return days + "일 전";
    }
    
    // 5. 회원 목록 가져오기
    public List<MemberVO> getMemberList(int page, String keyword) {
        // 1. 페이징 계산 (1페이지당 10명)
        int limit = 10; 
        int startRow = (page - 1) * limit + 1;
        int endRow = page * limit;

        // 2. 파라미터 맵 생성
        Map<String, Object> map = new HashMap<>();
        map.put("startRow", startRow);
        map.put("endRow", endRow);
        map.put("keyword", keyword);

        return adminMapper.selectMemberList(map);
    }

    // 6. 회원 수 가져오기 (Map으로 포장해서 전달)
    public int getMemberCount(String keyword) {
        Map<String, Object> map = new HashMap<>();
        map.put("keyword", keyword);
        return adminMapper.selectMemberCount(map);
    }
    
    // 7. 패널 통합 관리 서비스 (목록 조회)
    public List<PanelManageVO> getPanelList(Map<String, Object> params) {
        // 페이징 로직이 필요하다면 여기에 추가 (지금은 리스트 전체 반환 예시)
        return adminMapper.selectPanelList(params);
    }

    // =========================================================
    // [추가] 패널 승인/반려/삭제 실제 구현부
    // =========================================================

    // 8. 패널 승인 처리
    public void approvePanel(String reqId) {
        // 'APPROVED' 상태로 업데이트
        adminMapper.updateRequestStatus(reqId, "APPROVED");
        
        // (필요 시) 여기에 승인 알림 전송 로직이나
        // 실제 발전소 테이블(CUST_SYS)에 데이터를 insert하는 로직을 추가할 수 있습니다.
    }
    
    // 9. 패널 반려 처리
    public void rejectPanel(String reqId) {
        // 'REJECTED' 상태로 업데이트
        adminMapper.updateRequestStatus(reqId, "REJECTED");
    }
    
    // 10. 패널 삭제 처리 (보유중인 패널)
    public void deletePanel(String custSysId) {
        // DEL_YN = 'Y' 처리 (논리 삭제)
        adminMapper.deletePanel(custSysId);
    }
    // 반려 사유 저장
    public void saveRejectReason(String reqId, String reason) {
        adminMapper.updateRejectReason(reqId, reason);
    }

    // 신청 내역 삭제
    public void deleteRequest(String reqId) {
        adminMapper.deleteRequest(reqId);
    }
}