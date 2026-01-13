package com.future.my.vo;

import lombok.Data;

@Data
public class InverterInfoVO {
    private String invId;       // INV_ID
    private String mfId;        // MF_ID
    private Double invPower;    // INV_POWER
    private Double invEff;      // INV_EFF
    private Integer mpptCnt;    // MPPT_CNT
    private String invName;     // INV_NAME
}