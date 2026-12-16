package com.hssystem.dto.sysUser;

import com.hssystem.common.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="HelpInfoDTO对象", description="帮助信息")
@Data
public class HelpInfoDTO  extends PageParam {

    @ApiModelProperty(value = "类型  0： 设备组成 1: 工作模式说明  2：使用说明")
    private Integer infoType;

    @ApiModelProperty(value = "帮助信息 ID")
    private Long id;

    @ApiModelProperty(value = "关键信息")
    private String keyWord;
}
