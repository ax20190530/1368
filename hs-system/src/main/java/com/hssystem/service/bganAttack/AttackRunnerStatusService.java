package com.hssystem.service.bganAttack;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bganAttack.AttackRunnerStatus;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-19
 */
public interface AttackRunnerStatusService extends IService<AttackRunnerStatus> {

    List<AttackRunnerStatus> getList();

    String getByStatus(Integer status);

}
