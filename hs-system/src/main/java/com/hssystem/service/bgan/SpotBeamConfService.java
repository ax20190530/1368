package com.hssystem.service.bgan;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bgan.SpotBeamConf;
import com.hssystem.vo.bgan.SpotBeamConfVO;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-03-02
 */
public interface SpotBeamConfService extends IService<SpotBeamConf> {


    SpotBeamConfVO getSpotBeamConf();

    SpotBeamConfVO saveOrUpdateSpotBeamConf(SpotBeamConf spotBeamConf);

    void handleSpotBeamConf(JSONObject jsonObject);

    void handleSpotBeamControl();

    void commandControlChannel();

    void commandControlSpotBeam();

}
