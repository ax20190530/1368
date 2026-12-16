package com.hssystem.service.sysUser.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.mapper.sysUser.PermissionMapper;
import com.hssystem.model.sysUser.Permission;
import com.hssystem.service.sysUser.PermissionService;
import com.hssystem.vo.sysUser.PermissionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
@Service
@Slf4j
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {

    @Resource
    PermissionMapper mapper;

    private Map<Long, String> permissionMap = null;


    @Override
    public List<PermissionVO> getAllPermission() {
        List<PermissionVO> permissionVOList = new ArrayList<>();
        List<Permission> permissions = this.list();
        for (Permission permission : permissions) {
            if(permission.getParentId() == 0){
                PermissionVO permissionVO = new PermissionVO();
                permissionVO.setId(permission.getId());
                permissionVO.setName(permission.getName());
                permissionVO.setDetails(permission.getDetails());
                permissionVO.setSubPermissions(getPermissionVOList(permission.getId(), permissions));
                permissionVOList.add(permissionVO);
            }
        }
        return permissionVOList;
    }

    @Override
    public List<Permission> getAllPermissionUrl() {
        return mapper.selectList(null);
    }

    @Override
    public Long queryIdByUrl(String url){
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Permission::getUrl,url);
        Permission permission = mapper.selectOne(wrapper);
        if (permission == null)return null;
        return permission.getId();
    }

    /**
     * 循环获取权限子权限
     * @param permissionId 权限ID
     * @param permissions  权限集合
     * @return 返回权限树形结构
     */
    private List<PermissionVO> getPermissionVOList(Long permissionId, List<Permission> permissions) {
        List<PermissionVO> permissionVOList = new ArrayList<>();
        for (Permission permission : permissions) {
            if(permissionId == permission.getParentId().intValue()){
                PermissionVO permissionVO = new PermissionVO();
                permissionVO.setId(permission.getId());
                permissionVO.setName(permission.getName());
                permissionVO.setDetails(permission.getDetails());
                permissionVO.setSubPermissions(getPermissionVOList(permission.getId(), permissions));
                permissionVOList.add(permissionVO);
            }
        }
        return permissionVOList;
    }

    /**
     *
     * @param permissionId
     * @return
     */
    @Override
    public String GetMenuName(int permissionId) {
        if(permissionMap == null){
            permissionMap = new HashMap<>();
            List<PermissionVO> permissions = getAllPermission();
            for (PermissionVO permissionVO : permissions) {
                permissionMap.put(permissionVO.getId(), permissionVO.getName());
            }
        }
        return permissionMap.get(permissionId);
    }
}
