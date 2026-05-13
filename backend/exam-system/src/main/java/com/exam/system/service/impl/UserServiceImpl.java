package com.exam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.common.common.PageResult;
import com.exam.common.common.PageRequest;
import com.exam.common.exception.BusinessException;
import com.exam.common.exception.ErrorCode;
import com.exam.system.entity.SysUser;
import com.exam.system.entity.SysUserRole;
import com.exam.system.entity.SysRole;
import com.exam.system.mapper.UserMapper;
import com.exam.system.mapper.RoleMapper;
import com.exam.system.mapper.UserRoleMapper;
import com.exam.system.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, SysUser> implements IUserService {

    private final PasswordEncoder passwordEncoder;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;

    @Override
    public SysUser login(String username, String password) {
        SysUser user = lambdaQuery().eq(SysUser::getUsername, username).one();
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }
        if (user.getStatus() == 0) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }
        user.setRoles(getUserRoleKeys(user.getId()));
        return user;
    }

    @Override
    @Transactional
    public void register(String username, String password, String realName, String email) {
        if (lambdaQuery().eq(SysUser::getUsername, username).exists()) {
            throw new BusinessException(ErrorCode.USER_EXISTS);
        }
        if (email != null && lambdaQuery().eq(SysUser::getEmail, email).exists()) {
            throw new BusinessException(ErrorCode.EMAIL_EXISTS);
        }

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRealName(realName);
        user.setEmail(email);
        user.setStatus(1);
        baseMapper.insert(user);

        SysRole studentRole = roleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleKey, "student"));
        if (studentRole != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(studentRole.getId());
            userRoleMapper.insert(userRole);
        }
    }

    @Override
    public SysUser getUserInfo(Long userId) {
        SysUser user = baseMapper.selectById(userId);
        if (user != null) {
            user.setRoles(getUserRoleKeys(userId));
        }
        return user;
    }

    @Override
    public PageResult<SysUser> listUsers(PageRequest pageRequest, String username, Integer status) {
        Page<SysUser> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(username != null, SysUser::getUsername, username);
        wrapper.eq(status != null, SysUser::getStatus, status);
        wrapper.orderByDesc(SysUser::getCreateTime);
        page = baseMapper.selectPage(page, wrapper);

        page.getRecords().forEach(u -> {
            u.setPassword(null);
            u.setRoles(getUserRoleKeys(u.getId()));
        });
        return new PageResult<>(page.getRecords(), page.getTotal(), pageRequest.getPageNum(), pageRequest.getPageSize());
    }

    @Override
    @Transactional
    public void createUser(SysUser user, List<Long> roleIds) {
        if (lambdaQuery().eq(SysUser::getUsername, user.getUsername()).exists()) {
            throw new BusinessException(ErrorCode.USER_EXISTS);
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        baseMapper.insert(user);
        saveUserRoles(user.getId(), roleIds);
    }

    @Override
    @Transactional
    public void updateUser(SysUser user, List<Long> roleIds) {
        if (user.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(null);
        }
        baseMapper.updateById(user);
        if (roleIds != null) {
            userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, user.getId()));
            saveUserRoles(user.getId(), roleIds);
        }
    }

    @Override
    public void deleteUser(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(status);
        baseMapper.updateById(user);
    }

    private void saveUserRoles(Long userId, List<Long> roleIds) {
        if (roleIds != null) {
            for (Long roleId : roleIds) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            }
        }
    }

    private List<String> getUserRoleKeys(Long userId) {
        List<SysUserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
        if (userRoles.isEmpty()) {
            return List.of();
        }
        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).toList();
        List<SysRole> roles = roleMapper.selectBatchIds(roleIds);
        return roles.stream().map(SysRole::getRoleKey).toList();
    }
}