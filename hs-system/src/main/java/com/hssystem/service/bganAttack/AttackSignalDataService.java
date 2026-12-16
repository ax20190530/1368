package com.hssystem.service.bganAttack;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.bganAttack.AttackSignalDataDTO;
import com.hssystem.model.bganAttack.AttackSignalData;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-03-25
 */
public interface AttackSignalDataService extends IService<AttackSignalData> {

    AttackSignalData handleAttackSignalData(String strData);

    AttackSignalData insert(AttackSignalData attackSignalData);

    List<AttackSignalData> getByTaskId(AttackSignalDataDTO dto);

}
