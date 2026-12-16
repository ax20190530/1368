package com.hssystem.service.bganAttack.impl;


import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.mapper.bganAttack.TaskWaveMapper;
import com.hssystem.model.bganAttack.TaskWave;
import com.hssystem.service.bganAttack.TaskWaveService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-03-25
 */
@Service
@Slf4j
@DS(DataSourceConstants.BGAN_ATTACK)
public class TaskWaveServiceImpl extends ServiceImpl<TaskWaveMapper, TaskWave> implements TaskWaveService {

}
