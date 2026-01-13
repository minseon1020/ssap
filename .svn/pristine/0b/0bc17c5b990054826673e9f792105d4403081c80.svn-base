/**
 * shadow_system.js
 * V-World 3D 지도용 그림자/일조 분석 시스템
 */

const ShadowSystem = {
    viewer: null,
    sunlightAnalysis: null,
    animInterval: null,
    isPlaying: false,

    init: function (viewer) {
        if (!viewer) return;
        this.viewer = viewer;

        // 1. Cesium 그림자 및 조명 활성화
        viewer.shadows = true;
        viewer.terrainShadows = Cesium.ShadowMode.ENABLED;
        viewer.scene.globe.enableLighting = true; // ★ 조명 활성화 필수
        viewer.scene.globe.depthTestAgainstTerrain = true; // 지형 깊이 테스트

        // 2. 그림자 정밀도 향상 설정
        if (viewer.shadowMap) {
            viewer.shadowMap.softShadows = true;
            viewer.shadowMap.size = 2048; // 해상도 증가
        }

        // 3. V-World 일조분석 API 연동 (일시적 비활성화: 충돌 방지 테스트)
        // if (typeof vw !== 'undefined' && vw.util && vw.util.SunlightAnalysis) {
        //     this.sunlightAnalysis = new vw.util.SunlightAnalysis(viewer);
        // } else {
        //     console.warn("V-World SunlightAnalysis API not found.");
        // }

        // ★ [Render Loop hook] 매 프레임마다 조명 설정 강제 적용 (V-World 리셋 방지)
        this.viewer.scene.preRender.addEventListener(() => {
            if (!this.lastLightDir) return;

            // 조명 강제 재적용
            if (Cesium.DirectionalLight) {
                this.viewer.scene.light = new Cesium.DirectionalLight({
                    direction: this.lastLightDir
                });
            } else {
                this.viewer.scene.sun.direction = this.lastLightDir;
            }

            // 상태 강제 유지
            const s = this.viewer.scene;
            s.globe.enableLighting = true;
            s.globe.shadows = Cesium.ShadowMode.ENABLED;
            if (s.shadowMap) s.shadowMap.enabled = true;
        });

        // 초기 시간 설정 (정오)
        this.updateShadow(12);
        console.log("ShadowSystem initialized (Native Cesium Mode + RenderLoop Force).");
    },

    lastLightDir: null, // 마지막 계산된 빛 방향 저장

    updateShadow: function (decimalHour) {
        if (!this.viewer) {
            console.warn("ShadowSystem: No viewer attached.");
            return;
        }

        const today = new Date();
        const year = today.getFullYear();
        const month = today.getMonth();
        const day = today.getDate();

        const hours = Math.floor(decimalHour);
        const minutes = Math.floor((decimalHour - hours) * 60);

        // 로컬 시간을 Cesium JulianDate로 변환 (날짜를 6월 21일 하지로 고정)
        const time = Cesium.JulianDate.fromDate(new Date(year, 5, 21, hours, minutes));

        // 디버깅 로그
        console.log(`[Shadow] Time: ${hours}:${minutes}`);

        // 1. 시계 강제 설정
        this.viewer.clock.currentTime = time;
        this.viewer.clock.shouldAnimate = false;
        this.viewer.clock.multiplier = 0;

        // 2. 태양 위치 직접 계산 및 수동 광원 벡터 저장
        try {
            const sunPosition = Cesium.Simon1994PlanetaryPositions.computeSunPositionInEarthInertialFrame(time);
            const icrfToFixed = Cesium.Transforms.computeIcrfToFixedMatrix(time);

            if (Cesium.defined(icrfToFixed)) {
                const sunWorldPos = Cesium.Matrix3.multiplyByVector(icrfToFixed, sunPosition, new Cesium.Cartesian3());
                const directionToSun = Cesium.Cartesian3.normalize(sunWorldPos, new Cesium.Cartesian3());

                // ★ 빛 방향 저장 (preRender에서 계속 사용됨)
                // 빛의 방향: 태양 -> 지구 (Cesium.DirectionalLight 기준)
                this.lastLightDir = Cesium.Cartesian3.negate(directionToSun, new Cesium.Cartesian3());
            }
        } catch (e) {
            console.error("Sun calc error:", e);
        }

        // 화면 갱신 강제
        this.viewer.scene.requestRender();

        // UI 텍스트 업데이트
        const scene = this.viewer.scene;
        scene.globe.enableLighting = true;
        scene.globe.shadows = Cesium.ShadowMode.ENABLED;
        scene.globe.maximumScreenSpaceError = 2; // 지형 정밀도 높임

        if (scene.shadowMap) {
            scene.shadowMap.enabled = true;
            scene.shadowMap.softShadows = true;
        }

        // 조명이 꺼지는 거리(FadeOut)를 무한대로 늘려서 줌아웃 해도 그림자 나오게 설정
        scene.globe.lightingFadeOutDistance = 1.0e9;
        scene.globe.lightingFadeInDistance = 1.0e9;

        // ★ 화면 갱신 강제 (중요)
        this.viewer.scene.requestRender();

        // UI 텍스트 업데이트 (존재 시)
        const timeText = document.getElementById("sunTimeText");
        if (timeText) {
            timeText.innerText = `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}`;
        }
    },

    toggleAnimation: function (sliderId, btnId) {
        const slider = document.getElementById(sliderId);
        const btn = document.getElementById(btnId);
        if (!slider || !btn) return;

        if (this.isPlaying) {
            clearInterval(this.animInterval);
            btn.innerText = "▶ 재생";
            this.isPlaying = false;
        } else {
            btn.innerText = "|| 정지";
            // 리셋 로직
            if (parseFloat(slider.value) >= 19) slider.value = 6;

            this.animInterval = setInterval(() => {
                let val = parseFloat(slider.value) + 0.1;
                if (val > 19) {
                    clearInterval(this.animInterval);
                    btn.innerText = "▶ 재생";
                    this.isPlaying = false;
                } else {
                    slider.value = val;
                    this.updateShadow(val);
                }
            }, 50);
            this.isPlaying = true;
        }
    },

    // ★ 콘솔 테스트용 진단 함수
    test: function () {
        if (!this.viewer) {
            console.error("ShadowSystem: Viewer is NULL. Init failed?");
            return;
        }
        const s = this.viewer.scene;
        const c = this.viewer.clock;

        console.group("🌞 ShadowSystem Diagnosis");
        console.log("1. Shadows Enabled:", this.viewer.shadows);
        console.log("2. Terrain Shadows:", this.viewer.terrainShadows);
        console.log("3. Globe Lighting:", s.globe.enableLighting);
        console.log("4. Depth Test:", s.globe.depthTestAgainstTerrain);
        console.log("5. Current Time:", c.currentTime.toString());
        console.log("6. Camera Height:", s.camera.positionCartographic.height.toFixed(2));
        console.log("7. Sun Position:", Cesium.Simon1994PlanetaryPositions.computeSunPositionInEarthInertialFrame(c.currentTime));
        console.groupEnd();

        // 강제 리셋 시도
        this.viewer.shadows = true;
        s.globe.enableLighting = true;

        return "Diagnosis Complete. Check logs above.";
    }
};

// 전역 노출 보장
window.ShadowSystem = ShadowSystem;
