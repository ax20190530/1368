package com.hssystem.service.bganAttack.impl;

import com.alibaba.fastjson.JSONObject;
import com.hssystem.common.kafka.model.Runner2Config;
import com.hssystem.common.kafka.model.SimulateUserParamResp;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.dto.bganAttack.AdsorptionUserDTO;
import com.hssystem.mapper.bganAttack.AdsorbUserMapper;
import com.hssystem.model.bgan.SignalData;
import com.hssystem.model.bganAttack.AdsorbUser;
import com.hssystem.model.bganAttack.AttackRunner;
import com.hssystem.model.bganAttack.Task;
import com.hssystem.service.bgan.StrictControlService;
import com.hssystem.service.bganAttack.AdsorbUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import static com.hssystem.common.constant.KafkaConstants.ATTACK_TASK_2_USER_STATUS;
import static com.hssystem.common.constant.RedisConstants.*;
import static com.hssystem.common.ws.WsServerEndpoint.sendJsonToString;
import static com.hssystem.common.ws.WsServerEndpoint.sendStringMessageAll;
import static com.hssystem.utils.CommonUtils.mergeObjects;

import com.hssystem.service.bganAttack.AttackRunnerService;
import com.hssystem.utils.StringUtils;
import com.hssystem.vo.bgan.ImsiBUserVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-11-02
 */
@Service
public class AdsorbUserServiceImpl extends ServiceImpl<AdsorbUserMapper, AdsorbUser> implements AdsorbUserService {

    @Resource
    AdsorbUserMapper mapper;

    @Resource
    StrictControlService controlService;

    @Resource
    AttackRunnerService attackRunnerService;

    @Resource
    RedisCache redisCache;

    @Override
    public List<AdsorbUser> getAdsorbUserList() {
        return redisCache.getCacheList(REDIS_ADSORB_USER_DATA_LIST);
    }

    @Override
    public void getAdsorbUser(String runnerId) {
//        if (StringUtils.isEmpty(runnerId))return;
//        deleteAdsorbUser();
//        AttackRunner runner = attackRunnerService.getByRid(runnerId);
//        if (Objects.isNull(runner))return;
//        String config = runner.getConfig();
//        if (StringUtils.isEmpty(config))return;
//        Runner2Config runner2Config = JSONObject.parseObject(config, Runner2Config.class);
//        List<AdsorptionUserDTO> dtoList = runner2Config.getAdsorptionUser();
//        List<AdsorbUser> users = dtoList.stream().map(dto -> {
//            AdsorbUser adsorbUser = new AdsorbUser(0, dto.getImsi(), controlService.verifyControl(dto.getImsi(), null, null, null));
//            return setBUserName(adsorbUser);
//        }).collect(Collectors.toList());
//        if (users.size() == 0)return;
//        redisCache.setCacheList(REDIS_ADSORB_USER_DATA_LIST,users);
//        sendStringMessageAll(sendJsonToString(ATTACK_TASK_2_USER_STATUS, users, null, null), false);
    }

    @Override
    public void deleteAdsorbUser() {
        redisCache.deleteObject(REDIS_ADSORB_USER_DATA_LIST);
    }

    @Override
    public void handleAdsorbUser(String data) {
        if (StringUtils.isEmpty(data))return;
        AdsorbUser adsorbUser = JSONObject.parseObject(data, AdsorbUser.class);
        if (Objects.isNull(adsorbUser) || StringUtils.isEmpty(adsorbUser.getImsi()) || adsorbUser.getImsi().length() != 15)return;
        if (Objects.isNull(adsorbUser.getUeClass())){
            String ueStr = adsorbUser.getImsi().substring(6,9);
            if ("112".equals(ueStr))adsorbUser.setUeClass(12);
            if ("114".equals(ueStr))adsorbUser.setUeClass(14);
            if ("115".equals(ueStr))adsorbUser.setUeClass(13);
        }
        // 关联BUserName
        adsorbUser = setBUserName(adsorbUser);

        adsorbUser.setImportantLevel(controlService.verifyControl(adsorbUser.getImsi(),null,null,null));
        mapper.insert(adsorbUser);
        List<AdsorbUser> userList = getAdsorbUserList();
        AdsorbUser finalAdsorbUser = adsorbUser;
        List<AdsorbUser> nUserList = userList.stream()
                .map(user -> user.getImsi().equals(finalAdsorbUser.getImsi()) ? mergeObjects(user, finalAdsorbUser) : user)
                .collect(Collectors.toList());
        deleteAdsorbUser();
        if (nUserList.size()>0)redisCache.setCacheList(REDIS_ADSORB_USER_DATA_LIST,nUserList);
        sendStringMessageAll(sendJsonToString(ATTACK_TASK_2_USER_STATUS, nUserList, null, null), false);
    }

    @Override
    public void handleAdsorbUserList(SimulateUserParamResp resp) {
        List<AdsorbUser> userList = this.getAdsorbUserList();
        AdsorbUser adsorbUser = this.respToAdsorbUser(resp);
        if (Objects.isNull(adsorbUser))return;
        AdsorbUser oUser = userList.stream().filter(user -> user.getImsi().equals(adsorbUser.getImsi())).findFirst().orElse(null);
        if (Objects.isNull(oUser))userList.add(adsorbUser);
        else {
            userList = userList.stream()
                    .map(user -> user.getImsi().equals(adsorbUser.getImsi()) ? mergeObjects(user, adsorbUser) : user)
                    .collect(Collectors.toList());
        }
        deleteAdsorbUser();
        if (userList.size()>0)redisCache.setCacheList(REDIS_ADSORB_USER_DATA_LIST,userList);
        sendStringMessageAll(sendJsonToString(ATTACK_TASK_2_USER_STATUS, userList, null, null), false);
    }


    public AdsorbUser respToAdsorbUser(SimulateUserParamResp resp){
        if (Objects.isNull(resp))return null;
        AdsorbUser adsorbUser = new AdsorbUser();
        adsorbUser.setImsi(resp.getImsi());
        if (StringUtils.isNotEmpty(resp.getImsi()) && resp.getImsi().length() == 15) {
            String ueStr = resp.getImsi().substring(6,9);
            if ("112".equals(ueStr))adsorbUser.setUeClass(12);
            if ("114".equals(ueStr))adsorbUser.setUeClass(14);
            if ("115".equals(ueStr))adsorbUser.setUeClass(13);
        }
        // 关联BUserName
        adsorbUser = setBUserName(adsorbUser);
        adsorbUser.setImportantLevel(controlService.verifyControl(adsorbUser.getImsi(),null,null,null));
        if (StringUtils.isEmpty(resp.getImsiKeyKi()) || StringUtils.isEmpty(resp.getImsiKeyOpc()))adsorbUser.setStatus(8);
        else adsorbUser.setStatus(1);
        return adsorbUser;
    }

    private AdsorbUser setBUserName(AdsorbUser adsorbUser) {
        List<ImsiBUserVO> imsiBUserVOS = redisCache.getCacheList(IMSI_USER_INFO);

        if (adsorbUser.getImsi() != null && Objects.nonNull(imsiBUserVOS)) {
            Map<String, ImsiBUserVO> collect = imsiBUserVOS.stream().collect(Collectors.toMap(ImsiBUserVO::getImsi, Function.identity()));
            ImsiBUserVO imsiBUserVO = collect.get(adsorbUser.getImsi());
            if (Objects.nonNull(imsiBUserVO)) {
                adsorbUser.setBUserName(imsiBUserVO.getBUserName());
            }
        }
        return adsorbUser;
    }
}
