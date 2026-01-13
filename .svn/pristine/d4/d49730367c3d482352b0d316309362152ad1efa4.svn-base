package com.future.my.map.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.future.my.forecast.ForecastService;
import com.future.my.forecast.PredictionService;
import com.future.my.map.dao.MapDao;
import com.future.my.map.vo.CustSysVO;
import com.future.my.customer.Customer;
import com.future.my.forecast.DailyForecastVO;
import com.future.my.forecast.DailyPredictionVO;

import jakarta.servlet.http.HttpSession;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

@Controller
@RequestMapping("/map")
public class MapController {

    private final MapDao mapDao;
    private final PredictionService predictionService;
    private final ForecastService forecastService; // Added

    private final ObjectMapper objectMapper;

    public MapController(MapDao mapDao, PredictionService predictionService, ForecastService forecastService) {
        this.mapDao = mapDao;
        this.predictionService = predictionService;
        this.forecastService = forecastService;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
    }

    // 지도 페이지: GET /map
    @GetMapping("")
    public String map(Model model, HttpSession session) {
        try {
            System.out.println("DEBUG: Entering /map controller");
            if (mapDao == null) {
                System.out.println("FATAL: mapDao is null!");
                throw new RuntimeException("MapDao injection failed");
            }

            // 국가 목록 로드 (Mapper에서)
            System.out.println("DEBUG: Calling mapDao.selectCountrysList()");
            model.addAttribute("countries", mapDao.selectCountrysList());
            System.out.println("DEBUG: mapDao.selectCountrysList() success");

            // 로그인 사용자 체크
            Customer loginCustomer = (Customer) session.getAttribute("loginCustomer");
            if (loginCustomer != null) {
                // 새 VO로 목록 조회
                System.out.println("DEBUG: Calling mapDao.selectMySolarSystems for " + loginCustomer.getCustomerId());
                List<CustSysVO> systems = mapDao.selectMySolarSystems(loginCustomer.getCustomerId());

                // Serialize to JSON
                String json = this.objectMapper.writeValueAsString(systems);

                model.addAttribute("mySystems", systems); // For Thymeleaf iteration if needed
                model.addAttribute("mySystemsJson", json); // For JS variable
                System.out.println("DEBUG: mapDao.selectMySolarSystems success. JSON size: " + json.length());
            }
        } catch (Exception e) {
            System.err.println("ERROR in /map controller:");
            e.printStackTrace(); // Server console log
            model.addAttribute("error", "서버 오류 발생: " + e.getMessage());
            return "map"; // Try to render map anyway, or error page
        }

        return "map"; // templates/map.html
    }

    // 발전량 예측 API: POST /map/predict
    @PostMapping("/predict")
    @ResponseBody
    public Map<String, Object> predict(
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon,
            @RequestParam("systemSize") double systemSize) {

        Map<String, Object> response = new HashMap<>();
        try {
            // 1. Raw Data 조회 (ForecastService)
            forecastService.getOrFetchForecast(lat, lon);

            // 2. Daily Aggregation (ForecastService)
            List<DailyForecastVO> dailyList = forecastService.getDailyForecast(lat, lon);

            // 3. AI Prediction (PredictionService)
            // Inverter size matches system size ratio (0.75 default from
            // ForecastController)
            double inverterSize = systemSize * 0.75;
            List<DailyPredictionVO> predictionList = predictionService.predictDailyGeneration(dailyList, systemSize,
                    inverterSize);

            // 4. Calculate Totals (2 Weeks)
            double totalGen = 0;
            for (com.future.my.forecast.DailyPredictionVO p : predictionList) {
                totalGen += p.getGeneratedPrediction();
            }
            // Financials: 163 KRW per kWh
            double totalSavings = totalGen * 163;

            response.put("status", "success");
            response.put("dailyList", predictionList);
            response.put("totalGeneration", totalGen);
            response.put("totalSavings", totalSavings);
            response.put("systemSize", systemSize);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", e.getMessage());
            e.printStackTrace();
        }
        return response;
    }
}
