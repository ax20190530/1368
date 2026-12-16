package com.hssystem.service.bgan;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.bgan.SpotBeamMapDTO;
import com.hssystem.model.bgan.SpotBeamMap;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-01-22
 */
public interface SpotBeamMapService extends IService<SpotBeamMap> {
    List<SpotBeamMap> handleStrXml(String xmlString);
    List<SpotBeamMap> getSpotBeamMapByType(SpotBeamMapDTO spotBeamMapDTO);
    List<SpotBeamMap> getAllSpotBeamMap(SpotBeamMapDTO spotBeamMapDTO);
    SpotBeamMap isExit(SpotBeamMap spotBeamMap);
}
