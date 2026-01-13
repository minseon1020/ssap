package com.future.my.forecast;

import java.net.URI;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ForecastService {

	private final ForecastMapper forecastMapper;
	private final RestTemplate restTemplate;

	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSX");

	private static final ZoneId UTC = ZoneId.of("UTC");
	private static final ZoneId KST = ZoneId.of("Asia/Seoul");

	private static final String API_KEY = "wITaQK6bpQmZPM1-TgTHkPIuB4P5PIXO";

	private static final String SOLCAST_URL = "https://api.solcast.com.au/data/forecast/radiation_and_weather"
			+ "?latitude={lat}&longitude={lon}&hours=336"
			+ "&output_parameters=ghi,dni,air_temp,clearsky_dhi,clearsky_dni,"
			+ "clearsky_ghi,cloud_opacity,dhi,max_air_temp,min_air_temp,"
			+ "wind_speed_10m,surface_pressure,relative_humidity" + "&period=PT15M&format=json&api_key=" + API_KEY;

	/**
	 * RAW 데이터 조회 → 없으면 API 호출 후 저장
	 */
	public List<ForecastVO> getOrFetchForecast(double lat, double lon) {

		System.out.println("좌표 -> " + lat + ", " + lon);

		List<ForecastVO> list = forecastMapper.selectForecastByLatLonAndDate(lat, lon);

		if (!list.isEmpty()) {
			System.out.println("📌 [INFO] RAW 데이터 DB에서 조회됨");
			return list;
		}

		System.out.println("⚠ [INFO] RAW 데이터 없음 → Solcast API 호출 시작");
		fetchAndSaveFromSolcast(lat, lon);

		System.out.println("📌 [INFO] RAW 데이터 저장 완료 → DB 재조회");
		return forecastMapper.selectForecastByLatLonAndDate(lat, lon);
	}

	/**
	 * 일별 집계 조회 → 없으면 API 호출해서 Raw 저장 → 다시 일별 집계 조회
	 */
	public List<DailyForecastVO> getDailyForecast(double lat, double lon) {

		System.out.println("== Step 1: DB Daily 조회 시작 ==");
		List<DailyForecastVO> dailyList = forecastMapper.selectDailyForecastByLatLonToday(lat, lon);
		System.out.println("== Step 2: DB Daily 조회 완료 ==");
		System.out.println("📌 [INFO] DAILY ROW COUNT = " + dailyList.size());

		if (!dailyList.isEmpty()) {
			System.out.println("📌 [INFO] RAW 데이터 DB에서 조회됨");
			return dailyList;
		}

		System.out.println("⚠ [INFO] RAW 데이터 없음 → Solcast API 호출 시작");
		fetchAndSaveFromSolcast(lat, lon);

		System.out.println("📌 [INFO] RAW 데이터 저장 완료 → DB 재조회");
		return forecastMapper.selectDailyForecastByLatLonToday(lat, lon);
	}

	/**
	 * Solcast API 호출 & 저장
	 */
	public void fetchAndSaveFromSolcast(double lat, double lon) {
		// Real API Logic
		URI live_uri = UriComponentsBuilder
				.fromUriString("https://api.solcast.com.au/data/live/radiation_and_weather")
				.queryParam("latitude", lat).queryParam("longitude", lon).queryParam("hours", 168)
				.queryParam("output_parameters",
						"ghi,dni,air_temp,clearsky_dhi,clearsky_dni,"
								+ "clearsky_ghi,cloud_opacity,dhi,max_air_temp,min_air_temp,"
								+ "wind_speed_10m,surface_pressure,relative_humidity")
				.queryParam("period", "PT15M").queryParam("format", "json").queryParam("api_key", API_KEY).build()
				.toUri();

		System.out.println("🌍 Solcast live_uri = " + live_uri);

		Map<String, Object> live_response = restTemplate.getForObject(live_uri, Map.class);

		if (live_response == null || !live_response.containsKey("estimated_actuals")) {
			throw new RuntimeException("❌ Solcast API 데이터 없음");
		}

		List<Map<String, Object>> live_list = (List<Map<String, Object>>) live_response.get("estimated_actuals");

		System.out.println("📦 Solcast 데이터 개수: " + live_list.size());

		// 오늘 날짜 (KST 기준)
		LocalDate todayKst = LocalDate.now(KST);

		for (Map<String, Object> item : live_list) {

			// UTC → KST
			String utcTime = (String) item.get("period_end");
			ZonedDateTime utcDateTime = ZonedDateTime.parse(utcTime, FORMATTER.withZone(UTC));
			ZonedDateTime kstDateTime = utcDateTime.withZoneSameInstant(KST);

			// 👉 KST 기준 날짜 추출
			LocalDate forecastKstDate = kstDateTime.toLocalDate();

			

			ForecastVO vo = new ForecastVO();
			vo.setLat(lat);
			vo.setLon(lon);

			vo.setGhi(toDouble(item.get("ghi")));
			vo.setDni(toDouble(item.get("dni")));
			vo.setDhi(toDouble(item.get("dhi")));
			vo.setClearskyGhi(toDouble(item.get("clearsky_ghi")));
			vo.setClearskyDni(toDouble(item.get("clearsky_dni")));
			vo.setClearskyDhi(toDouble(item.get("clearsky_dhi")));
			vo.setAirTemp(toDouble(item.get("air_temp")));
			vo.setMaxAirTemp(toDouble(item.get("max_air_temp")));
			vo.setMinAirTemp(toDouble(item.get("min_air_temp")));
			vo.setRelativeHumidity(toDouble(item.get("relative_humidity")));
			vo.setCloudOpacity(toDouble(item.get("cloud_opacity")));
			vo.setWindSpeed10m(toDouble(item.get("wind_speed_10m")));
			vo.setSurfacePressure(toDouble(item.get("surface_pressure")));

			vo.setForecastDate(Timestamp.valueOf(kstDateTime.toLocalDateTime()));

			// (선택) search_date도 오늘 00:00 KST로 고정
			vo.setSearchDate(Timestamp.valueOf(todayKst.atStartOfDay()));

			forecastMapper.insertForecast(vo);
		}

		System.out.println("✅ LIVE RAW DATA INSERT 완료");

		URI uri = UriComponentsBuilder
				.fromUriString("https://api.solcast.com.au/data/forecast/radiation_and_weather")
				.queryParam("latitude", lat).queryParam("longitude", lon).queryParam("hours", 336)
				.queryParam("output_parameters",
						"ghi,dni,air_temp,clearsky_dhi,clearsky_dni,"
								+ "clearsky_ghi,cloud_opacity,dhi,max_air_temp,min_air_temp,"
								+ "wind_speed_10m,surface_pressure,relative_humidity")
				.queryParam("period", "PT15M").queryParam("format", "json").queryParam("api_key", API_KEY).build()
				.toUri();

		System.out.println("🌍 Solcast FORECAST URI = " + uri);

		Map<String, Object> response = restTemplate.getForObject(uri, Map.class);

		if (response == null || !response.containsKey("forecasts")) {
			throw new RuntimeException("❌ Solcast API 데이터 없음");
		}

		List<Map<String, Object>> list = (List<Map<String, Object>>) response.get("forecasts");

		System.out.println("📦 Solcast 데이터 개수: " + list.size());

		for (Map<String, Object> item : list) {

			ForecastVO vo = new ForecastVO();
			vo.setLat(lat);
			vo.setLon(lon);

			vo.setGhi(toDouble(item.get("ghi")));
			vo.setDni(toDouble(item.get("dni")));
			vo.setDhi(toDouble(item.get("dhi")));
			vo.setClearskyGhi(toDouble(item.get("clearsky_ghi")));
			vo.setClearskyDni(toDouble(item.get("clearsky_dni")));
			vo.setClearskyDhi(toDouble(item.get("clearsky_dhi")));
			vo.setAirTemp(toDouble(item.get("air_temp")));
			vo.setMaxAirTemp(toDouble(item.get("max_air_temp")));
			vo.setMinAirTemp(toDouble(item.get("min_air_temp")));
			vo.setRelativeHumidity(toDouble(item.get("relative_humidity")));
			vo.setCloudOpacity(toDouble(item.get("cloud_opacity")));
			vo.setWindSpeed10m(toDouble(item.get("wind_speed_10m")));
			vo.setSurfacePressure(toDouble(item.get("surface_pressure")));

			// UTC → KST
			String utcTime = (String) item.get("period_end");
			ZonedDateTime utcDateTime = ZonedDateTime.parse(utcTime, FORMATTER.withZone(UTC));
			ZonedDateTime kstDateTime = utcDateTime.withZoneSameInstant(KST);

			vo.setForecastDate(Timestamp.valueOf(kstDateTime.toLocalDateTime()));

			vo.setSearchDate(Timestamp.valueOf(todayKst.atStartOfDay()));

			
			if (forecastMapper.existsByLatLonAndForecastDate(lat, lon, vo.getForecastDate()) > 0) {
			    continue;
			}
			
			forecastMapper.insertForecast(vo);
		}

		System.out.println("✅ FORECAST RAW DATA INSERT 완료");
	}

	private double toDouble(Object obj) {
		if (obj == null) {
			return 0.0;
		}

		if (obj instanceof Number) {
			return ((Number) obj).doubleValue();
		}

		try {
			return Double.parseDouble(obj.toString());
		} catch (NumberFormatException e) {
			return 0.0;
		}
	}

}
