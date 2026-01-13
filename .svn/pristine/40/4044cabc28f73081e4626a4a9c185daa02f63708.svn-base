package com.future.my.mapper;

import com.future.my.map.vo.CountryVO;
import com.future.my.system.CountryDto;
import com.future.my.forecast.DailyForecastVO;
import com.future.my.system.CustSysDetailDto;
import com.future.my.system.CustSysDto;
import com.future.my.system.DailyLogVO;
import com.future.my.system.ManufacturerDto;
import com.future.my.system.SystemRegisterForm;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface SystemMapper {
    // 제조사 목록 조회 (PROD_TYPE='PNL') -> ID, NAME 포함
    List<ManufacturerDto> selectPanelManufacturers();

    // 특정 제조사의 패널 모델명 목록 조회
    List<String> selectPanelModelsByMfId(@Param("mfId") String mfId);

    // 국가 목록 조회 (ISO_ALPHA2)
    List<CountryVO> selectCountrysList();

    // 내 시스템 목록
    List<CustSysDto> selectSystemsList(@Param("custId") String custId);

    // 시스템 상세 조회
    CustSysDetailDto selectSystemDetail(@Param("custSysId") String custSysId);

    // 시스템 등록
    void insertCustomerSystem(SystemRegisterForm form);

    // 데일리 로그 조회
    List<DailyLogVO> selectDailyLogList(@Param("custSysId") String custSysId);

    // 발전량(데일리 로그) 등록
    void insertDailyLog(DailyLogVO vo);

    // 예측 데이터 조회(FORECAST 테이블)
    List<DailyForecastVO> selectForecastData(@Param("lat") double lat, @Param("lon") double lon,
            @Param("date") java.time.LocalDate date);

    // 시스템 삭제 (Soft Delete)
    void deleteCustomerSystem(@Param("custSysId") String custSysId);

    // 시스템 수정
    void updateCustomerSystem(SystemRegisterForm form);

    // 발전량 로그 삭제
    void deleteDailyLog(@Param("dailyLogId") String dailyLogId);
}
