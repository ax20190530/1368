package com.hssystem.common.ws.model;

import io.swagger.annotations.ApiModel;
import lombok.Data;

@ApiModel(value="WebSocket发送前端的结构对象")
@Data
public class WsSendStructure {

    private Integer code;

    private Object data;

    private String level;

    private String message;

}
