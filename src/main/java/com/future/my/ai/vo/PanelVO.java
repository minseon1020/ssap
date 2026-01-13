package com.future.my.ai.vo;

import lombok.Data;

@Data
public class PanelVO {
    private String pnlId;
    private String pnlName;
    private double pnlPower;
    private double pnlEff;

    // Derived property for convenience
    private double area;
}
