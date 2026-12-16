package com.hssystem.service.sysUser;

import com.hssystem.model.sysUser.BatData;
import com.hssystem.model.sysUser.SysFpgaChannelConfig;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.vo.system.FPGAProcessInfoVO;

import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-08-30
 */
public interface SysFpgaChannelConfigService extends IService<SysFpgaChannelConfig> {

    void saveByFpgaProcessInfo(FPGAProcessInfoVO saveDTO);

    // 启用配置
    void saveIsUseByTure(Integer id);

    List<SysFpgaChannelConfig> selectList();

    void delFPGAChannelConfigById(Integer id);

    void loadFPGAProcess(FPGAProcessInfoVO fpgaProcessInfoVO);

    void handleFPGAProcess(BatData batData);

    /**
     * 根据频点、波束进行通道控守
     *
     * @param freq          控守频点
     * @param spotBeamId    频点所在波束
     */
    void managerChannel(Integer freq, Integer spotBeamId);
}
