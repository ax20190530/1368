package com.hssystem.service.sysUser.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hssystem.common.enums.SysLogLevel;
import com.hssystem.dto.sysUser.TrainingModeLogQueryDTO;
import com.hssystem.dto.sysUser.TrainingModeLogSaveDTO;
import com.hssystem.model.sysUser.SysLog;
import com.hssystem.model.sysUser.TrainingModeLog;
import com.hssystem.mapper.sysUser.TrainingModeLogMapper;
import com.hssystem.service.sysUser.SysLogService;
import com.hssystem.service.sysUser.TrainingModeLogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.service.system.DevOpsService;
import com.hssystem.utils.StringUtils;
import com.hssystem.vo.sysUser.TrainingLogResultVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-10-22
 */
@Service
public class TrainingModeLogServiceImpl extends ServiceImpl<TrainingModeLogMapper, TrainingModeLog> implements TrainingModeLogService {

    @Resource
    private DevOpsService devOpsService;
    @Resource
    private SysLogService sysLogService;

    @Override
    public IPage<TrainingModeLog> page(TrainingModeLogQueryDTO queryDTO){
        LambdaQueryWrapper<TrainingModeLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainingModeLog::getTrainingId, queryDTO.getTrainingId());
        wrapper.orderByDesc(TrainingModeLog::getCreateTime);
        return baseMapper.selectPage(new Page<>(queryDTO.getPageNum(),queryDTO.getPageSize()),wrapper);
    }

    @Override
    public List<TrainingModeLog> selectListByTrainingId(String trainingId) {
        LambdaQueryWrapper<TrainingModeLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainingModeLog::getTrainingId, trainingId);
        wrapper.orderByDesc(TrainingModeLog::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public void save(TrainingModeLogSaveDTO saveDTO) {
        String trainingMode = devOpsService.getTrainingMode();
        if (StringUtils.isEmpty(trainingMode) || Integer.parseInt(trainingMode) == 0) {
            return;
        }
        TrainingModeLog trainingModeLog = new TrainingModeLog();
        BeanUtils.copyProperties(saveDTO, trainingModeLog);
        baseMapper.insert(trainingModeLog);
    }

    /**
     * 训练模式分析结论
     * @param queryDTO
     * @return
     */
    @Override
    public TrainingLogResultVO selectResultByTrainingId(TrainingModeLogQueryDTO queryDTO) {
        // 返回结果
        TrainingLogResultVO trainingLogResultVO = new TrainingLogResultVO();
        String trainingMode = devOpsService.getTrainingMode();
        if (StringUtils.isEmpty(trainingMode) || Integer.parseInt(trainingMode) == 0) {
            return trainingLogResultVO;
        }
        List<TrainingModeLog> trainingModeLogs = this.selectListByTrainingId(queryDTO.getTrainingId());
        if (trainingModeLogs.size() == 0) {
            trainingLogResultVO.setTrainingModelResult("未进行训练操作！");
        } else {
            Map<Integer, Long> collect = trainingModeLogs.stream().collect(Collectors.groupingBy(TrainingModeLog::getType, Collectors.counting()));
            // 查询异常日志数
            Long aLong = collect.get(3);
            if (null == aLong) {
                trainingLogResultVO.setTrainingModelResult("符合操作步骤，未出现操作异常！");
            } else {
                trainingLogResultVO.setTrainingModelResult("不符合操作步骤，出现" + aLong + "次操作异常！");
            }
        }

        if (queryDTO.getBeginTime() == null || queryDTO.getEndTime() == null) {
            return trainingLogResultVO;
        }

        List<SysLog> sysLogs = sysLogService.selectSysLogList(queryDTO.getBeginTime(), queryDTO.getEndTime());
        if (sysLogs.size() == 0) {
            trainingLogResultVO.setFacilityResult("未产生相应日志！");
            return trainingLogResultVO;
        } else {
            List<SysLog> logs = sysLogs.stream().filter(log -> SysLogLevel.ERROR.getLevel().equals(log.getLevel())).collect(Collectors.toList());
            trainingLogResultVO.setErrorLogs(logs);
            // 查询设备异常日志数
            if (logs.size() == 0) {
                trainingLogResultVO.setFacilityResult("未出现设备异常！");
            } else {
                trainingLogResultVO.setFacilityResult("出现" + logs.size() + "条设备异常！");
            }
        }
        return trainingLogResultVO;
    }
}
