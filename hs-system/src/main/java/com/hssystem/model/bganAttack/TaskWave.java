package com.hssystem.model.bganAttack;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.util.Date;

@Data
public class TaskWave {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer taskId;
    private Integer wave;
    private Date startTime;
    private Date endTime;
    private Date createTime;

}
