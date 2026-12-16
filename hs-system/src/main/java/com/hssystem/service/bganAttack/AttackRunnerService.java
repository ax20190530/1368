package com.hssystem.service.bganAttack;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.common.kafka.model.KafkaRunnerStatus;
import com.hssystem.dto.bganAttack.AttackRunnerDTO;
import com.hssystem.model.bganAttack.AttackRunner;
import com.hssystem.vo.bganAttack.AttackRunnerVO;

/**
 * <p>
 * 攻击模式运行记录信息， 包括攻击启停时间， 以及攻击时设备所在位置信息， 配置信息等等 服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-04
 */
public interface AttackRunnerService extends IService<AttackRunner> {

    AttackRunner get();

    AttackRunnerVO getVO();

    AttackRunner getRec();

    /**
     * 获取Kafka内模式状态
     * @return
     */
    KafkaRunnerStatus getKafkaRunnerStatus();

    Integer getRunWorkingMode();

    AttackRunnerVO saveRunner(AttackRunnerDTO dto);

    AttackRunnerVO updateRunner(AttackRunnerDTO dto);

    AttackRunner getByRid(String Rid);

    Boolean isRunnerScheduledFuture();

    void handleAttackRunner(JSONObject jo,Integer type);

    /**
     * 攻击状态、行动列表
     * 实现状态同步作为参照
     */
    void verifyAttackStatus(String strData);

    /**
     * 验证行动模式状态是否同步
     */
    void verifyRunnerStatus();

    Boolean checkRunningStatus(Integer workingMode);

}
