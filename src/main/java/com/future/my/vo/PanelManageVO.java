package com.future.my.vo;

import lombok.Data;
import java.util.Date;

@Data
public class PanelManageVO {
    private String custSysId;      
    private String ownerId;        
    private String ownerName;      
    private String systemName;     
    private double lat;            
    private double lon;           
    private int panelCount;        
    private double panelMaxPower;
    private double capacity;       
    private String source;         
    private String status;
    private String panelName;
    private Date regDate;
    private String rejectReason;
}