package com.hssystem.model.sysUser;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class FacilityStatusHistory {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String statusInfo;
    private String createTime;
}
