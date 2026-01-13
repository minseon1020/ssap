package com.future.my.vo;

import lombok.Data;
import java.util.Date;

@Data
public class MessageVO {
    // DB 컬럼 매핑 (MESSAGE 테이블)
    private String msgId;       // MSG_ID
    private String senderId;    // SENDER_ID
    private String receiverId;  // RECEIVER_ID
    private String custSysId;   // CUST_SYS_ID
    private String msgType;     // MSG_TYPE (CRITICAL, WARNING, INFO)
    private String msgContent;  // MSG_CONTENT
    private String status;      // STATUS (NEW, READ)
    private Date createdAt;     // CREATED_AT
    private Date readAt;        // READ_AT

    // 화면 표시용 (조인 데이터)
    private String panelName;   // 패널/시스템 이름
    private String timeAgo;     // "2시간 전" 같은 표시용
}