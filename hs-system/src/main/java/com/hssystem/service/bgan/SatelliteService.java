package com.hssystem.service.bgan;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.bgan.LocationDTO;
import com.hssystem.model.bgan.Satellite;
import com.hssystem.vo.bgan.SatelliteVO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-01-19
 */
public interface SatelliteService extends IService<Satellite> {
    List<SatelliteVO> handleStrXml(String xmlString);

    List<SatelliteVO> getListVO();

    List<SatelliteVO> getListByLocation(LocationDTO dto);

    SatelliteVO getBySid(Integer sid);

    Integer getGlobalFreqById(Integer sid);

}
