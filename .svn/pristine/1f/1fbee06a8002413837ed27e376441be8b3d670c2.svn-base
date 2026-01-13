package com.future.my.customer;

import lombok.Data;
import java.util.Date; // Date import 추가

@Data
public class Customer {

    private String customerId; // CUSTOMER_ID
    private String logId;      // LOG_ID
    private String logPass;    // LOG_PASS
    private String name;       // NAME
    private String phone;      // PHONE
    private String address;    // ADDRESS
    private String email;      // EMAIL
    private String delYn;      // DEL_YN
    private Integer roleId;    // ROLE_ID
    private String alpha2;     // ALPHA2

    // ▼ [DB 테이블 보고 추가한 필드] ▼
    private String profileImg; // PROFILE_IMG
    private String postCode;   // POST_CODE
    
    // ▼ [대시보드 화면용 추가 필드] (DB에 컬럼이 없다면 나중에 추가 필요, 일단 VO에는 있어야 함)
    private Date joinDate;     // 가입일 (화면 표시용)
    private int panelCount;    // 보유 패널 수 (화면 표시용)
}