package com.hssystem.vo.bganAttack;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.Date;

@ApiModel(value="TaskStatisticalInfoVO", description="")
@Data
public class InterferenceVO {

    private Date startTime;

    private Date endTime;

    private Long duration;

    private String spotBeamId;

    private String frequency;

    private String tbcnid;

}
