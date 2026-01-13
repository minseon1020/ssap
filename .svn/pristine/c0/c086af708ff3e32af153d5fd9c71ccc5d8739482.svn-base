package com.future.my.vo;

import lombok.Data;
import java.util.Date;

@Data
public class MemberVO {
    private String customerId;  // ID (CUSTOMER_ID)
    private String name;        // 이름 (NAME)
    private String email;       // 이메일 (EMAIL)
    private String alpha2;      // 국가 코드 (ALPHA2) - [추가됨]
    private String delYn;       // 탈퇴 여부 (DEL_YN)
    
    // 화면 표시용 (DB 조인/가공 데이터)
    private int panelCount;     // 보유 패널 수
    private Date joinDate;      // 가입일 (DB에 없으면 임시 날짜 사용)
}