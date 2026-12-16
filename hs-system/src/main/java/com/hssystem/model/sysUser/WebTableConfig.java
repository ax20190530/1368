package com.hssystem.model.sysUser;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.util.Date;

@Data
public class WebTableConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String tableId;
    private String field;
    private String offset;
    private Date createTime;
    private Date updateTime;
}
