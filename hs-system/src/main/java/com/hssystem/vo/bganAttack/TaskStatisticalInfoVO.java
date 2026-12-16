package com.hssystem.vo.bganAttack;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

@ApiModel(value="TaskStatisticalInfoVO", description="")
@Data
public class TaskStatisticalInfoVO {

    private Long disturbNum;

    private Long disconnectNum;

    private Boolean result;

    private List<InterferenceVO> infoList;

}
