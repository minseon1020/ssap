package com.future.my.forecast;

import java.util.Date;
import lombok.Data;

@Data
public class ForecastVO {
    private String forecastId;
    private double lat;
    private double lon;
    private Date searchDate;
    private Date forecastDate;

    private double ghi;
    private double clearskyGhi;
    private double dni;
    private double clearskyDni;
    private double dhi;
    private double clearskyDhi;

    private double airTemp;
    private double maxAirTemp;
    private double minAirTemp;

    private double cloudOpacity;
    private double relativeHumidity;
    private double windSpeed10m;
    private double surfacePressure;
}


