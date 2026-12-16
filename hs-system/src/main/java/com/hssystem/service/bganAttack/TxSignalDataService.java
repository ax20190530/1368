package com.hssystem.service.bganAttack;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.bganAttack.TxSignalDataDTO;
import com.hssystem.model.bgan.SignalData;
import com.hssystem.model.bganAttack.TxSignalData;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-03-25
 */
public interface TxSignalDataService extends IService<TxSignalData> {

    TxSignalData insert(TxSignalData txSignalData);

    List<TxSignalData> getList();

    void deleteList();

    List<TxSignalData> getByTaskId(String taskId);

    void handleTxSignalData(JSONObject jo);

    void saveBatchData(List<SignalData> list,String taskId);

}
