package com.hssystem.service.bgan;

import com.hssystem.model.bgan.BDeviceInfo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-11-06
 */
public interface BDeviceInfoService extends IService<BDeviceInfo> {

    List<String> selectDeviceGroupDevice();

    void updateBUserId(Long bUserId,List<String> imeiList);

    void setRedis();

    List<Integer> bUserIdListByImeiList(List<String> imeiList);

    void removeBUserId(Long bUserId);
}
