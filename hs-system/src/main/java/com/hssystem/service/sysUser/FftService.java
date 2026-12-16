package com.hssystem.service.sysUser;

import com.hssystem.dto.system.FftDataDTO;
import com.hssystem.model.sysUser.FftData;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-08-30
 */
public interface FftService{

    void setting(FftDataDTO dto);

    void handleFftData(FftData fftData);

}
