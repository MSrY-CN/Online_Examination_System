package com.exam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.system.entity.SysRole;
import com.exam.system.entity.SysUserRole;
import com.exam.system.mapper.RoleMapper;
import com.exam.system.mapper.UserRoleMapper;
import com.exam.system.service.IRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ServiceImpl<RoleMapper, SysRole> implements IRoleService {

    private final UserRoleMapper userRoleMapper;

    @Override
    public List<SysRole> listRoles() {
        return lambdaQuery().orderByAsc(SysRole::getId).list();
    }

    @Override
    public void createRole(SysRole role) {
        baseMapper.insert(role);
    }

    @Override
    public void updateRole(SysRole role) {
        baseMapper.updateById(role);
    }

    @Override
    public void deleteRole(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public List<String> getUserRoleKeys(Long userId) {
        List<SysUserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
        if (userRoles.isEmpty()) {
            return List.of();
        }
        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).toList();
        List<SysRole> roles = listByIds(roleIds);
        return roles.stream().map(SysRole::getRoleKey).toList();
    }
}