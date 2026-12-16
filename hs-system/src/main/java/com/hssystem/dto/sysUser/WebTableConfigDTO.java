package com.hssystem.dto.sysUser;

import lombok.Data;

import java.util.Date;

@Data
public class WebTableConfigDTO {

    private Long id;
    private String tableId;
    private String field;
    private String offset;
    private Date createTime;
    private Date updateTime;
}
