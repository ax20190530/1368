package com.hssystem.model.common;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

@ApiModel(value="SpotBeamControlResult", description="根据经纬度获取宽点波束列表、窄点波束列表")
@Data
public class SpotBeamControlResult {

    private List<Integer> wideDots;

    private List<Integer> narrowDots;
}
