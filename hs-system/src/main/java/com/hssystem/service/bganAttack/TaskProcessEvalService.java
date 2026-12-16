package com.hssystem.service.bganAttack;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bganAttack.TaskProcessEval;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-23
 */
public interface TaskProcessEvalService extends IService<TaskProcessEval> {

    List<TaskProcessEval> getByTaskId(String taskId,Integer source);

    /**
     * 评估插入结点
     * @param taskId
     * @param signalType
     */
    void estimateTaskProcessEval(String taskId,Long signalDataId,Long attackSignalDataId,Integer signalType);

    /**
     * 传递插入结点
     * @param jo
     */
    void handleTaskProcessEval(JSONObject jo);

}
