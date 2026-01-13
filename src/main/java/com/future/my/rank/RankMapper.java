package com.future.my.rank;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RankMapper {
	List<GenRankingVO> selectGenSummaryTop50(@Param("days") Integer days);
}
