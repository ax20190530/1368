package com.hssystem.service.bgan;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bgan.SatelliteInfo;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-18
 */
public interface SatelliteInfoService extends IService<SatelliteInfo> {

    List<SatelliteInfo> getList();

    String getName(Integer satelliteId);

}
