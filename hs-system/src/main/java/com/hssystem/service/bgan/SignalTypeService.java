package com.hssystem.service.bgan;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bgan.SignalType;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-04-08
 */
public interface SignalTypeService extends IService<SignalType> {

    List<SignalType> getList();

    String getSignalTypeById(Integer id);

}
