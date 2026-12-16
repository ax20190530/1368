package com.hssystem.service.sysUser;

import com.hssystem.dto.sysUser.DataManageDTO;
import com.hssystem.dto.sysUser.SysConfigSaveDTO;
import com.hssystem.model.system.SignalChainStatus;
import com.hssystem.model.system.SysConfig;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.vo.SchemaTableInfoVO;
import com.hssystem.vo.sysUser.AlarmConfigVO;
import com.hssystem.vo.sysUser.PowerAmplifierInfo;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-15
 */
public interface SysConfigService extends IService<SysConfig> {
    /**
     * 获取alarm配置信息
     * @return
     */
    AlarmConfigVO getAlarmConfig();

    /**
     * 根据Key更新相应配置信息
     * @param key
     * @param value
     * @return
     */
    boolean updateByKey(String key, String value);


    SysConfig getConfigValue(String key);

    String getValue(String key);

    void savePowerAmplifierInfoList(SysConfigSaveDTO saveDTO);

    void saveAntennaInfo(SysConfigSaveDTO saveDTO);

    SysConfig save(SysConfigSaveDTO saveDTO);

    List<SignalChainStatus> powerAmplifierInfoList();

    // 查询数据管理设置
    DataManageDTO getDataManageTimeConfig();


    void setDataManageTimeConfig(DataManageDTO dataManageDTO);


    void executeScheduled(DataManageDTO dataManageDTO);

    Integer getWorkModel();


    /**
     * 下发功放配置
     * @param sysConfig
     */
    void sendAmplifierConfigWorkModel(List<PowerAmplifierInfo> sysConfig);


    void stopService(String serviceName);

    void startService(String serviceName,String serviceJar);

    void restartService(String serviceName,String serviceJar);


    List<PowerAmplifierInfo> selectPowerAmplifierInfoList();

}
