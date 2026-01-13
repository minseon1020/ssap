package com.future.my.map.dao;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.future.my.map.vo.CustSysVO;
import com.future.my.map.vo.CountryVO;

@Mapper
public interface MapDao {
    // 내 발전소 목록 조회 (지도용)
    List<CustSysVO> selectMySolarSystems(@Param("custId") String custId);

    // 국가 목록 조회 (SelectBox용 - 기존 SystemMapper 기능 재사용 또는 이동)
    List<CountryVO> selectCountrysList();
}
