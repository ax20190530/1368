package com.hssystem.service.bgan;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hssystem.dto.bgan.BUserInfoQueryDTO;
import com.hssystem.dto.bgan.BUserInfoSaveDTO;
import com.hssystem.model.bgan.BUserInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.vo.bgan.BUserInfoVO;
import com.hssystem.vo.sysUser.UserVO;

import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-11-06
 */
public interface BUserInfoService extends IService<BUserInfo> {

    IPage<BUserInfoVO> page(BUserInfoQueryDTO queryDTO);

    void edit(UserVO userVO, BUserInfoSaveDTO saveDTO);

    List<String> selectDeviceGroupDevice();

    List<String> selectImsiGroupImsi();

    void removeBUserById(Long id);

}
