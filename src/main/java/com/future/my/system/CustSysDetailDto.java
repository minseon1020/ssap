package com.future.my.system;

import java.time.LocalDate;
import lombok.Data;

@Data
public class CustSysDetailDto {
    private String custSysId; // 시스템 고유 ID
    private String custId; // 소유자 ID 추가
    private String systemName; // 시스템 이름 (조합)
    private String manufacturerName; // 제조사명
    private String panelName; // 패널 모델명
    private Integer panelCount; // 패널 수량
    private Integer panelMaxPower; // 패널 총 출력량
    private Integer inverterMaxPower; // 인버터 총 출력
    private String countryName; // 국가명
    private String alpha2; // 국가 코드 (수정 시 필요)
    private String regionCode; // 우편번호 (REGION_CODE)
    private Double lat; // 위도
    private Double lon; // 경도
    private LocalDate installDate; // 설치일
}
