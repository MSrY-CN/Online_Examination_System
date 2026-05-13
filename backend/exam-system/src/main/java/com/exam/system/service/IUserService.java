package com.exam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.common.common.PageResult;
import com.exam.common.common.PageRequest;
import com.exam.system.entity.SysUser;
import java.util.List;

public interface IUserService extends IService<SysUser> {
    SysUser login(String username, String password);
    void register(String username, String password, String realName, String email);
    SysUser getUserInfo(Long userId);
    PageResult<SysUser> listUsers(PageRequest pageRequest, String username, Integer status);
    void createUser(SysUser user, List<Long> roleIds);
    void updateUser(SysUser user, List<Long> roleIds);
    void deleteUser(Long id);
    void updateStatus(Long id, Integer status);
}