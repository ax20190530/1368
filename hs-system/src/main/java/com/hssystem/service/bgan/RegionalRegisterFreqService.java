package com.hssystem.service.bgan;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.bgan.RegionalRegisterFreqDTO;
import com.hssystem.model.bgan.RegionalRegisterFreq;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-02-04
 */
public interface RegionalRegisterFreqService extends IService<RegionalRegisterFreq> {

    List<RegionalRegisterFreq> handleStrXml(String xmlString);

//    RegionalRegisterFreq getBySid(Integer sid);

//    List<RegionalRegisterFreq> getListBySids(RegionalRegisterFreqDTO dto);

}
