package com.hssystem.service.sysUser;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hssystem.dto.sysUser.TrainingModeLogQueryDTO;
import com.hssystem.dto.sysUser.TrainingModeLogSaveDTO;
import com.hssystem.model.sysUser.TrainingModeLog;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.vo.sysUser.TrainingLogResultVO;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-10-22
 */
public interface TrainingModeLogService extends IService<TrainingModeLog> {

    IPage<TrainingModeLog> page(TrainingModeLogQueryDTO queryDTO);

    List<TrainingModeLog> selectListByTrainingId(String trainingId);

    void save(TrainingModeLogSaveDTO saveDTO);


    TrainingLogResultVO selectResultByTrainingId(TrainingModeLogQueryDTO queryDTO);


}
