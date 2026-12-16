package com.hssystem.model.bgan;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author xxxx
 * @since 2024-06-07
 */
@ApiModel(value="StrictControl对象", description="")
@Data
public class StrictControl implements Serializable {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "0:IMSI  1:IMEI  2: callnumber")
    private Integer controlType;

    private String controlContent;

    @ApiModelProperty(value = "-1: 白名单  0：其他 1： 一般  2： 重要")
    private Integer importantLevel;

    @ApiModelProperty(value = "用户名")
    private String owner;

    @ApiModelProperty(value = "账号")
    private String account;

    @ApiModelProperty(value = "备注")
    private String details;

    @ApiModelProperty(value = "0: 禁用  1：启用 -1： 删除状态")
    private Integer status;

    @ApiModelProperty(value = "严控创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    public StrictControl(){

    }

    public StrictControl(Long id,Integer controlType,String controlContent,Integer importantLevel,String owner,String account,String details,Integer status){
        this.id = id;
        this.controlType = controlType;
        this.controlContent = controlContent;
        this.importantLevel = importantLevel;
        this.owner = owner;
        this.account = account;
        this.details = details;
        this.status = status;
    }

}
