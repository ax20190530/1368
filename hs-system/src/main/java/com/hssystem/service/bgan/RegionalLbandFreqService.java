package com.hssystem.service.bgan;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.bgan.RegionalLbandFreqDTO;
import com.hssystem.model.bgan.RegionalLbandFreq;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-02-04
 */
public interface RegionalLbandFreqService extends IService<RegionalLbandFreq> {

    List<RegionalLbandFreq> handleStrXml(String xmlString);

    List<RegionalLbandFreq> getListBySid(Integer sid);

}
