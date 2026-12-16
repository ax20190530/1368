package com.hssystem.service.bganAttack;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bganAttack.FecDataHistory;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-30
 */
public interface FecDataHistoryService extends IService<FecDataHistory> {

    /**
     * 根据载荷类型获取文件列表
     * @param bearTypeId
     * @return
     */
    List<FecDataHistory> getFileListByBearType(Integer bearTypeId);

    boolean saveFecDataHistory(FecDataHistory fecDataHistory);

    boolean deleteFecDataById(Integer fecDataId);
}
