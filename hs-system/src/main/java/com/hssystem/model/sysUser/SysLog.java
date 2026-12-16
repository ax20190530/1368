package com.hssystem.model.sysUser;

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
 * @since 2024-07-02
 */
@ApiModel(value="SysLog对象", description="系统日志")
@Data
public class SysLog implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "日志ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "日志时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty(value = "服务模块")
    private String modular;

    @ApiModelProperty(value = "级别")
    private String level;

    @ApiModelProperty(value = "日志内容")
    private String message;

    @ApiModelProperty(value = "异常内容")
    private String exception;
}
