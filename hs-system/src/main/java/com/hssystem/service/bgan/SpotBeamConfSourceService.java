package com.hssystem.service.bgan;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bgan.SpotBeamConfSource;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-18
 */
public interface SpotBeamConfSourceService extends IService<SpotBeamConfSource> {


    List<SpotBeamConfSource> getList();


    SpotBeamConfSource getSpotBeamConfSourceByType(Integer type);

}
