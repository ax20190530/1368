package com.hssystem.mapper.bgan;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hssystem.dto.bgan.BUserInfoQueryDTO;
import com.hssystem.model.bgan.BUserInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hssystem.vo.bgan.BUserInfoVO;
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
public interface BUserInfoMapper extends BaseMapper<BUserInfo> {

    IPage<BUserInfoVO> page(IPage page, @Param("queryDTO") BUserInfoQueryDTO queryDTO);


    List<String> selectImeiByUserId(@Param("id") Integer id);

    List<String> selectImsiByUserId(@Param("id") Integer id);

}
