package com.future.my.home.vo;

import lombok.Data;
import java.util.List;

@Data
public class HomeDashboardVO {
    // Selected System Info
    private String systemName;
    private double systemCapacity; // kW

    // Statistics
    private double todayGen; // kWh
    private double todayPred; // kWh (if different from Gen, usually just prediction for future hours)
    private double monthTotal; // kWh
    private double monthRevenue; // KRW

    // Chart Data (24 items for 00:00 - 23:00)
    private List<String> chartLabels;
    private List<Double> chartData; // Hourly generation

    // Alerts (Optional for now, but keeping structure)
    private int alertCount;

    // Weather Info (Open-Meteo)
    private Double weatherTemp; // Celsius
    private Integer weatherCode; // WMO Code
    private Double windSpeed; // m/s
    private Integer cloudCover; // %
    private Integer humidity; // %
    private Double solarIrradiance; // W/m^2 (from hourly/current)
    private String sunrise; // HH:mm
    private String sunset; // HH:mm
    private Integer rainProb; // % (Daily Max)
}
