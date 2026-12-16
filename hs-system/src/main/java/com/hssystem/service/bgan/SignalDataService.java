package com.hssystem.service.bgan;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.bgan.SignalDataQueryDTO;
import com.hssystem.dto.bgan.TimeQueryDTO;
import com.hssystem.model.bgan.SignalData;
import com.hssystem.vo.bgan.SpotBeamUserCountVO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-02-03
 */
public interface SignalDataService extends IService<SignalData> {

    SignalData handleStrXml(String xmlString);

    IPage<SignalData> getSignalPage(SignalDataQueryDTO queryDTO);

    List<String> selectImsiList(TimeQueryDTO queryDTO);

    List<Integer> selectSpotBeamIdList(TimeQueryDTO queryDTO);

    List<SignalData> getSignalList();

    List<SignalData> getSignalByImsi(String imsi);

    /**
     * 根据条件过滤5min内信令获取imsi
     * @param signalTbcnid
     * @param spotBeamId
     * @param ptmsi
     * @return
     */
    String getImsiByTsp(String signalTbcnid,Integer spotBeamId,String ptmsi);

    List<SignalData> getTargetList();

    SignalData getTargetInfoByUserId(String userId);

    List<SignalData> getTargetByImsi(String imsi);

    List<SpotBeamUserCountVO> getSpotBeamUserCount();

}
