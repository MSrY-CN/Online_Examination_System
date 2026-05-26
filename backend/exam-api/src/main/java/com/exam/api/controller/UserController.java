package com.exam.api.controller;

import com.exam.api.dto.UserDTO;
import com.exam.api.vo.UserVO;
import com.exam.common.annotation.RequireRole;
import com.exam.common.common.PageResult;
import com.exam.common.common.PageRequest;
import com.exam.common.common.Result;
import com.exam.system.entity.SysUser;
import com.exam.system.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@Tag(name = "用户管理")
@RequiredArgsConstructor
public class UserController {

    private final IUserService userService;

    @GetMapping("/list")
    @RequireRole("admin")
    @Operation(summary = "获取用户列表")
    public Result<PageResult<UserVO>> listUsers(PageRequest pageRequest,
                                                  @RequestParam(required = false) String username,
                                                  @RequestParam(required = false) Integer status) {
        PageResult<SysUser> pageResult = userService.listUsers(pageRequest, username, status);
        List<UserVO> voList = pageResult.getList().stream().map(user -> {
            UserVO vo = new UserVO();
            vo.setId(user.getId());
            vo.setUsername(user.getUsername());
            vo.setRealName(user.getRealName());
            vo.setEmail(user.getEmail());
            vo.setPhone(user.getPhone());
            vo.setGender(user.getGender());
            vo.setStatus(user.getStatus());
            vo.setCreateTime(user.getCreateTime());
            return vo;
        }).toList();
        PageResult<UserVO> result = new PageResult<>(voList, pageResult.getTotal(),
                pageResult.getPageNum(), pageResult.getPageSize());
        return Result.success(result);
    }

    @PostMapping
    @RequireRole("admin")
    @Operation(summary = "新增用户")
    public Result<Void> createUser(@Valid @RequestBody UserDTO dto) {
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setGender(dto.getGender());
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        userService.createUser(user, dto.getRoleIds());
        return Result.success();
    }

    @PutMapping("/{id}")
    @RequireRole("admin")
    @Operation(summary = "修改用户")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody UserDTO dto) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setGender(dto.getGender());
        user.setStatus(dto.getStatus());
        if (dto.getPassword() != null) {
            user.setPassword(dto.getPassword());
        }
        userService.updateUser(user, dto.getRoleIds());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole("admin")
    @Operation(summary = "删除用户")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    @RequireRole("admin")
    @Operation(summary = "修改用户状态")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody java.util.Map<String, Integer> body) {
        userService.updateStatus(id, body.get("status"));
        return Result.success();
    }
}
