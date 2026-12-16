package com.hssystem.service.bgan;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bgan.BearType;
import com.hssystem.vo.bgan.BearTypeVO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-05-16
 */
public interface BearTypeService extends IService<BearType> {
    List<BearTypeVO> getList();

    String getBearName(Integer bid);

    String getScope(Integer bid);

    Integer getBeamType(Integer bid);

}
