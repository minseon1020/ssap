package com.future.my.rank;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired; // 혹은 RequiredArgsConstructor

@Service
public class RankService {
    
    @Autowired // 또는 생성자 주입
    private RankMapper rankMapper;

    public List<GenRankingVO> getGenSummaryTop50(Integer days) {
        // days가 null이면 전체 기간으로 간주하여 Mapper 호출
        // 유효성 검사 로직(예외 처리)을 제거하거나, 
        // 0 이하인 경우 null로 처리하여 Mapper에서 동적 쿼리를 타게 합니다.
        
        if (days != null && days <= 0) {
             days = null; // 0이나 음수가 들어오면 전체 조회로 처리
        }

        return rankMapper.selectGenSummaryTop50(days);
    }
}