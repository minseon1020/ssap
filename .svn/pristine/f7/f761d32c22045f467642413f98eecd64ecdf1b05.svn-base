package com.future.my.mapper;

import com.future.my.system.CustSysDetailDto;
import com.future.my.vo.AlertLogVO;
import com.future.my.vo.DashboardKpiVO;
import com.future.my.vo.MemberVO;
import com.future.my.vo.PanelManageVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface AdminMapper {
    // 1. 대시보드 KPI 조회
    DashboardKpiVO selectDashboardKpi();

    // 2. 패널 상태 카운트 조회
    Map<String, Object> selectPanelStatusCount();

    // 3. 최근 알림 리스트 조회
    List<AlertLogVO> selectRecentAlerts();

    // 4. 최근 가입 회원 리스트 조회
    List<MemberVO> selectRecentMembers();
    
    // 5. 회원 목록 조회 (검색 + 페이징)
    List<MemberVO> selectMemberList(Map<String, Object> params);

    // 6. 전체 회원 수 조회 (페이징 계산용)
    int selectMemberCount(Map<String, Object> map);
    
    // 7. 패널 통합 목록 조회(관리용)
    List<PanelManageVO> selectPanelList(Map<String, Object> params);
    
    // 8. 삭제 매소드 추가
    void deletePanel(String custSysId);
    
    // 9. 승인/반려 상태 업데이트
    void updateRequestStatus(@Param("reqId") String reqId, @Param("status") String status);
    
    // 반려 사유 업데이트
    void updateRejectReason(@Param("reqId") String reqId, @Param("reason") String reason);
    
    // 신청 내역 삭제
    void deleteRequest(String reqId);
    
    CustSysDetailDto selectPanelDetail(String custSysId);
}