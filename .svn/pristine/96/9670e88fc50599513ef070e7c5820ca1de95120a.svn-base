/**
 * sunlight_analyzer.js
 * V-World 공식 일조분석 API Wrapper (Debug v3.18 - Table Scraper)
 */

window.SunlightAnalyzer = {
    startSelectionMode: function () {
        if (!window.sunlightAnalysis) {
            alert("V-World API 로드 실패");
            return;
        }
        console.log("[SunlightAnalyzer v3.18] Start Selection Mode");
        try {
            window.sunlightAnalysis.drawPointOnMap();
        } catch (e) {
            console.error("Error calling drawPointOnMap:", e);
        }
    },

    executeAnalysis: function (startHour, endHour, interval, isSilent = false) {
        return new Promise((resolve, reject) => {
            if (!window.sunlightAnalysis) {
                return reject("V-World Sunlight Analysis API not loaded.");
            }

            console.log(`[SunlightAnalyzer v3.18] Executing Analysis: ${startHour}h ~ ${endHour}h (Interval: ${interval}m) Silent: ${isSilent}`);

            const nHourStart = parseInt(startHour);
            const nHourEnd = parseInt(endHour);
            const nInterval = parseInt(interval);
            let checkInterval;
            let observer = null;

            const cleanup = () => {
                if (checkInterval) clearInterval(checkInterval);
                if (observer) observer.disconnect();
                clearTimeout(timeoutId);
                clearTimeout(safetyTimer);
            };

            const timeoutId = setTimeout(() => {
                cleanup();
                reject("V-World API Response Timeout (90s).");
            }, 90000);

            const SAFETY_TIMEOUT_MS = 15000;
            const safetyTimer = setTimeout(() => {
                const overlay = document.getElementById('loadingOverlay');
                if (overlay) overlay.style.display = 'none';
                cleanup();
            }, SAFETY_TIMEOUT_MS);

            // [Silent Mode] Use MutationObserver to catch and hide table immediately
            const targetContainer = document.getElementById('sunlightResultTable') || document.body;

            observer = new MutationObserver((mutations) => {
                mutations.forEach((mutation) => {
                    // Check if nodes were added to #sunlightResultTable or body
                    const wrapper = document.getElementById('sunlightResultTable');
                    let table = null;

                    if (wrapper && wrapper.contains(mutation.target)) {
                        table = wrapper.querySelector('table');
                    } else {
                        // Fallback: check added nodes directly
                        mutation.addedNodes.forEach((node) => {
                            if (node.tagName === 'TABLE') table = node;
                            if (node.querySelector) table = node.querySelector('table') || table;
                        });
                    }

                    if (table) {
                        const txt = table.textContent || table.innerText || "";
                        if (txt.includes("시간") && (txt.includes("일조량") || txt.includes("비고"))) {
                            console.log("[SunlightAnalyzer] MutationObserver found table!");
                            const scrapedData = window.SunlightAnalyzer.parseTableData(table);
                            if (scrapedData.length > 0) {
                                console.log("[SunlightAnalyzer] Scraped data from observer:", scrapedData.length);
                                cleanup();
                                resolve(scrapedData);
                            }
                        }
                    }
                });
            });

            observer.observe(targetContainer, { childList: true, subtree: true });

            // Fallback Polling (Reduced frequency since Observer is active)
            checkInterval = setInterval(() => {
                const tables = document.getElementsByTagName('table');
                for (let t of tables) {
                    const txt = t.textContent || t.innerText || "";
                    if (txt.includes("시간") && (txt.includes("일조량") || txt.includes("비고"))) {
                        // Found table via polling
                        if (t.closest('#solarTableResult')) continue;

                        // Hide if silent
                        if (isSilent) {
                            let c = t;
                            while (c && c.parentElement !== document.body) c = c.parentElement;
                            if (c) c.style.cssText = "position:absolute !important; left:-9999px !important; top:-9999px !important; visibility:hidden !important; pointer-events:none !important;";
                        }

                        const scrapedData = window.SunlightAnalyzer.parseTableData(t);
                        if (scrapedData.length > 0) {
                            console.log("[SunlightAnalyzer] Polling scraped data:", scrapedData.length);
                            cleanup();
                            resolve(scrapedData);
                        }
                    }
                }
            }, 200);

            // Safety Timeout (30 seconds)
            setTimeout(() => {
                if (checkInterval || observer) {
                    console.warn("[SunlightAnalyzer] Analysis timed out (30000ms). Force resolving.");
                    cleanup();
                    resolve([]); // Return empty to allow flow to continue
                }
            }, 90000);

            try {
                window.sunlightAnalysis.runSunlight(nInterval, nHourStart, nHourEnd, function (resultInfo) {
                    console.log("[SunlightAnalyzer] Callback Fired. Result items:", resultInfo ? resultInfo.length : "0/null");

                    if (resultInfo && Array.isArray(resultInfo) && resultInfo.length > 0) {
                        const overlay = document.getElementById('loadingOverlay');
                        if (overlay) overlay.style.display = 'none';
                        cleanup();
                        resolve(resultInfo);
                    } else {
                        // Callback fired but no data -> Do NOT resolve yet.
                        // Wait for polling/scraping to find the table (V-World legacy behavior).
                        console.warn("[SunlightAnalyzer] Callback empty. Waiting for table scraper...");
                    }
                });
            } catch (e) {
                cleanup();
                console.error("Error calling runSunlight:", e);
                // Don't reject, resolve empty to keep app alive
                resolve([]);
            }
        });
    },

    parseTableData: function (table) {
        const data = [];
        try {
            const rows = table.getElementsByTagName('tr');
            for (let tr of rows) {
                const tds = tr.getElementsByTagName('td');
                if (tds.length >= 2) {
                    const timeTxt = (tds[0].textContent || tds[0].innerText).trim(); // "09:00" or "09:00~09:10" or "4 ~ 5"
                    const stateTxt = (tds[1].textContent || tds[1].innerText).trim(); // "일조" or "그림자" or "60"

                    // Skip header if it contains "시간"
                    if (timeTxt.includes("시간")) continue;

                    let isShadow = stateTxt.includes("그림자") ? 1 : 0;
                    let duration = 0;

                    // [Fix] Handle numeric duration (V-World Native Table: "60", "0", "10")
                    if (!isNaN(stateTxt) && stateTxt !== "") {
                        const val = parseInt(stateTxt, 10);
                        duration = val;
                        // If duration is 0, it is Shadow. If > 0, it is Sunny (partially or fully).
                        isShadow = (val === 0) ? 1 : 0;
                    } else {
                        // Text mode
                        isShadow = stateTxt.includes("그림자") ? 1 : 0;
                        duration = isShadow ? 0 : 10; // Default to 10 mins if text says sunny
                    }

                    data.push({
                        time: timeTxt,
                        shadow: isShadow,
                        duration: duration
                    });
                }
            }
        } catch (e) {
            console.error("Table parse error:", e);
        }
        return data;
    }
};

console.log("SunlightAnalyzer Module (V-World Wrapper v3.18) Loaded.");
