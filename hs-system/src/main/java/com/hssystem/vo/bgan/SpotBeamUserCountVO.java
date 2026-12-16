package com.hssystem.vo.bgan;

import com.hssystem.vo.sysUser.FreqUserNum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel(value="SpotBeamUserCountVO对象", description="")
@Data
public class SpotBeamUserCountVO {

    @ApiModelProperty(value = "波束Id")
    private Integer spotBeamId;

    private List<FreqUserNum> freqUserNums;

}
