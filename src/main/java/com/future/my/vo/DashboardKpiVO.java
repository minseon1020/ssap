package com.future.my.vo;

import lombok.Data;

@Data
public class DashboardKpiVO {
    private int totalMembers;    // 전체 회원수
    private double memberGrowth; // 전월 대비 증가율
    
    private int totalPanels;     // 전체 패널수
    private int panelGrowth;     // 패널 증가수
    
    private int monthlyAlerts;   // 이번 달 알림 건수
    private double successRate;  // 데이터 수집 성공률
}