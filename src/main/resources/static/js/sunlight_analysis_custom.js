
// Custom Sunlight Analysis Module (Extracted from V-World Source)
// Modified to work with v-world-5 environment
// https://sarang.vworld.kr/dev/v4dv_opn3dsimmap3exam_s002.do?exaIde=EXAID_13000000000004
// Ensure namespace exists
var sunlightAnalysis = window.sunlightAnalysis || {};

// Properties
// Properties
sunlightAnalysis.spotmarkerS = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACAAAABACAYAAAD21VnDAAAACXBIWXMAAA7EAAAOxAGVKw4bAAAARklEQVRYhe3PMQ0AMAgEwS+Gv6QwwQhCQ68mC/iZuea2ZwAAAAAAAPwDeO6vAAAAAID/As99AAAAAAD8A3jurwAAAAAAgAMF5gQB72d2gQAAAABJRU5ErkJggg=="; // Cyan Pin
sunlightAnalysis.spotmarkerSunny = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACAAAAAgCAYAAABzenr0AAAACXBIWXMAAA7EAAAOxAGVKw4bAAAC/klEQVRYhe2Xz08TQRTHP7Ol3VILVEstVBp/QExIjD0g8QD15I9w9IQHjUbDwaMxyR/g0ZOJBw9GDx40Jp41xJMxJt6EWFpCC/QP2G23293xYNqy5Q+2FpT4JJN8M/NmPjPvzXszS+R/jrjToS4A+b7vA6DrOgAS+S2WwN8C+L4fA2K+72u6rsd1Xa8IIQy3vVqthhCiLITwTNOs/BaA7/sxwzC0arVqu66rtVqtyp8KIUoAhmGorutWdF0PnwWg63rMcRytWq3arq+vV4UQRQDDMJSmaVVd18N3AhiGoTmOozmOo728vDy0uLh4qV6vXw2C4HIQBJeCILgshCiZpulrmqbfGADMzs4e6+3t3Z2amvKbzWbNdd3a5ubmwcrKyrFwONyv63qFrwEwDMN0HEdzHEdrNpt1x3Fq29vbh5aWli41Gg2l67p+pwQ0TdNrtVpVeZ5X9jxv/eTk5Gg6nfbD4bCmaVpF1/XQ3wCYpuk5jqM1m82a53k1x3Fq29vbX5aXly/V6/V9uq5X3inBfxLQNE3XdV0TQlSe55UD3/e30uk04XBY0zTN1HW9fKYE/0hA13VdE0JUnueVfd/fymazhMNhTdd1U9f10pkS/CMBTdO0arWqHccpe563fmpqapSu6waAruvhszaQz/u+r+m6Hn7x4sV+r9f73O12o9Vq9ZdhGD8ajcanUqn0W6/X+zQyMvLM9/1YJBL5eK4N+L6v6boudrtdM51O+yMjIx97vd7nfr8fDYLgjWEYPyzLeqbr+rNpmr5hGL5hGL5hGL4Qwh9kALu7u3+0bdtPpVLvOp1O1DTNn2fagO/78Uaj8b3T6USj0ehHwzB+WJb17KwNBEGgJpOJ32w2o9Fo9KNhGD8sy3p2rg3s7e196na70Ugk8tEwjGfK/0/W4Lrus2g0+vGcEigIIUqGYfi6rleCILj8N/eApmk6gGEY/i0JCCF8TdN0DMOo/o0EtFotXwhRCofD/k0J5FzXrdx0D/wGvF8wW9j6w1kAAAAASUVORK5CYII="; // Yellow Sun

sunlightAnalysis.sunObjectID = "sunObject";
sunlightAnalysis.selectPoint = null;
sunlightAnalysis.ancientLightObjID = "ancientLightObj";
sunlightAnalysis.ancientLightEntities = [];
sunlightAnalysis.ResultInfo = null;


sunlightAnalysis.getToday = function () {
    const date = new Date();
    const year = date.getFullYear();
    const month = ("0" + (1 + date.getMonth())).slice(-2);
    const day = ("0" + date.getDate()).slice(-2);
    return year + "-" + month + "-" + day;
}

// 마우스를 지면에 클릭하여 해당 위치에 태양 위치 표시 시작
sunlightAnalysis.drawPointOnMap = function () {
    // Ensure ws3d is available (It should be set in index.html)
    if (typeof ws3d === 'undefined') {
        if (window.map && window.map.ws3d) window.ws3d = window.map.ws3d;
        else if (window.viewer && window.viewer.ws3d) window.ws3d = window.viewer.ws3d;

        if (typeof ws3d === 'undefined') {
            console.error("ws3d not found for sunlightAnalysis");
            return;
        }
    }

    ws3d.viewer.canvas.style.cursor = "pointer"; // 마우스 커서 변경
    ws3d.viewer.map.excludeTerrainModifierOnPicking = false;

    // Check if onPickingElement exists (V-World version difference?)
    if (ws3d.viewer.map.onPickingElement) {
        const sunPickingEvent = ws3d.viewer.map.onPickingElement.addEventListener(sunPickingEventHandler);
    } else {
        // Fallback for click (Our index.html handles click, but this is specific to API mode)
        // If this fails, we will rely on our code setting selectPoint
        console.warn("ws3d.viewer.map.onPickingElement not found. Using external click handler?");
    }

    // 태양 위치 보기를 위한 마우스 선택 이벤트 핸들러
    function sunPickingEventHandler(windowPosition, ecefPosition, cartographic, featureInfo) {
        sunlightAnalysis.selectPoint = new ws3d.common.OgcPoint(cartographic.longitude / Math.PI * 180, cartographic.latitude / Math.PI * 180, cartographic.height);

        sunlightAnalysis.createSunObject();
        // 태양 위치 표시 선택 이벤트 해제
        ws3d.viewer.canvas.style.cursor = "grab";
        ws3d.viewer.map.excludeTerrainModifierOnPicking = true;
        ws3d.viewer.map.onPickingElement.removeEventListener(sunPickingEventHandler);
        sunlightAnalysis.completeDrawGeometry();
    }
};

sunlightAnalysis.completeDrawGeometry = function () {
    console.log("Point Selected");
}

// UI에서 시간 변경시 기존 선택 위치에 현재 태양 위치를 마커로 표시
sunlightAnalysis.createSunObject = function (callbackFn) {
    // Safety check for ws3d
    if (typeof ws3d === 'undefined') return;

    if (sunlightAnalysis.selectPoint != null) {
        // 기존 객체 지우기
        ws3d.viewer.objectManager.removeGroupGeometries(sunlightAnalysis.sunObjectID);
        // 일조권 분석 대상 타일 객체
        const ThreeDTileLayerElement = ws3d.viewer.map.getElementArray();

        ws3d.viewer.navigation.createSunMarker(
            sunlightAnalysis.selectPoint,
            null,
            {
                image: sunlightAnalysis.spotmarkerS,
                width: 32,
                height: 64
            },
            {
                image: sunlightAnalysis.spotmarkerSunny,
                width: 32,
                height: 32
            },
            {
                text: '태양 위치',
                font: '16px S-Core Dream',
            },
            ThreeDTileLayerElement,
            sunlightAnalysis.sunObjectID,
            callbackFn
        );
    } else {
    }
};

sunlightAnalysis.runSunlight = function (interval, stTime, endTime, callbackFn) { //일조량
    if (sunlightAnalysis.selectPoint == null) {
        // Try to recover selectPoint if passed externally? 
        // For now, alert as original
        alert('분석 위치가 선택되지 않았습니다. 지도를 클릭해주세요.');
        return;
    }

    // Flexible interval check
    // Original: if(interval == 1 || interval == 5 || interval == 10 || interval == 15)
    // We allow 60 or others if user wants, but warn?
    // Let's keep strict for now or expand. User used 60.
    if (interval == 60) {
        // Allowed
    } else if (interval == 1 || interval == 5 || interval == 10 || interval == 15) {
        // Allowed
    } else {
        console.warn('권장 시간 간격(1,5,10,15,60)이 아닙니다. 진행합니다.');
        // return; // Disable return to allow experimentation
    }

    const tempDate = ws3d.common.JulianDate.toDate(ws3d.viewer.clock.currentTime); // 기존 설정 시간 저장용

    const table = null;
    sunlightAnalysis.ResultInfo = new Array();

    sunlightAnalysis.setPickFromRayAnalysisMode(sunlightAnalysis.selectPoint, (setPickFromRayDefaultValue, previousCameraState) => {
        let promiseChain = sunlightAnalysis._sunshineProc(stTime, interval, table, tempDate, previousCameraState, setPickFromRayDefaultValue);

        for (let i = stTime + 1; i <= endTime; i++) {
            promiseChain = promiseChain.then(() => sunlightAnalysis._sunshineProc(i, interval, table, tempDate, previousCameraState, setPickFromRayDefaultValue));
        }

        promiseChain = promiseChain.then(() => sunlightAnalysis._sunshineProc(null, interval, table, tempDate, previousCameraState, setPickFromRayDefaultValue));

        promiseChain = promiseChain.then(() => {
            // 카메라 위치를 원래 위치로 복구
            ws3d.viewer.scene.camera.flyTo({
                destination: previousCameraState.position,
                orientation: {
                    direction: previousCameraState.direction,
                    up: previousCameraState.up,
                    right: previousCameraState.right
                },
                duration: 0.5,
                complete: () => {
                    // Ensure callback is called
                    if (callbackFn) callbackFn(sunlightAnalysis.ResultInfo);
                }
            });
        });
    });
};

sunlightAnalysis._sunshineProc = function (hours, interval, table, tempDate, previousCameraState, setPickFromRayDefaultValue) {
    return new Promise((r1, r2) => {
        setTimeout(() => {
            if (hours != null) { // 일조량 계산 수행
                let sunshine_time = 0; // 일조시간
                // 설정 간격으로 일조량 체크 (Example: interval=10 -> 10, 20, 30, 40, 50, 60)
                for (let minutes = interval; minutes <= 60; minutes += interval) {

                    // 시간 설정
                    sunlightAnalysis.setClock(null, { hours: hours, minutes: minutes, seconds: 0 });

                    // 태양객체 생성 및 콜백 결과 처리
                    sunlightAnalysis.createSunObject(function (selectPointMarker, sunPointMarker, pickFromRay) {
                        try {
                            const selectPointPosition = ws3d.common.Cartesian3.fromDegrees(selectPointMarker.srcGeometry.x, selectPointMarker.srcGeometry.y, selectPointMarker.srcGeometry.z);
                            const sunPointPosition = ws3d.common.Cartesian3.fromDegrees(sunPointMarker.srcGeometry.x, sunPointMarker.srcGeometry.y, sunPointMarker.srcGeometry.z);
                        } catch (e) { }

                        // 선택지점-태양 사이의 선택된 객체가 없으면 일조시간
                        if (pickFromRay && pickFromRay.length == 0) {
                            // pickFromRay 안에 선택된 객체가 없으면 일조 시간 누적
                            sunshine_time += interval;
                        }
                    });
                }
                let jsonObj = null;
                jsonObj = null; jsonObj = new Object(); jsonObj.startHours = hours - 1; jsonObj.endHours = hours; jsonObj.sunLight = sunshine_time;
                sunlightAnalysis.ResultInfo.push(jsonObj);
                r1();
            } else { // 원래 시간으로 복구
                // Create table even if silent mode? Yes, because we scrape it.
                sunlightAnalysis.createSunlightResultTable(sunlightAnalysis.ResultInfo);

                sunlightAnalysis.setClock(null, { hours: tempDate.getHours(), minutes: tempDate.getMinutes(), seconds: tempDate.getSeconds() });
                sunlightAnalysis.createSunObject();
                sunlightAnalysis.initPickFromRayAnalysisMode(setPickFromRayDefaultValue);
                r1(); // IMPORTANT: Resolve promise here too
            }
        }, 200);
    })
}

// setClock 변경 수행
sunlightAnalysis.setClock = function (date, time) {
    const now = ws3d.common.JulianDate.toDate(ws3d.viewer.clock.currentTime);
    if (date == null) { // 시간만 변경했을 경우
        now.setHours(time.hours);
        now.setMinutes(time.minutes);
        now.setSeconds(time.seconds);
    } else { // 날짜만 변경했을 경우
        now.setFullYear(date.year);
        now.setMonth(Number(date.month) - 1);
        now.setDate(date.date);
    }
    const julianDate = ws3d.common.JulianDate.fromDate(now);
    ws3d.viewer.clock.currentTime = julianDate;
    ws3d.viewer.clock.startTime = julianDate.clone();
    julianDate.secondsOfDay = julianDate.secondsOfDay + 0.1;
    ws3d.viewer.clock.stopTime = julianDate.clone();
}

sunlightAnalysis.createSunlightResultTable = function (ResultInfo) {
    const existingTable = document.getElementById('sunlightResultTable');
    if (existingTable) {
        // Clear content logic
        existingTable.innerHTML = '';
        // existingTable.remove(); // Don't remove wrapper, clear it
    } else {
        // Create if missing (Backup)
        const newDiv = document.createElement('div');
        newDiv.id = 'sunlightResultTable';
        newDiv.style.display = 'none';
        document.body.appendChild(newDiv);
    }

    //테이블 생성
    const table = document.createElement('table'); // Changed from UL to TABLE for easier parsing if desired, but user code used UL.
    // Let's stick to user code structure (UL) or switch to Table?
    // The user's provided code uses UL but assigns class 'scope'.
    // BUT the user showed a screenshot of a TABLE. 
    // Wait, the USER'S CODE creates a UL: `document.createElement('ul');`
    // But the screenshot (Step 638) looks like a Table.
    // Maybe the user's code snippet implies a different styling.
    // I will use TABLE to match my parser expecting 'td', 'tr'.
    // OR I update my parser to handle UL/LI.
    // My parser in sunlight_analyzer.js expects TABLE/TR/TD.
    // So I will convert this generator to create a TABLE.

    table.style.width = "100%";
    table.border = "1";

    // Header
    const trHead = document.createElement('tr');
    trHead.innerHTML = `<th>시간</th><th>일조량</th>`;
    table.appendChild(trHead);

    let totSunlight = 0;

    ResultInfo.forEach((result) => {
        const tr = document.createElement('tr');
        const sunlightVal = parseInt(result.sunLight);
        totSunlight += sunlightVal;

        tr.innerHTML = `
            <td>${result.startHours} ~ ${result.endHours}</td>
            <td>${sunlightVal}</td>
        `;
        table.appendChild(tr);
    });

    const hours = Math.floor(totSunlight / 60);
    const minutes = totSunlight % 60;

    const trTotal = document.createElement('tr');
    trTotal.innerHTML = `
        <td>합계</td>
        <td>${hours}시간 ${minutes}분</td>
    `;
    table.appendChild(trTotal);

    const wrapper = document.getElementById('sunlightResultTable');
    if (wrapper) wrapper.appendChild(table);
}

// ... Additional helper functions from user code ...

sunlightAnalysis.setPickFromRayAnalysisMode = function (setPoint, callback) {
    // ... (Simplified version of user code, assuming ws3d functionality is intact) ...
    const terrainRenderHeight = setPoint.z + 10000;
    const objectRenderHeight = setPoint.z + 1000;

    // 3D Tiles 설정 변경
    // We assume ws3d is valid
    const mapElementArray = ws3d.viewer.map.getElementArray();
    const setPickFromRayDefaultValue = {
        wsFarDistanceFor3DTiles: ws3d.viewer.scene.frameState.camera.wsFarDistanceFor3DTiles,
        globeMaximumScreenSpaceError: ws3d.viewer.scene.globe.maximumScreenSpaceError,
        globePreloadSiblings: ws3d.viewer.scene.globe.preloadSiblings,
        globeTileCacheSize: ws3d.viewer.scene.globe.tileCacheSize,
        tilesetMaximumScreenSpaceErrorArray: []
    }

    for (let i = 0; i < mapElementArray.length; i++) {
        const element = mapElementArray[i];
        if (element._tileset instanceof Cesium.Cesium3DTileset && element.visible) {
            setPickFromRayDefaultValue.tilesetMaximumScreenSpaceErrorArray.push({
                id: element.id,
                maximumScreenSpaceError: element._tileset.maximumScreenSpaceError
            })
        }
    }

    // MASKING removed/minimized for performance/debugging clarity if needed
    // But keeping it creates the "Analysis Effect"

    // Call immediately for now to speed up test
    // ws3d.viewer.scene.screenSpaceCameraController.enableRotate = false; // ...

    // Just call callback with current state to start analysis
    // We skip the complex flyTo animation setup for speed if desired, 
    // BUT the user code relies on specific camera placement (looking down) to optimize rendering?
    // "pitch: -89" -> Top down view. This might be important for Ray casting accuracy?
    // Let's keep the setup logic but reduce delays.

    // 분석 시작 전 원래 위치 저장
    const previousCameraState = {
        position: ws3d.viewer.camera.position.clone(),
        direction: ws3d.viewer.camera.direction.clone(),
        up: ws3d.viewer.camera.up.clone(),
        right: ws3d.viewer.camera.right.clone()
    };

    // Go to Top-Down View
    ws3d.viewer.scene.camera.flyTo({
        destination: new ws3d.common.Cartesian3.fromDegrees(setPoint.x, setPoint.y, terrainRenderHeight),
        orientation: {
            heading: Cesium.Math.toRadians(0),
            pitch: Cesium.Math.toRadians(-89),
            roll: Cesium.Math.toRadians(0)
        },
        duration: 0.5, // Faster
        complete: () => {
            // Start optimization
            ws3d.viewer.scene.globe.maximumScreenSpaceError = 1.0;
            ws3d.viewer.scene.globe.preloadSiblings = true;

            // Proceed
            callback(setPickFromRayDefaultValue, previousCameraState);
        }
    });
}


sunlightAnalysis.initPickFromRayAnalysisMode = function (setPickFromRayDefaultValue) {
    // Restore
    ws3d.viewer.scene.globe.maximumScreenSpaceError = setPickFromRayDefaultValue.globeMaximumScreenSpaceError;
    ws3d.viewer.scene.globe.preloadSiblings = setPickFromRayDefaultValue.globePreloadSiblings;
    ws3d.viewer.scene.globe.tileCacheSize = setPickFromRayDefaultValue.globeTileCacheSize;

    // Cleanup masks
    const resultContainers = document.querySelectorAll(".ws-solarRights-mask-container");
    if (resultContainers) {
        resultContainers.forEach(el => el.remove());
    }
}
