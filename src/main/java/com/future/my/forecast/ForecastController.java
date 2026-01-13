package com.future.my.forecast;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/forecast")
@RequiredArgsConstructor
public class ForecastController {

    private final ForecastService forecastService;
    private final PredictionService predictionService;

    @GetMapping("/test")
    public String testPage() {
        return "forecast_test";
    }

    @PostMapping("/search")
    public String search(
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon,
            @RequestParam(value = "systemSize", required = false) Double systemSize,
            @RequestParam(value = "inverterSize", required = false) Double inverterSize,
            Model model) {
        try {
            // 1) Raw Detail 조회 or API → 저장
            List<ForecastVO> rawList = forecastService.getOrFetchForecast(lat, lon);

            // 2) Daily Aggregation
            List<DailyForecastVO> dailyList = forecastService.getDailyForecast(lat, lon);

            Double resolvedSystemSize = systemSize != null ? systemSize : 3.0;
            Double resolvedInverterSize = inverterSize != null ? inverterSize : resolvedSystemSize * 0.75;

            List<DailyPredictionVO> predictionList = predictionService.predictDailyGeneration(
                    dailyList,
                    resolvedSystemSize,
                    resolvedInverterSize);

            model.addAttribute("lat", lat);
            model.addAttribute("lon", lon);

            model.addAttribute("rawList", rawList);
            model.addAttribute("dailyList", dailyList);
            model.addAttribute("predictionList", predictionList);
            model.addAttribute("systemSize", resolvedSystemSize);
            model.addAttribute("inverterSize", resolvedInverterSize);

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }

        return "forecast_test";
    }

    @PostMapping("/api/predict")
    @org.springframework.web.bind.annotation.ResponseBody
    public java.util.Map<String, Object> apiPredict(
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon,
            @RequestParam(value = "systemSize", required = false) Double systemSize,
            @RequestParam(value = "inverterSize", required = false) Double inverterSize) {
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        try {
            // 1) Raw Query or Fetch
            List<ForecastVO> rawList = forecastService.getOrFetchForecast(lat, lon);

            // 2) Daily Aggregation
            List<DailyForecastVO> dailyList = forecastService.getDailyForecast(lat, lon);

            Double resolvedSystemSize = systemSize != null ? systemSize : 3.0;
            Double resolvedInverterSize = inverterSize != null ? inverterSize : resolvedSystemSize * 0.75;

            // 3) AI Prediction
            List<DailyPredictionVO> predictionList = predictionService.predictDailyGeneration(
                    dailyList,
                    resolvedSystemSize,
                    resolvedInverterSize);

            // 4) Calculate Totals (2 Weeks)
            double totalGen = 0;
            for (DailyPredictionVO p : predictionList) {
                totalGen += p.getGeneratedPrediction();
            }
            // Financials: User provided 162.92 KRW per kWh (avg)
            double totalSavings = totalGen * 162.92;

            response.put("status", "success");
            response.put("dailyList", predictionList);
            response.put("rawList", rawList); // Optional: if frontend needs weather details
            response.put("totalGeneration", totalGen);
            response.put("totalSavings", totalSavings);
            response.put("systemSize", resolvedSystemSize);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", e.getMessage());
            e.printStackTrace();
        }
        return response;
    }
}
