package com.hssystem.mapper.bgan;

import com.hssystem.model.bgan.BDeviceInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hssystem.vo.bgan.ImeiBUserVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-11-06
 */
public interface BDeviceInfoMapper extends BaseMapper<BDeviceInfo> {

    List<String> selectDeviceGroupDevice();

    List<ImeiBUserVO> selectImeiAndBUser();

    List<Integer> bUserIdListByImeiList(@Param("imeiList") List<String> imeiList);

}
