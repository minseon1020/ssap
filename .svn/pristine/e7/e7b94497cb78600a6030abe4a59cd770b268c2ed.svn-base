package com.future.my.forecast;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ForecastMapper {
	List<ForecastVO> selectForecastByLatLonAndDate(@Param("lat") double lat, @Param("lon") double lon);

	int insertForecast(ForecastVO vo);

	List<DailyForecastVO> selectDailyForecastByLatLonToday(@Param("lat") double lat, @Param("lon") double lon);

	int existsByLatLonAndForecastDate(double lat, double lon, Date forecastDate);

}
