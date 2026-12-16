package com.hssystem.service.bgan;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.bgan.TargetInfoDTO;
import com.hssystem.model.bgan.TargetInfo;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-06-14
 */
public interface TargetInfoService extends IService<TargetInfo> {
    IPage<TargetInfo> getTargetInfoPage(TargetInfoDTO targetInfoDTO);

    void saveOrUpdateTarget(TargetInfo targetInfo);

    TargetInfo getTargetInfo(TargetInfoDTO targetInfoDTO);

    TargetInfo mergeTargetInfo(TargetInfo oInfo, TargetInfo nInfo);

}
