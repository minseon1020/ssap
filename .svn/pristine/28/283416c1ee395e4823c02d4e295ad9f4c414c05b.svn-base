package com.future.my.forecast;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import lombok.RequiredArgsConstructor;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class PredictionService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // @Value("${prediction.api.url}")
    // private String predictionApiUrl;

    // [Manual Override] Use port 5002 with specific IP as requested by user
    private final String predictionApiUrl = "http://192.168.0.47:5002/predict";

    public List<DailyPredictionVO> predictDailyGeneration(List<DailyForecastVO> dailyForecasts) {
        return predictDailyGeneration(dailyForecasts, 3.0, 3.0 * 0.75);
    }

    public List<DailyPredictionVO> predictDailyGeneration(
            List<DailyForecastVO> dailyForecasts,
            Double systemSize,
            Double inverterSize) {
        if (dailyForecasts == null || dailyForecasts.isEmpty()) {
            return List.of();
        }

        String payload = buildPayload(dailyForecasts, systemSize, inverterSize);
        String response = requestPrediction(payload);
        return parsePredictions(response, dailyForecasts);
    }

    private String buildPayload(List<DailyForecastVO> dailyForecasts, Double systemSize, Double inverterSize) {
        List<Map<String, Object>> records = new ArrayList<>();

        for (DailyForecastVO daily : dailyForecasts) {
            Map<String, Object> record = new HashMap<>();
            LocalDate date = daily.getForecastDay();

            record.put("date", date != null ? date.toString() : null);
            record.put("lat", daily.getLat());
            record.put("lng", daily.getLon());

            record.put("ALLSKY_SFC_SW_DWN", daily.getGhiSum() / 1000);
            record.put("CLRSKY_SFC_SW_DWN", daily.getClearskyGhiSum() / 1000);
            record.put("ALLSKY_SFC_SW_DNI", daily.getDniSum() / 1000);
            record.put("CLRSKY_SFC_SW_DNI", daily.getClearskyDniSum() / 1000);
            record.put("ALLSKY_SFC_SW_DIFF", daily.getDhiSum() / 1000);
            record.put("CLRSKY_SFC_SW_DIFF", daily.getClearskyDhiSum() / 1000);
            record.put("T2M", daily.getAirTempAvg());
            record.put("T2M_MAX", daily.getMaxAirTemp());
            record.put("T2M_MIN", daily.getMinAirTemp());
            record.put("PS", daily.getSurfacePressureAvg());
            record.put("WS10M", daily.getWindSpeedAvg());
            record.put("RH2M", daily.getRelativeHumidityAvg());
            record.put("cloud_opacity_pred", daily.getCloudOpacityAvg());
            record.put("system_size", systemSize);
            record.put("inverter_size", inverterSize);

            records.add(record);
        }

        try {
            return objectMapper.writeValueAsString(records);
        } catch (Exception e) {
            throw new IllegalStateException("예측 요청 JSON 생성에 실패했습니다.", e);
        }
    }

    private String requestPrediction(String payload) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(payload, headers);
        String result = restTemplate.postForObject(predictionApiUrl, request, String.class);
        return (result != null) ? result : "";
    }

    private List<DailyPredictionVO> parsePredictions(String response, List<DailyForecastVO> dailyForecasts) {
        if (response == null || response.isBlank()) {
            throw new IllegalStateException("예측 API 응답이 비어 있습니다.");
        }

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode predictionsNode = root.path("generated_pred_list");

            if (!predictionsNode.isArray()) {
                throw new IllegalStateException("예측 결과 형식이 올바르지 않습니다.");
            }

            List<DailyPredictionVO> predictions = new ArrayList<>();

            for (int i = 0; i < dailyForecasts.size() && i < predictionsNode.size(); i++) {
                DailyPredictionVO vo = new DailyPredictionVO();
                vo.setForecastDay(dailyForecasts.get(i).getForecastDay());
                vo.setGeneratedPrediction(predictionsNode.get(i).asDouble());
                predictions.add(vo);
            }

            return predictions;
        } catch (Exception e) {
            throw new IllegalStateException("예측 결과 파싱에 실패했습니다.", e);
        }
    }
}
