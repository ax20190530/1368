package com.hssystem.vo.bgan;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Data
public class NarrowFreqInfoVO {
    @ApiModelProperty(value = "波束ID")
    private Integer beamId;
    @ApiModelProperty(value = "前向频点集合")
    private Set<Integer> fwdFreqList;
    @ApiModelProperty(value = "反向频点集合")
    private Set<Integer> retFreqList;


    public NarrowFreqInfoVO() {
    }

    public NarrowFreqInfoVO(Integer beamId) {
        this.beamId = beamId;
    }


    public void setFwdFreq(Integer freq) {
        if (fwdFreqList == null){
            fwdFreqList = new HashSet<>();
        }
        fwdFreqList.add(freq);
    }

    public void setRetFreq(Integer freq) {
        if (retFreqList == null){
            retFreqList = new HashSet<>();
        }
        retFreqList.add(freq);
    }
}
