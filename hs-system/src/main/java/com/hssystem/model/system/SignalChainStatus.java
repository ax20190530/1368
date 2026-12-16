package com.hssystem.model.system;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="SignalChainStatus对象", description="链路状态信息")
@Data
public class SignalChainStatus {

   private Double GFSJ;
   private Integer JSSJ;
   private Integer havePower;
   private String ip;

   private Integer isConnectSuccess;
   private Integer isLowVoltage;
   private Integer isOverHeat;
   private Integer isOverVoltage;
   @ApiModelProperty(value = "1-开启收发模式，0-单接收模式")
   private Integer TR;
   private String name;
   private Integer port;
   private String statusTime;
   private Integer temperature;
   private Integer status;


//   /**
//    * 功放IP地址
//    */
//   @ApiModelProperty(value = "功放IP地址")
//   String amplifierIpAddr;
//
//   /**
//    * 接收L上衰减
//    */
//   @ApiModelProperty(value = "接收衰减值")
//   double rxGain;
//
//   /**
//    * 发射链路衰减
//    */
//   @ApiModelProperty(value = "发射衰减值")
//   double txGain;
//
//   /**
//    * 伺服IP地址
//    */
//   @ApiModelProperty(value = "伺服IP地址")
//   String servoIpAddr;
//
//   /**
//    * 温度
//    */
//   @ApiModelProperty(value = "温度")
//   private double temperature;
//
//   /**
//    * 电压
//    */
//   @ApiModelProperty(value = "电压")
//   private double voltage;
//
//   /**
//    * 故障信息
//    */
//   @ApiModelProperty(value = "故障信息")
//   private String errorMsg;
}
