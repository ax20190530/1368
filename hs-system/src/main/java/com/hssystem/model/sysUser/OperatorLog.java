package com.hssystem.model.sysUser;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.Date;

/**
 * <p>
 *
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
@ApiModel(value = "OperatorLog对象", description = "操作日志")
@Data
public class OperatorLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "日志ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty(value = "账号")
    private String account;

    @ApiModelProperty(value = "模块名称/菜单ID")
    private Long modularId;

    @ApiModelProperty(value = "详情")
    private String operatorDetails;

    @ApiModelProperty(value = "结果")
    private Long status;

    @ApiModelProperty(value = "工作模式: 0: 侦察模式")
    private Integer workingMode;

    @ApiModelProperty(value = "任务模式")
    private Integer taskTypeId;

    @ApiModelProperty(value = "任务ID")
    private String taskId;

    @ApiModelProperty(value = "操作时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

}
