package com.future.my.ai.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.future.my.ai.dao.AiDao;
import com.future.my.ai.vo.PanelVO;

@Controller
public class AiController {

    @Autowired
    private AiDao aiDao;

    @Autowired
    private com.future.my.mapper.SystemMapper systemMapper;

    // Main 3D Map Page
    @GetMapping("/ai")
    public String mapPage(org.springframework.ui.Model model, jakarta.servlet.http.HttpSession session) {
        // [Modified] Allow Guest Access
        // Provide data needed by header fragment
        model.addAttribute("countries", systemMapper.selectCountrysList());
        return "ai/ai"; // maps to resources/templates/ai/ai.html
    }

    // Popup Window for AI Analysis
    @GetMapping("/solar/analysis")
    public String analysisPopup(jakarta.servlet.http.HttpSession session) {
        // [Modified] Allow Guest Access
        return "ai/popup_ai"; // maps to resources/templates/ai/popup_ai.html
    }

    // API: Get Solar Panels List (Replaces Python DB call)
    @GetMapping("/ai/api/panels")
    @ResponseBody
    public List<PanelVO> getPanels() {
        List<PanelVO> list = aiDao.getPanelList();

        // Calculate area for frontend if not done in SQL
        for (PanelVO vo : list) {
            if (vo.getPnlEff() > 0) {
                // Area = Power / (Eff * 1000)
                double area = vo.getPnlPower() / (vo.getPnlEff() * 1000.0);
                vo.setArea(Math.round(area * 1000.0) / 1000.0);
            } else {
                vo.setArea(2.0); // Fallback
            }
        }
        return list;
    }
}
