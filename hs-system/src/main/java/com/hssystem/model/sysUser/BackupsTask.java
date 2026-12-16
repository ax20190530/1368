package com.hssystem.model.sysUser;

import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 
 * </p>
 *
 * @author xxxx
 * @since 2024-10-18
 */
@ApiModel(value="BackupsTask对象", description="")
@Data
public class BackupsTask implements Serializable {

    private static final long serialVersionUID=1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "备份任务名称")
    private String name;

    @ApiModelProperty(value = "1-执行中，2-执行完成，3-取消")
    private Integer status;

    @ApiModelProperty(value = "数据备份起始时间")
    private Date taskBeginTime;

    @ApiModelProperty(value = "数据备份终止时间")
    private Date taskEndTime;

    @ApiModelProperty(value = "任务创建时间")
    private String createTime;

    @ApiModelProperty(value = "删除标识")
    @TableLogic(value = "0")
    private Integer deleteFlag;

    @ApiModelProperty(value = "数据库名称")
    private String databaseName;

    private String url;

}
