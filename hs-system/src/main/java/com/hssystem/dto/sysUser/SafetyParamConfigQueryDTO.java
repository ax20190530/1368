package com.hssystem.dto.sysUser;

import com.hssystem.common.base.PageParam;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class SafetyParamConfigQueryDTO extends PageParam {

    @ApiModelProperty(value = "id")
    private Long id;
    @ApiModelProperty(value = "imsi号")
    private String imsi;
    @ApiModelProperty(value = "对密钥KI使用AES加密后的密文")
    private String kiAes;
    @ApiModelProperty(value = "对密钥OPC使用AES加密后的密文")
    private String opcAes;
    @ApiModelProperty(value = "导入用户ID")
    private Integer userId;
    @ApiModelProperty(value = "导入时间")
    private Date createTime;
    @ApiModelProperty(value = "保留字段1")
    private Integer rest1;
    @ApiModelProperty(value = "保留字段2")
    private String rest2;
    @ApiModelProperty(value = "描述")
    private String details;
    @ApiModelProperty(value = "电话")
    private String phoneNumber;
    @ApiModelProperty(value = "是否删除(0-否)")
    private Integer deleteFlag;


}
