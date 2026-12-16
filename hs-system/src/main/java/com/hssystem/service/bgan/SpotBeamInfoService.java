package com.hssystem.service.bgan;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.bgan.SpotBeamInfoDTO;
import com.hssystem.model.bgan.SpotBeamInfo;
import com.hssystem.vo.bgan.BeanInfoVO;
import com.hssystem.vo.bgan.NarrowFreqInfoVO;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-05-15
 */
public interface SpotBeamInfoService extends IService<SpotBeamInfo> {

    Map<Integer, NarrowFreqInfoVO> getNarrowFreqInfoMap();

    NarrowFreqInfoVO addFwdSpotBeamInfo(BeanInfoVO beanInfoVO);

    NarrowFreqInfoVO addRetSpotBeamInfo(BeanInfoVO beanInfoVO);

    List<SpotBeamInfo> getSpotBeamInfoBySatelliteId(SpotBeamInfoDTO dto);

    SpotBeamInfo getSpotBeamInfo(SpotBeamInfoDTO dto);

    void batchUpdateInfo(List<SpotBeamInfo> spotBeamInfos);

    void generateListBySid(SpotBeamInfoDTO dto);

}
