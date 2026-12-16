package com.hssystem.service.bgan;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bgan.UeClass;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-05-16
 */
public interface UeClassService extends IService<UeClass> {

    List<UeClass> getList();

}
