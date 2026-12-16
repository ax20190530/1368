package com.hssystem.service.bgan.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hssystem.dto.bgan.BUserInfoQueryDTO;
import com.hssystem.dto.bgan.BUserInfoSaveDTO;
import com.hssystem.model.bgan.BUserInfo;
import com.hssystem.mapper.bgan.BUserInfoMapper;
import com.hssystem.service.bgan.BDeviceInfoService;
import com.hssystem.service.bgan.BUserInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.service.bgan.SimCardInfoService;
import com.hssystem.service.bgan.StrictControlService;
import com.hssystem.utils.BeanUtils;
import com.hssystem.vo.bgan.BUserInfoVO;
import com.hssystem.vo.sysUser.UserVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-11-06
 */
@Service
public class BUserInfoServiceImpl extends ServiceImpl<BUserInfoMapper, BUserInfo> implements BUserInfoService {

    @Resource
    private BDeviceInfoService bDeviceInfoService;
    @Resource
    private SimCardInfoService simCardInfoService;
    @Resource
    private StrictControlService strictControlService;

    @Override
    public IPage<BUserInfoVO> page(BUserInfoQueryDTO queryDTO) {

        List<Integer> ids = new ArrayList<>();
        if (Objects.nonNull(queryDTO.getImeiList()) && queryDTO.getImeiList().size() > 0) {
            List<Integer> bUserId = bDeviceInfoService.bUserIdListByImeiList(queryDTO.getImeiList());
            if (bUserId.size() > 0) {
                ids.addAll(bUserId);
            }
        }

        if (Objects.nonNull(queryDTO.getImsiList()) && queryDTO.getImsiList().size() > 0) {
            List<Integer> bUserId = simCardInfoService.bUserIdListByImsiList(queryDTO.getImsiList());
            if (bUserId.size() > 0) {
                ids.addAll(bUserId);
            }
        }
        if (ids.size() > 0) {
            queryDTO.setBUserIdList(ids);
        }

        return baseMapper.page(new Page(queryDTO.getPageNum(), queryDTO.getPageSize()), queryDTO);
    }

    @Override
    public void edit(UserVO userVO, BUserInfoSaveDTO saveDTO) {

        BUserInfo bUserInfo = BeanUtils.copBean(saveDTO, BUserInfo.class);
        this.saveOrUpdate(bUserInfo);

        // 关联IMSI、设备号
        if (Objects.nonNull(saveDTO.getImeiList()) && saveDTO.getImeiList().size() > 0) {
            bDeviceInfoService.updateBUserId(bUserInfo.getId(), saveDTO.getImeiList());
            bDeviceInfoService.setRedis();
        }else bDeviceInfoService.removeBUserId(bUserInfo.getId());
        if (Objects.nonNull(saveDTO.getImsiList()) && saveDTO.getImsiList().size() > 0) {
            simCardInfoService.updateBUserId(bUserInfo.getId(), saveDTO.getImsiList());
            simCardInfoService.setRedis();
        }else simCardInfoService.removeBUserId(bUserInfo.getId());

        //同步严控用户
        strictControlService.batchControl(userVO,saveDTO);
    }

    /**
     * 查询设备IMEI集合
     *
     * @return
     */
    public List<String> selectDeviceGroupDevice() {
        return bDeviceInfoService.selectDeviceGroupDevice();
    }

    /**
     * 查询IMSI号集合
     *
     * @return
     */
    public List<String> selectImsiGroupImsi() {
        return simCardInfoService.selectImsiGroupImsi();
    }

    @Override
    public void removeBUserById(Long id) {
        bDeviceInfoService.removeBUserId(id);
        simCardInfoService.removeBUserId(id);
        baseMapper.deleteById(id);
        bDeviceInfoService.setRedis();
        simCardInfoService.setRedis();
    }
}
