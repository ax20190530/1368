package com.hssystem.service.sysUser;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.sysUser.HelpInfoDTO;
import com.hssystem.model.sysUser.HelpInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-08-07
 */
public interface HelpInfoService extends IService<HelpInfo> {
    /**
     * 获取帮助信息
     * @param id  帮助信息ID
     * @return
     */
    HelpInfo getHelpInfoById(Long id);

    /**
     * 删除帮助信息
     * @param id
     * @return
     */
    boolean deleteHelpInfoById(Long id);

    /**
     * 根据关键字查询帮助信息
     * @param helpInfoDTO
     * @return
     */
    IPage<HelpInfo> getHelpInfoListByKeyWord(HelpInfoDTO helpInfoDTO);

    /**
     * 获取帮助信息分页数据
     * @return
     */
    IPage<HelpInfo> getHelpInfoList(HelpInfoDTO helpInfoDTO);

    /**
     * 更新帮助信息
     */
    Long saveOrUpdateHelpInfo(HelpInfo helpInfo);

    /**
     * 上传设备图片
     * @param file
     * @param id
     * @return
     */
    String exportPictureHelpInfo(MultipartFile file, Integer id);
}
