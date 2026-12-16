package com.hssystem.model.system;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="FleetAntennaStatus对象", description="链路状态信息")
@Data
public class FleetAntennaStatus {

   private Integer beaconFrequency;
   private String ip;
   private Integer isConnectSuccess;
   private Double longitude;
   private String name;
   private Integer port;
   private Integer runStatus; //卫星运行状态
   private Integer status; //灯的状态
   private String statusTime;
}
