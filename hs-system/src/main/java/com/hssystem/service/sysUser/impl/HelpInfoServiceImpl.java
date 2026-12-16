package com.hssystem.service.sysUser.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.minio.service.MinioService;
import com.hssystem.dto.sysUser.HelpInfoDTO;
import com.hssystem.mapper.sysUser.HelpInfoMapper;
import com.hssystem.model.sysUser.HelpInfo;
import com.hssystem.service.sysUser.HelpInfoService;
import com.mysql.cj.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

import javax.annotation.Resource;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-08-07
 */
@Slf4j
@Service
public class HelpInfoServiceImpl extends ServiceImpl<HelpInfoMapper, HelpInfo> implements HelpInfoService {

    @Resource
    HelpInfoMapper mapper;


    @Resource
    private MinioService minioService;
    @Value("${spring.minio.url}")
    private String minioUrl;

    @Override
    public HelpInfo getHelpInfoById(Long id) {
        if (id != null) {
            return mapper.selectById(id);
        }
        return null;
    }

    @Override
    public boolean deleteHelpInfoById(Long id) {
        if (id != null && id.intValue() > 0) {
            return mapper.deleteById(id) > 0;
        }
        return false;
    }

    @Override
    public IPage<HelpInfo> getHelpInfoListByKeyWord(HelpInfoDTO helpInfoDTO) {
        if (helpInfoDTO != null && helpInfoDTO.getInfoType() != null) {
            Page<HelpInfo> page = new Page<>(helpInfoDTO.getPageNum(), helpInfoDTO.getPageSize());
            LambdaQueryWrapper<HelpInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(HelpInfo::getInfoType, helpInfoDTO.getInfoType());
            if(!StringUtils.isNullOrEmpty(helpInfoDTO.getKeyWord())) {
                wrapper.and(w->w.like(HelpInfo::getDetails, helpInfoDTO.getKeyWord()).or()
                        .like(HelpInfo::getContent, helpInfoDTO.getKeyWord()));
            }
            return mapper.selectPage(page, wrapper);
        }
        return null;
    }

    @Override
    public IPage<HelpInfo> getHelpInfoList(HelpInfoDTO helpInfoDTO) {
        if (helpInfoDTO != null && helpInfoDTO.getInfoType() != null) {
            Page<HelpInfo> page = new Page<>(helpInfoDTO.getPageNum(), helpInfoDTO.getPageSize());
            LambdaQueryWrapper<HelpInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(HelpInfo::getInfoType, helpInfoDTO.getInfoType());
            return mapper.selectPage(page, wrapper);
        }
        return null;
    }

    @Override
    public Long saveOrUpdateHelpInfo(HelpInfo helpInfo) {
        saveOrUpdate(helpInfo);
        return helpInfo.getId();
    }

    public String exportPictureHelpInfo(MultipartFile file,Integer id){
        String path = null;
        try {
            path = minioService.upload(file, "helpInfoPicture");
        }catch (Exception e){
            log.error("上传设备图片至Minio失败！");
            e.printStackTrace();
        }

        String url = minioUrl.substring(0,minioUrl.length()-1) + path;
        try {
            LambdaUpdateWrapper<HelpInfo> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(HelpInfo::getId,id).set(HelpInfo::getRes1,url);
            this.update(wrapper);
        }catch (Exception e){
            log.error("保存设备图片路径失败！");
            e.printStackTrace();
        }
        return url;
    }
}
