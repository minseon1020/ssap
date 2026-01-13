package com.future.my.rank;

import java.math.BigDecimal;

import lombok.Data;
@Data
public class GenRankingVO {

    private String custSystemId;
    private String systemName;
    private BigDecimal totalGen;
    private BigDecimal totalPredGen;
    private BigDecimal perfRatio;

}
 