package com.future.my.rank;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class RankController {

    @Autowired
    private RankService rankService;

    // 1. 화면 이동용 (페이지 접속 시 기본 '전체 조회' 데이터 들고 이동)
    @GetMapping("/ranking")
    public String rankingPage(Model model) {
        // days 파라미터 없이 호출 -> Service에서 전체 기간으로 처리
        List<GenRankingVO> list = rankService.getGenSummaryTop50(null);
        
        model.addAttribute("rankingList", list);
        
        return "ranking";
    }

    // 2. AJAX 비동기 통신용 (버튼 클릭 시 데이터만 리턴)
    // 기존에 만드신 코드 활용
    @GetMapping("/pv/gen-summary")
    @ResponseBody
    public List<GenRankingVO> getGenSummary(@RequestParam(required = false) Integer days) {
        return rankService.getGenSummaryTop50(days);
    }
}