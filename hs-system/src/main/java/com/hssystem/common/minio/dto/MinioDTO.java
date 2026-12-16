package com.hssystem.common.minio.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="MinioDTO对象")
@Data
public class MinioDTO {

    @ApiModelProperty(value = "Minio桶名")
    private String bucket;

    @ApiModelProperty(value = "文件地址（不包含桶名，包含文件名与文件格式）")
    private String fileUrl;

}
