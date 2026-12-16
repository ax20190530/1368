package com.hssystem.model.bgan;

import com.baomidou.mybatisplus.annotation.TableId;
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
 * @since 2024-06-14
 */
@ApiModel(value="TargetInfo对象", description="")
@Data
public class TargetInfo implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "用户ID")
    @TableId
    private String userId;

    @ApiModelProperty(value = "用户名")
    private String targetName;

    @ApiModelProperty(value = "重要程度等级")
    private Integer importantLevel;

    private String imsi;

    private String imei;

    @ApiModelProperty(value = "电话号码")
    private String callNumber;

    private String ptmsi;

    private String tmsi;

    private String imeisv;

    private String ipAddress;

    private String description;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

}
