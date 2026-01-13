package com.future.my.system;

import java.time.LocalDate;

import lombok.Data;

@Data
public class DailyLogVO {
	private String dailyLogId;
	private String custSysId;
	private LocalDate logDate;
	private Double gen;
	private Double predGen;
	private Double income;
	private Double co2;
}
