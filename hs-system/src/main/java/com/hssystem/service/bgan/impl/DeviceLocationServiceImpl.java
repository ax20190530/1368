package com.hssystem.service.bgan.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.dto.bgan.DeviceLocationDTO;
import com.hssystem.mapper.bgan.DeviceLocationMapper;
import com.hssystem.model.bgan.DeviceLocation;
import com.hssystem.model.sysUser.GPSData;
import com.hssystem.scheduled.UpdateLocalDate;
import com.hssystem.service.bgan.DeviceLocationService;
import com.hssystem.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;

import static com.hssystem.common.constant.DeviceLocationConstants.SOURCE_TYPE_1;
import static com.hssystem.common.constant.LoggerConstants.SYS_USER;
import static com.hssystem.common.constant.RedisConstants.REDIS_DEVICE_LOCATION;
import static com.hssystem.common.constant.SqlConstants.LIMIT_1;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-01-26
 */
@Service
@Slf4j
public class DeviceLocationServiceImpl extends ServiceImpl<DeviceLocationMapper, DeviceLocation> implements DeviceLocationService {

    @Resource
    DeviceLocationMapper mapper;

    @Resource
    RedisCache redisCache;

    @Override
    public void handleDeviceLocation(GPSData gpsData) {
        if (Objects.isNull(gpsData) || (gpsData.getMLongitude() == 0 && gpsData.getMLatitude() == 0))return ;
        DeviceLocation location = new DeviceLocation(Double.valueOf(gpsData.getMAltitude()), Double.valueOf(gpsData.getMLongitude()), Double.valueOf(gpsData.getMLatitude()), gpsData.getSatelliteTime());
        mapper.insert(location);
        redisCache.setCacheObject(REDIS_DEVICE_LOCATION,location);
        //判断GPS时间与系统时间差值是否相差60s
//        Date satelliteTime = location.getSatelliteTime();
//        long nowTime = System.currentTimeMillis();
        if (Objects.isNull(location.getSatelliteTime()))return;
//        boolean isUpdate = Math.abs(satelliteTime.getTime() - nowTime) > 60000;
//        if (isUpdate)updateSystemTime(satelliteTime);

        UpdateLocalDate.addReportTimeMap(2, new UpdateLocalDate.ReportDateVO(location.getSatelliteTime(), 2, System.currentTimeMillis()));
    }

    @Override
    public DeviceLocation get() {
        try {
            DeviceLocation deviceLocation = redisCache.getCacheObject(REDIS_DEVICE_LOCATION);
            if (!StringUtils.isNull(deviceLocation))return deviceLocation;
            LambdaQueryWrapper<DeviceLocation> wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByDesc(DeviceLocation::getCreateTime).last(LIMIT_1);
            deviceLocation = mapper.selectOne(wrapper);
            if (StringUtils.isNull(deviceLocation))return null;
            redisCache.setCacheObject(REDIS_DEVICE_LOCATION,deviceLocation);
            return deviceLocation;
        }catch (Exception e){
            log.error("DeviceLocationServiceImpl get Exception", e);
            return null;
        }
    }

    @Override
    public List<DeviceLocation> getList(DeviceLocationDTO deviceLocationDTO) {
        try {
            LambdaQueryWrapper<DeviceLocation> wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByDesc(DeviceLocation::getCreateTime);
            Calendar calendar = Calendar.getInstance();
            Date eTime = new Date();
            calendar.setTime(eTime);
            calendar.add(Calendar.SECOND,-deviceLocationDTO.getTime());
            Date sTime = calendar.getTime();
            wrapper.between(DeviceLocation::getCreateTime,sTime,eTime);
            return mapper.selectList(wrapper);
        }catch (Exception e){
            log.error("DeviceLocationServiceImpl getList Exception", e);
            return new ArrayList<>();
        }
    }

    @Override
    public void saveLocation(DeviceLocationDTO dto) {
        DeviceLocation location = new DeviceLocation();
        BeanUtils.copyProperties(dto,location);
        location.setSatelliteTime(new Date());
        location.setSourceType(SOURCE_TYPE_1);
        mapper.insert(location);
        redisCache.setCacheObject(REDIS_DEVICE_LOCATION,location);
    }
}
