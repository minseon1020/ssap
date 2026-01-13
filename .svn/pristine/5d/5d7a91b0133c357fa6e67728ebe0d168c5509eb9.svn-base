package com.future.my.system;

import java.time.LocalDate;

import lombok.Data;

@Data
public class SystemRegisterForm {

    // 화면에 보여줄 사용자 고유 ID (일단 문자열)
    private String userKey;

    private String systemName;

    // 패널 정보 직접 입력(요청용)
    private String panelManufacturerText;
    private String panelModelText;

    private String manufacturer; // 제조사(선택, 드롭다운)
    private String panelType; // 패널 모델명(선택, 드롭다운)

    private String custSysId; // 생성된 ID (selectKey)
    private String custId; // 사용자 ID (세션에서 주입)

    // XML #{panelName} 매핑을 위해
    public String getPanelName() {
        return panelType;
    }

    private Integer panelCount;

    private String country;
    private String postalCode;

    private Double lat;
    private Double lon;

    private LocalDate installDate;
}
