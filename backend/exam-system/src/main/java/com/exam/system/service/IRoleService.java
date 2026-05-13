package com.exam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.system.entity.SysRole;
import java.util.List;

public interface IRoleService extends IService<SysRole> {
    List<SysRole> listRoles();
    void createRole(SysRole role);
    void updateRole(SysRole role);
    void deleteRole(Long id);
    List<String> getUserRoleKeys(Long userId);
}