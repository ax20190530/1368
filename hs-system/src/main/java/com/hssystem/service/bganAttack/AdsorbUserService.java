package com.hssystem.service.bganAttack;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.common.kafka.model.SimulateUserParamResp;
import com.hssystem.model.bganAttack.AdsorbUser;
import com.hssystem.model.bganAttack.Task;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-11-02
 */
public interface AdsorbUserService extends IService<AdsorbUser> {

    List<AdsorbUser> getAdsorbUserList();

    void getAdsorbUser(String runnerId);

   void deleteAdsorbUser();

    void handleAdsorbUser(String data);

    void handleAdsorbUserList(SimulateUserParamResp simulateUserParamResp);

}
