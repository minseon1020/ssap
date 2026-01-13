/**
 * solar_calculator.js
 * 태양 위치 및 이론적 일사량 계산 모듈
 */

const SolarCalculator = {
    /**
     * 특정 날짜와 위치의 시간별 예상 일사량을 계산합니다.
     * @param {number} lat - 위도 (Decimal Degrees)
     * @param {number} lon - 경도 (Decimal Degrees)
     * @param {Date} date - 기준 날짜
     * @returns {Object} result - { reports: Array, efficiency: number }
     */
    calculateDailyReports: function (lat, lon, date) {
        const reports = [];
        const year = date.getFullYear();
        const month = date.getMonth();
        const day = date.getDate();

        // ★ 위치 기반 고유 효율 계수 생성 (0.80 ~ 1.00)
        // 위경도의 소수점 아래 자리를 이용하여 고유값 해싱
        const seed = (Math.abs(lat * 10000) + Math.abs(lon * 10000)) % 100;
        // 0.80 ~ 0.99 사이의 효율 가정 (지붕 각도/음영 시뮬레이션)
        const efficiency = 0.8 + (seed / 100) * 0.2;

        // 06:00 ~ 19:00 반복
        for (let hour = 6; hour <= 19; hour++) {
            // 정각 기준
            const timeDate = new Date(year, month, day, hour, 0, 0);
            const cesiumTime = Cesium.JulianDate.fromDate(timeDate);

            // 1. 태양 위치 계산 (Inertial Frame)
            const sunPosInertial = Cesium.Simon1994PlanetaryPositions.computeSunPositionInEarthInertialFrame(cesiumTime);

            // 2. 관측자 위치 (Fixed Frame)
            const position = Cesium.Cartesian3.fromDegrees(lon, lat, 0);

            // 3. 변환 매트릭스 (ICRF -> Fixed)
            const icrfToFixed = Cesium.Transforms.computeIcrfToFixedMatrix(cesiumTime);
            if (!Cesium.defined(icrfToFixed)) continue;

            const sunPosFixed = Cesium.Matrix3.multiplyByVector(icrfToFixed, sunPosInertial, new Cesium.Cartesian3());

            // 4. 관측자 기준 태양 벡터 (East-North-Up)
            const transform = Cesium.Transforms.eastNorthUpToFixedFrame(position);
            const invTransform = Cesium.Matrix4.inverseTransformation(transform, new Cesium.Matrix4());
            const sunPosLocal = Cesium.Matrix4.multiplyByPoint(invTransform, sunPosFixed, new Cesium.Cartesian3());
            const sunDirLocal = Cesium.Cartesian3.normalize(sunPosLocal, new Cesium.Cartesian3());

            // 5. 고도(Altitude) 및 방위각(Azimuth) 계산
            // Up 벡터는 (0,0,1), East(1,0,0), North(0,1,0)
            // 고도: 지평선(XY평면)과 태양 벡터 사이의 각도
            const altitudeRad = Math.asin(sunDirLocal.z);
            const altitudeDeg = Cesium.Math.toDegrees(altitudeRad);

            // 방위각: 북쪽(Y축)을 기준으로 시계방향? 여기서는 atan2(x, y) 사용
            const azimuthRad = Math.atan2(sunDirLocal.x, sunDirLocal.y);
            let azimuthDeg = Cesium.Math.toDegrees(azimuthRad);
            if (azimuthDeg < 0) azimuthDeg += 360;

            // 6. 일사량 계산 (청명한 날 모델: Hottel or Meinel model simplified)
            let ghi = 0; // Global Horizontal Irradiance (W/m2)

            if (altitudeDeg > 0) {
                // Air Mass (대기 질량) 근사식: AM = 1 / sin(h)
                // 낮은 고도에서는 굴절 고려 필요하지만 간단히 제한
                const sinAlt = Math.sin(altitudeRad);
                const am = 1 / Math.max(sinAlt, 0.05);

                // 외기권 일사량 (Solar Constant)
                const I_sc = 1367;

                // 직달 일사량 (Direct Normal Irradiance) - 대기 투과율 0.7^AM^0.678 (표준 대기)
                const transmittance = Math.pow(0.7, Math.pow(am, 0.678));
                const dni = I_sc * transmittance;

                // 산란 일사량 (Diffuse Horizontal Irradiance) - 직달의 약 10% 가정 (맑은 날)
                const dhi = dni * 0.1 * sinAlt;

                // 전천 일사량 (GHI) = DNI * sin(h) + DHI
                ghi = dni * sinAlt + dhi;

                // ★ 효율 계수 적용 (건물별 특성 반영)
                ghi *= efficiency;
            }

            reports.push({
                hour: hour,
                altitude: altitudeDeg,
                azimuth: azimuthDeg,
                power: Math.max(0, Math.round(ghi)) // W/m2
            });
        }

        return { reports, efficiency };
    }
};

// 전역 노출
window.SolarCalculator = SolarCalculator;
