package com.future.my.vo;

import java.util.Date;
import lombok.Data;

@Data
public class AlertLogVO {
    // DB 컬럼(LOG_ID) -> 화면 사용 변수명(alertId) 매핑
    private String alertId;      // LOG_ID
    private String custSysId;    // CUST_SYS_ID
    
    private String alertType;    // ALERT_TYPE (CRITICAL, ERROR 등)
    private String message;      // MESSAGE (내용)
    private String isChecked;    // IS_CHECKED (확인 여부)
    
    private Date createdAt;      // CREATED_AT (생성 시간)
    
    // 화면 표시용 추가 필드 (DB 테이블엔 없음)
    private String systemName;   // 조인해서 가져올 장비 이름
    private String timeAgo;      // "방금 전", "1시간 전" 계산용
    private Date alertDate;      // 화면 날짜 표시용 (createdAt과 동일)
}