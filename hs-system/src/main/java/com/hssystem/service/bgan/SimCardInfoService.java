package com.hssystem.service.bgan;

import com.hssystem.model.bgan.SimCardInfo;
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
public interface SimCardInfoService extends IService<SimCardInfo> {

    List<String> selectImsiGroupImsi();

    void updateBUserId(Long bUserId,List<String> imsiList);

    void setRedis();

    List<Integer> bUserIdListByImsiList(List<String> imsiList);

    void removeBUserId(Long id);

}
