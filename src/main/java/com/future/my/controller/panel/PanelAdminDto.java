package com.future.my.controller.panel;

import java.util.Date;
import lombok.Data;

@Data
public class PanelAdminDto {
    private Long id;            // ID (요청ID 또는 발전소ID)
    private String ownerName;   // 소유자 이름 (또는 ID)
    private String ownerId;     // 소유자 ID
    private String panelName;   // 발전소 이름
    private String status;      // 상태 (PENDING, APPROVED, REJECTED)
    private Date regDate;       // 등록일/신청일
    private String source;      // 출처 구분값 ("REQUEST" 또는 "SYSTEM")
    
    // 모달용 추가 정보
    private String location;    // 주소
    private Double capacity;    // 용량
}