package com.future.my.home.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.future.my.forecast.DailyForecastVO;
import com.future.my.forecast.DailyPredictionVO;
import com.future.my.forecast.ForecastService;
import com.future.my.forecast.ForecastVO;
import com.future.my.forecast.PredictionService;
import com.future.my.home.dao.HomeDao;
import com.future.my.home.vo.HomeDashboardVO;
import com.future.my.mapper.SystemMapper;
import com.future.my.system.DailyLogVO;
import com.future.my.map.vo.CustSysVO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HomeService {

    private final HomeDao homeDao;
    private final ForecastService forecastService;
    private final PredictionService predictionService;
    private final SystemMapper systemMapper;
    private final org.springframework.web.client.RestTemplate restTemplate; // Inject RestTemplate

    // 1. Get System List for Selection
    public List<CustSysVO> getSystemList(String custId) {
        return homeDao.selectSystemList(custId);
    }

    // 2. Get Dashboard Data
    public HomeDashboardVO getDashboardData(String custSysId, String custId) {
        // 1. Find the specific system (or verify ownership)
        List<CustSysVO> list = homeDao.selectSystemList(custId);
        CustSysVO targetSystem = list.stream()
                .filter(sys -> sys.getCustSysId().equals(custSysId))
                .findFirst()
                .orElse(list.isEmpty() ? null : list.get(0)); // Default to first if not found

        if (targetSystem == null) {
            return null; // No systems
        }

        HomeDashboardVO dashboard = new HomeDashboardVO();
        dashboard.setSystemName(targetSystem.getSystemName());
        dashboard.setSystemCapacity(targetSystem.getTotalOutput());

        // 2. Get Weather & Prediction
        // Lat/Lon
        double lat = targetSystem.getLat();
        double lon = targetSystem.getLon();

        // 2-0. [NEW] Fetch Detailed Weather (Open-Meteo)
        try {
            // Fetch Current (Temp, Hum, Code, Cloud, Wind), Hourly (Irradiance), Daily
            // (Sunrise, Sunset, RainProb)
            String url = "https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon
                    + "&current=temperature_2m,relative_humidity_2m,weather_code,cloud_cover,wind_speed_10m"
                    + "&hourly=shortwave_radiation"
                    + "&daily=sunrise,sunset,precipitation_probability_max"
                    + "&timezone=auto&forecast_days=1";

            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> response = restTemplate.getForObject(url, java.util.Map.class);

            if (response != null) {
                // 1. Current Weather
                if (response.containsKey("current")) {
                    @SuppressWarnings("unchecked")
                    java.util.Map<String, Object> current = (java.util.Map<String, Object>) response.get("current");
                    dashboard.setWeatherTemp(Double.valueOf(current.get("temperature_2m").toString()));
                    dashboard.setWeatherCode(Integer.valueOf(current.get("weather_code").toString()));
                    dashboard.setWindSpeed(Double.valueOf(current.get("wind_speed_10m").toString()));
                    dashboard.setCloudCover(Integer.valueOf(current.get("cloud_cover").toString()));
                    dashboard.setHumidity(Integer.valueOf(current.get("relative_humidity_2m").toString()));
                }

                // 2. Daily (Sunrise, Sunset, Rain)
                if (response.containsKey("daily")) {
                    @SuppressWarnings("unchecked")
                    java.util.Map<String, Object> daily = (java.util.Map<String, Object>) response.get("daily");

                    java.util.List<?> sunriseList = (java.util.List<?>) daily.get("sunrise");
                    if (sunriseList != null && !sunriseList.isEmpty()) {
                        String fullSunrise = sunriseList.get(0).toString(); // "2024-05-20T05:30"
                        dashboard.setSunrise(fullSunrise.substring(fullSunrise.indexOf("T") + 1));
                    }

                    java.util.List<?> sunsetList = (java.util.List<?>) daily.get("sunset");
                    if (sunsetList != null && !sunsetList.isEmpty()) {
                        String fullSunset = sunsetList.get(0).toString();
                        dashboard.setSunset(fullSunset.substring(fullSunset.indexOf("T") + 1));
                    }

                    java.util.List<?> rainList = (java.util.List<?>) daily.get("precipitation_probability_max");
                    if (rainList != null && !rainList.isEmpty() && rainList.get(0) != null) {
                        dashboard.setRainProb(Integer.valueOf(rainList.get(0).toString()));
                    } else {
                        dashboard.setRainProb(0);
                    }
                }

                // 3. Hourly (Solar Irradiance) - Take first Item (Hour 0 of today? Or current
                // hour?)
                // Simple approach: Take index 0 (00:00) or check time?
                // Better: Just use 12:00 PM for peak, or current hour index.
                // For simplicity/robustness, let's take index [now.hour].
                if (response.containsKey("hourly")) {
                    @SuppressWarnings("unchecked")
                    java.util.Map<String, Object> hourly = (java.util.Map<String, Object>) response.get("hourly");
                    java.util.List<?> radList = (java.util.List<?>) hourly.get("shortwave_radiation");
                    int currentHour = java.time.LocalDateTime.now().getHour();
                    if (radList != null && radList.size() > currentHour) {
                        dashboard.setSolarIrradiance(Double.valueOf(radList.get(currentHour).toString()));
                    } else {
                        dashboard.setSolarIrradiance(0.0);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Open-Meteo Detailed Fetch Error: " + e.getMessage());
            e.printStackTrace();
            // Fallback (Optional)
            dashboard.setWeatherTemp(20.0);
            dashboard.setWeatherCode(0);
            dashboard.setWindSpeed(2.5);
            dashboard.setCloudCover(10);
            dashboard.setHumidity(40);
            dashboard.setRainProb(0);
            dashboard.setSolarIrradiance(500.0);
            dashboard.setSunrise("06:00");
            dashboard.setSunset("19:00");
        }

        // 2-1. Daily Forecast (for today/month stats)
        // This ensures data is fetched from API if missing
        forecastService.getOrFetchForecast(lat, lon);
        List<DailyForecastVO> dailyList = forecastService.getDailyForecast(lat, lon);

        // 2-2. AI Prediction
        double systemSize = targetSystem.getTotalOutput();
        double inverterSize = systemSize * 0.75; // Logic from MapController
        List<DailyPredictionVO> predList = predictionService.predictDailyGeneration(dailyList, systemSize,
                inverterSize);

        // 3. Process Today's Data
        // 3-1. Get Today's Predicted
        LocalDate today = LocalDate.now();
        DailyPredictionVO todayPred = predList.stream()
                .filter(p -> p.getForecastDay().equals(today))
                .findFirst()
                .orElse(null);

        // 3-2. Get Today's Actual (from DB Log)
        List<DailyLogVO> logs = systemMapper.selectDailyLogList(targetSystem.getCustSysId());

        double todayActualVal = logs.stream()
                .filter(log -> log.getLogDate().equals(today))
                .mapToDouble(log -> (log.getGen() != null) ? log.getGen() : 0.0)
                .findFirst()
                .orElse(0.0);

        dashboard.setTodayGen(Math.round(todayActualVal * 100.0) / 100.0);

        // Prediction remains as prediction
        double todayPredVal = (todayPred != null) ? todayPred.getGeneratedPrediction() : 0.0;
        dashboard.setTodayPred(Math.round(todayPredVal * 100.0) / 100.0);

        // 4. Calculate Month Total (User Request: "This Month Cumulative")
        // Sum of Actual Daily Logs for This Month
        LocalDate firstDayOfMonth = LocalDate.now().withDayOfMonth(1);
        double monthActual = logs.stream()
                .filter(log -> !log.getLogDate().isBefore(firstDayOfMonth)) // >= 1st day
                .mapToDouble(log -> (log.getGen() != null) ? log.getGen() : 0.0)
                .sum();

        dashboard.setMonthTotal(Math.round(monthActual * 100.0) / 100.0);

        // Revenue: 2 Weeks Sum * 163 (User Request)
        double sumPred = predList.stream().mapToDouble(DailyPredictionVO::getGeneratedPrediction).sum();
        dashboard.setMonthRevenue(Math.round(sumPred * 163));

        // 5. Build 2-Week Daily Chart Data (User Request)
        buildDailyChart(dashboard, predList);

        return dashboard;
    }

    private void buildDailyChart(HomeDashboardVO dashboard, List<DailyPredictionVO> predList) {
        List<String> labels = new ArrayList<>();
        List<Double> data = new ArrayList<>();

        // DateTimeFormatter for MM-dd
        java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("MM-dd");

        for (DailyPredictionVO pred : predList) {
            // Label: MM-dd
            labels.add(pred.getForecastDay().format(dtf));

            // Data: Predicted Generation (Round to 1 decimal)
            data.add(Math.round(pred.getGeneratedPrediction() * 10.0) / 10.0);
        }

        dashboard.setChartLabels(labels);
        dashboard.setChartData(data);
    }
}
