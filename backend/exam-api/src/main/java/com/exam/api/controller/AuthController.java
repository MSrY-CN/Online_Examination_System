package com.exam.api.controller;

import com.exam.api.dto.LoginDTO;
import com.exam.api.dto.RegisterDTO;
import com.exam.api.vo.LoginVO;
import com.exam.api.vo.UserInfoVO;
import com.exam.common.common.Constants;
import com.exam.common.common.Result;
import com.exam.common.exception.BusinessException;
import com.exam.common.exception.ErrorCode;
import com.exam.common.security.SecurityUser;
import com.exam.common.utils.CookieUtils;
import com.exam.common.utils.JwtUtils;
import com.exam.system.entity.SysUser;
import com.exam.system.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证管理")
@RequiredArgsConstructor
public class AuthController {

    private final IUserService userService;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto.getUsername(), dto.getPassword(), dto.getRealName(), dto.getEmail());
        return Result.success("注册成功", null);
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto, HttpServletResponse response) {
        SysUser user = userService.login(dto.getUsername(), dto.getPassword());
        List<String> roles = user.getRoles();
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), roles);

        CookieUtils.setTokenCookie(response, token);
        response.setHeader(Constants.TOKEN_HEADER, Constants.TOKEN_PREFIX + token);

        UserInfoVO userInfo = new UserInfoVO();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setRealName(user.getRealName());
        userInfo.setAvatar(user.getAvatar());
        userInfo.setRoles(roles);

        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserInfo(userInfo);

        return Result.success("登录成功", loginVO);
    }

    @PostMapping("/logout")
    @Operation(summary = "退出登录")
    public Result<Void> logout(HttpServletResponse response) {
        CookieUtils.clearTokenCookie(response);
        return Result.success("退出成功", null);
    }

    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息")
    public Result<UserInfoVO> getUserInfo() {
        SecurityUser securityUser = (SecurityUser) org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        SysUser user = userService.getUserInfo(securityUser.getId());
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        UserInfoVO userInfo = new UserInfoVO();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setRealName(user.getRealName());
        userInfo.setAvatar(user.getAvatar());
        userInfo.setRoles(user.getRoles());

        return Result.success(userInfo);
    }
}