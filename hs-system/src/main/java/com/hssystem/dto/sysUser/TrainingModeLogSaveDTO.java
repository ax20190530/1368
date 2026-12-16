package com.hssystem.dto.sysUser;

import com.fasterxml.jackson.annotation.JsonFormat;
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
 * @since 2024-10-22
 */
@Data
public class TrainingModeLogSaveDTO implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "主键ID")
    private Long id;
    @ApiModelProperty(value = "训练ID")
    private String trainingId;
    @ApiModelProperty(value = "类型（1-操作记录，2-操作正常，3-操作异常）")
    private Integer type;
    @ApiModelProperty(value = "任务模块（1-任务新增）")
    private String tackModule;
    @ApiModelProperty(value = "描述")
    private String details;
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}
