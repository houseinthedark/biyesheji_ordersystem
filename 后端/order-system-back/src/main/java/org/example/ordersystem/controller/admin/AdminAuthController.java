package org.example.ordersystem.controller.admin;

import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.constant.RoleConstant;
import org.example.ordersystem.common.util.JwtUtil;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.Admin;
import org.example.ordersystem.mapper.AdminMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 管理端认证Controller
 */
@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, Object> params) {
        String username = RequestValueUtil.toStringValue(params.get("username"));
        String password = RequestValueUtil.toStringValue(params.get("password"));

        if (username == null || password == null) {
            return Result.error("用户名和密码不能为空");
        }

        // 查询管理员
        Admin admin = adminMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Admin>()
                        .eq(Admin::getUsername, username)
        );

        if (admin == null) {
            return Result.error("用户名或密码错误");
        }

        if (admin.getIsActive() == 0) {
            return Result.error("账号已被禁用");
        }

        // 验证密码（这里简化处理，实际应该使用BCrypt加密）
        // TODO: 实际应该使用BCrypt.checkpw(password, admin.getPassword())
        if (!password.equals(admin.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        // 更新最后登录时间
        admin.setLastLoginAt(LocalDateTime.now());
        adminMapper.updateById(admin);

        // 生成Token
        String token = jwtUtil.generateToken(admin.getId(), RoleConstant.ROLE_ADMIN);

        // 返回结果（与前端 LoginResult 结构一致：id/username/nickname/avatar/roles/permissions）
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", String.valueOf(admin.getId()));
        userInfo.put("username", admin.getUsername());
        userInfo.put("nickname", admin.getNickname());
        userInfo.put("avatar", admin.getAvatar() != null ? admin.getAvatar() : "");
        userInfo.put("roleId", admin.getRoleId());
        userInfo.put("roles", java.util.Collections.singletonList("admin"));
        userInfo.put("permissions", java.util.Collections.emptyList());
        result.put("userInfo", userInfo);

        return Result.success(result);
    }

    /**
     * 获取管理员信息
     */
    @GetMapping("/profile")
    @RequireAdmin
    public Result<Map<String, Object>> getProfile(@RequestAttribute Long userId) {
        Admin admin = adminMapper.selectById(userId);
        if (admin == null) {
            return Result.error("管理员不存在");
        }

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", String.valueOf(admin.getId()));
        userInfo.put("username", admin.getUsername());
        userInfo.put("nickname", admin.getNickname());
        userInfo.put("avatar", admin.getAvatar() != null ? admin.getAvatar() : "");
        userInfo.put("phone", admin.getPhone());
        userInfo.put("roleId", admin.getRoleId());
        userInfo.put("roles", java.util.Collections.singletonList("admin"));
        userInfo.put("permissions", java.util.Collections.emptyList());

        return Result.success(userInfo);
    }

    /**
     * 登出（前端清除 token 即可，此处仅返回成功）
     */
    @PostMapping("/logout")
    @RequireAdmin
    public Result<Void> logout() {
        return Result.success();
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    @RequireAdmin
    public Result<Void> updatePassword(@RequestAttribute Long userId,
                                       @RequestBody Map<String, Object> params) {
        String oldPassword = RequestValueUtil.toStringValue(params.get("oldPassword"));
        String newPassword = RequestValueUtil.toStringValue(params.get("newPassword"));
        if (oldPassword == null || newPassword == null || newPassword.length() < 6) {
            return Result.error("原密码不能为空，新密码至少6位");
        }

        Admin admin = adminMapper.selectById(userId);
        if (admin == null) {
            return Result.error("管理员不存在");
        }
        if (!oldPassword.equals(admin.getPassword())) {
            return Result.error("原密码错误");
        }
        admin.setPassword(newPassword);
        adminMapper.updateById(admin);
        return Result.success();
    }
}
