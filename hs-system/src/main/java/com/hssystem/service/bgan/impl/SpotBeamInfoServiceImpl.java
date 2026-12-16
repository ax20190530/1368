package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.dto.bgan.SpotBeamInfoDTO;
import com.hssystem.mapper.bgan.SpotBeamInfoMapper;
import com.hssystem.model.bgan.SpotBeamInfo;
import com.hssystem.service.bgan.SpotBeamInfoService;
import com.hssystem.vo.bgan.BeanInfoVO;
import com.hssystem.vo.bgan.NarrowFreqInfoVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-05-15
 */
@Service
public class SpotBeamInfoServiceImpl extends ServiceImpl<SpotBeamInfoMapper, SpotBeamInfo> implements SpotBeamInfoService {

    @Resource
    SpotBeamInfoMapper mapper;

    // 波束信息全局缓存
    public static Map<Integer, NarrowFreqInfoVO> narrowFreqInfoMap = new HashMap<>();

    private synchronized void addMap(Integer key,NarrowFreqInfoVO narrowFreqInfoVO){
        narrowFreqInfoMap.put(key,narrowFreqInfoVO);

    }

    public Map<Integer, NarrowFreqInfoVO> getNarrowFreqInfoMap() {
        return narrowFreqInfoMap;
    }

    /**
     *
     * @param beanInfoVO    波束信息集合
     */
    public NarrowFreqInfoVO addFwdSpotBeamInfo(BeanInfoVO beanInfoVO) {
        NarrowFreqInfoVO narrowFreqInfoVO = narrowFreqInfoMap.get(beanInfoVO.getSpotBeamId());
        if (Objects.isNull(narrowFreqInfoVO)) {
            narrowFreqInfoVO = new NarrowFreqInfoVO(beanInfoVO.getSpotBeamId());
        }
        narrowFreqInfoVO.setFwdFreq(beanInfoVO.getFrequency());

        narrowFreqInfoMap.put(narrowFreqInfoVO.getBeamId(), narrowFreqInfoVO);
        return narrowFreqInfoVO;
    }

    public NarrowFreqInfoVO addRetSpotBeamInfo(BeanInfoVO beanInfoVO) {
        NarrowFreqInfoVO narrowFreqInfoVO = narrowFreqInfoMap.get(beanInfoVO.getSpotBeamId());
        if (Objects.isNull(narrowFreqInfoVO)) {
            narrowFreqInfoVO = new NarrowFreqInfoVO(beanInfoVO.getSpotBeamId());
        }
        narrowFreqInfoVO.setRetFreq(beanInfoVO.getFrequency());

        narrowFreqInfoMap.put(narrowFreqInfoVO.getBeamId(), narrowFreqInfoVO);
        return narrowFreqInfoVO;
    }


    @Override
    public List<SpotBeamInfo> getSpotBeamInfoBySatelliteId(SpotBeamInfoDTO dto) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dayAgo = now.minusDays(dto.getDay());
        LambdaQueryWrapper<SpotBeamInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SpotBeamInfo::getSatelliteId, dto.getSatelliteId());
        wrapper.eq(SpotBeamInfo::getSystemType, dto.getSystemType());
        wrapper.isNotNull(SpotBeamInfo::getPosition);
//        wrapper.between(SpotBeamInfo::getUpdateTime,dayAgo,now);
        return mapper.selectList(wrapper);
    }


    public SpotBeamInfo getSpotBeamInfo(SpotBeamInfoDTO dto) {
        LambdaQueryWrapper<SpotBeamInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SpotBeamInfo::getSpotBeamId, dto.getSpotBeamId());
        wrapper.eq(SpotBeamInfo::getSatelliteId, dto.getSatelliteId());
        wrapper.eq(SpotBeamInfo::getSystemType, dto.getSystemType());
        return mapper.selectOne(wrapper);
    }

    @Override
    @Transactional
    public void batchUpdateInfo(List<SpotBeamInfo> spotBeamInfos) {
        updateBatchById(spotBeamInfos);
    }

    @Override
    @Transactional
    public void generateListBySid(SpotBeamInfoDTO dto) {
        if (checkGenerate(dto)) return;
        List<SpotBeamInfo> spotBeamInfos = new ArrayList<>();
        for (int i = 0; i <= dto.getGenerateNum(); i++) {
            SpotBeamInfo spotBeamInfo = new SpotBeamInfo();
            spotBeamInfo.setSatelliteId(dto.getSatelliteId());
            spotBeamInfo.setBeamType(2);
            spotBeamInfo.setSpotBeamId(i);
            spotBeamInfo.setSystemType(dto.getSystemType());
            spotBeamInfo.setUpdateTime(new Date());
            spotBeamInfos.add(spotBeamInfo);
        }
        saveBatch(spotBeamInfos);
    }

    private Boolean checkGenerate(SpotBeamInfoDTO dto) {
        if (dto.getGenerateNum() == null) return true;
        LambdaQueryWrapper<SpotBeamInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SpotBeamInfo::getSatelliteId, dto.getSatelliteId());
        wrapper.eq(SpotBeamInfo::getSystemType, dto.getSystemType());
        List<SpotBeamInfo> list = mapper.selectList(wrapper);
        if (list.size() == 0) return false;
        return true;
    }

    private List<SpotBeamInfo> getSpotBeamInfo() {
        return null;
    }
}
