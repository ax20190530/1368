package com.hssystem.vo.system;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel(value="SendDataByBearTypeStatusVo对象", description="按照载荷类型发送数据状态")
@Data
public class SendDataByBearTypeStatusVO {

    /**
     * 载荷类型Id
     */
    @ApiModelProperty(value = "载荷类型Id")
    private Integer bearTypeId;

    /**
     * 发射频点
     */
    @ApiModelProperty(value = "发射频点")
    private Integer freq;

    /**
     * 方向
     */
    @ApiModelProperty(value = "方向 0: 前向 1： 反向")
    private Integer direction;
    @ApiModelProperty(value = "载荷类型为反向时，传值二选一（0-LBB/FBB、1-SBB）")
    private Integer sbbFlag;

    /**
     * fec数据 id
     */
    @JsonProperty("FECDataId")
    @ApiModelProperty(value = "fec数据 id")
    private Integer FECDataId;

    /**
     * 发射状态
     */
    @ApiModelProperty(value = "发射状态 0: 停止发射  1：正在发射")
    private Integer status;

    /**
     * 发射日志
     */
    @ApiModelProperty(value = "发射日志")
    private List<String> sendLog;

    /**
     * 返送数据任务ID
     */
    @ApiModelProperty(value = "id")
    private long id;


    /**
     * 添加发送日志， 保持最新100条记录
     * @param log
     */
    public void addSendLog(String log){
        sendLog.add(log);
        if(sendLog.size() > 100){
            sendLog.remove(0);
        }
    }
}
