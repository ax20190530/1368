package com.hssystem.service.bgan;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.bgan.DeviceLocationDTO;
import com.hssystem.model.bgan.DeviceLocation;
import com.hssystem.model.sysUser.GPSData;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-01-26
 */
public interface DeviceLocationService extends IService<DeviceLocation> {

    void handleDeviceLocation(GPSData gpsData);

    DeviceLocation get();

    List<DeviceLocation> getList(DeviceLocationDTO deviceLocationDTO);

    void saveLocation(DeviceLocationDTO dto);

}
