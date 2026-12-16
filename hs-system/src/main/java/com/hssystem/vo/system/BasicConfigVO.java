package com.hssystem.vo.system;

import com.hssystem.model.system.SignalChainConfig;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel(value="BasicConfigVO对象", description="基本配置信息")
@Data
public class BasicConfigVO {
    /**
     * 工作模式
     */
    @ApiModelProperty(value = "工作模式")
    Integer workingMode;

}
