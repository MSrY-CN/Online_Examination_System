package com.exam.api.controller;

import com.exam.api.dto.RoleDTO;
import com.exam.api.vo.RoleVO;
import com.exam.common.annotation.RequireRole;
import com.exam.common.common.Result;
import com.exam.system.entity.SysRole;
import com.exam.system.service.IRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/role")
@Tag(name = "角色管理")
@RequiredArgsConstructor
public class RoleController {

    private final IRoleService roleService;

    @GetMapping("/list")
    @RequireRole("admin")
    @Operation(summary = "获取角色列表")
    public Result<List<RoleVO>> listRoles() {
        List<SysRole> roles = roleService.listRoles();
        List<RoleVO> voList = roles.stream().map(role -> {
            RoleVO vo = new RoleVO();
            vo.setId(role.getId());
            vo.setRoleName(role.getRoleName());
            vo.setRoleKey(role.getRoleKey());
            vo.setDescription(role.getDescription());
            vo.setStatus(role.getStatus());
            vo.setCreateTime(role.getCreateTime());
            return vo;
        }).toList();
        return Result.success(voList);
    }

    @PostMapping
    @RequireRole("admin")
    @Operation(summary = "新增角色")
    public Result<Void> createRole(@Valid @RequestBody RoleDTO dto) {
        SysRole role = new SysRole();
        role.setRoleName(dto.getRoleName());
        role.setRoleKey(dto.getRoleKey());
        role.setDescription(dto.getDescription());
        role.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        roleService.createRole(role);
        return Result.success();
    }

    @PutMapping("/{id}")
    @RequireRole("admin")
    @Operation(summary = "修改角色")
    public Result<Void> updateRole(@PathVariable Long id, @Valid @RequestBody RoleDTO dto) {
        SysRole role = new SysRole();
        role.setId(id);
        role.setRoleName(dto.getRoleName());
        role.setRoleKey(dto.getRoleKey());
        role.setDescription(dto.getDescription());
        role.setStatus(dto.getStatus());
        roleService.updateRole(role);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole("admin")
    @Operation(summary = "删除角色")
    public Result<Void> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success();
    }
}
