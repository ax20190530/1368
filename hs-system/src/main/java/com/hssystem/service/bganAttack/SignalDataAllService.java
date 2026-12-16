package com.hssystem.service.bganAttack;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hssystem.dto.bgan.TimeQueryDTO;
import com.hssystem.dto.bganAttack.SignalDataAllQueryDTO;
import com.hssystem.model.bganAttack.SignalDataAll;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * VIEW 服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-11-01
 */
public interface SignalDataAllService extends IService<SignalDataAll> {

    IPage<SignalDataAll> page(SignalDataAllQueryDTO queryDTO);

    List<String> selectImsiList(TimeQueryDTO queryDTO);

    List<Integer> selectSpotBeamIdList(TimeQueryDTO queryDTO);


}
