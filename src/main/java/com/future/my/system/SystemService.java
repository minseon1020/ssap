package com.future.my.system;

import com.future.my.forecast.DailyForecastVO;
import com.future.my.forecast.DailyPredictionVO;
import com.future.my.forecast.ForecastService;
import com.future.my.forecast.PredictionService;
import com.future.my.mapper.SystemMapper;
import com.future.my.map.vo.CountryVO; // Added import
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SystemService {

    private final ForecastService forecastService;
    private final PredictionService predictionService;
    private final SystemMapper systemMapper;

    public SystemService(SystemMapper systemMapper, ForecastService forecastService,
            PredictionService predictionService) {
        this.systemMapper = systemMapper;
        this.forecastService = forecastService;
        this.predictionService = predictionService;
    }

    public List<ManufacturerDto> getPanelManufacturers() {
        return systemMapper.selectPanelManufacturers();
    }

    public List<String> getPanelModels(String mfId) {
        return systemMapper.selectPanelModelsByMfId(mfId);
    }

    public List<CountryVO> getCountrysList() {
        return systemMapper.selectCountrysList();
    }

    public List<CustSysDto> getSystemsList(String custId) {
        return systemMapper.selectSystemsList(custId);
    }

    public CustSysDetailDto getSystemDetail(String custSysId) {
        return systemMapper.selectSystemDetail(custSysId);
    }

    public void registerSystem(SystemRegisterForm form) {
        systemMapper.insertCustomerSystem(form);
    }

    public List<DailyLogVO> getDailyLogList(String custSysId) {
        return systemMapper.selectDailyLogList(custSysId);
    }

    public void registerDailyLog(DailyLogVO vo) {
        // 1. 해당 시스템의 위도, 경도 등 상세 스펙 조회
        CustSysDetailDto sysInfo = systemMapper.selectSystemDetail(vo.getCustSysId());

        Double predGen = 0.0;

        // 2. 위/경도 정보가 있다면 예측 데이터(FORECAST) 조회
        if (sysInfo != null && sysInfo.getLat() != null && sysInfo.getLon() != null) {
            List<DailyForecastVO> forecastList = systemMapper.selectForecastData(sysInfo.getLat(), sysInfo.getLon(),
                    vo.getLogDate());

            // 데이터가 없거나 GHI가 null인 경우 API 호출 시도하여 데이터 보강
            if (forecastList == null || forecastList.isEmpty() || forecastList.get(0).getGhiSum() == null) {
                try {
                    forecastService.fetchAndSaveFromSolcast(sysInfo.getLat(), sysInfo.getLon());
                    // 데이터 저장 후 다시 조회
                    forecastList = systemMapper.selectForecastData(sysInfo.getLat(), sysInfo.getLon(), vo.getLogDate());
                } catch (Exception e) {
                    System.err.println("예보 데이터 조회 실패: " + e.getMessage());
                }
            }

            // 3. 예측 데이터가 존재하면 예측 발전량 계산
            if (forecastList != null && !forecastList.isEmpty()) {
                try {
                    // 패널 용량 (kW 단위, null이면 기본값 3kW)
                    double pmpVal = (sysInfo.getPanelMaxPower() != null) ? sysInfo.getPanelMaxPower() : 3000;
                    double pmpKw = pmpVal / 1000.0;

                    List<DailyPredictionVO> dpvo = predictionService.predictDailyGeneration(forecastList, pmpKw,
                            pmpKw * 0.75);

                    if (dpvo != null && !dpvo.isEmpty()) {
                        predGen = dpvo.get(0).getGeneratedPrediction();
                    }
                } catch (Exception e) {
                    System.err.println("예측 발전량 계산 중 오류: " + e.getMessage());
                    predGen = 0.0;
                }
            }
        }

        vo.setPredGen(predGen);
        systemMapper.insertDailyLog(vo);
    }

    public void deleteSystem(String custSysId) {
        systemMapper.deleteCustomerSystem(custSysId);
    }

    public void deleteDailyLog(String dailyLogId) {
        systemMapper.deleteDailyLog(dailyLogId);
    }

    public void updateSystem(SystemRegisterForm form) {
        systemMapper.updateCustomerSystem(form);
    }

    public SystemRegisterForm getSystemRegisterForm(String custSysId) {
        CustSysDetailDto detail = systemMapper.selectSystemDetail(custSysId);
        if (detail == null) {
            return null;
        }

        SystemRegisterForm form = new SystemRegisterForm();
        form.setCustSysId(detail.getCustSysId());
        form.setSystemName(detail.getSystemName());
        form.setPanelCount(detail.getPanelCount());
        form.setLat(detail.getLat());
        form.setLon(detail.getLon());
        form.setCountry(detail.getAlpha2());
        form.setPostalCode(detail.getRegionCode());
        form.setInstallDate(detail.getInstallDate());

        return form;
    }
}
