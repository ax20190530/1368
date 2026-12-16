package com.hssystem.dto.sysUser;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class BackupTaskSaveDTO {

    @ApiModelProperty(value = "备份任务名称")
    private String name;

    @ApiModelProperty(value = "数据备份起始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date taskBeginTime;

    @ApiModelProperty(value = "数据备份终止时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date taskEndTime;

    @ApiModelProperty(value = "数据库名称")
    private String databaseName;

    private String url;


}
