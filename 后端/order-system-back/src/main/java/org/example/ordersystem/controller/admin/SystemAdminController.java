package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ordersystem.common.PageQuery;
import org.example.ordersystem.common.PageResult;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.ImageDataUriResolver;
import org.example.ordersystem.common.util.ImageStorageService;
import org.example.ordersystem.common.util.MenuImagePathResolver;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.Admin;
import org.example.ordersystem.entity.Role;
import org.example.ordersystem.mapper.AdminMapper;
import org.example.ordersystem.mapper.RoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/system/admins")
@RequireAdmin
public class SystemAdminController {

    @Autowired
    private AdminMapper adminMapper;
    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private ImageDataUriResolver imageDataUriResolver;
    @Autowired
    private MenuImagePathResolver menuImagePathResolver;
    @Autowired
    private ImageStorageService imageStorageService;

    @GetMapping
    public Result<PageResult<Map<String, Object>>> getAdmins(PageQuery pageQuery,
                                                             @RequestParam(required = false) String keyword) {
        Page<Admin> page = new Page<>(pageQuery.getPage(), pageQuery.getPageSize());
        LambdaQueryWrapper<Admin> w = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            w.and(q -> q.like(Admin::getUsername, keyword).or().like(Admin::getNickname, keyword).or().like(Admin::getPhone, keyword));
        }
        w.orderByDesc(Admin::getCreatedAt);
        Page<Admin> result = adminMapper.selectPage(page, w);
        List<Map<String, Object>> list = new ArrayList<>();
        for (Admin a : result.getRecords()) {
            list.add(adminToMap(a));
        }
        PageResult<Map<String, Object>> pr = new PageResult<>(list, result.getTotal(), pageQuery.getPage(), pageQuery.getPageSize());
        return Result.success(pr);
    }

    @PostMapping
    public Result<Admin> createAdmin(@RequestBody Map<String, Object> body) {
        String username = RequestValueUtil.toStringValue(body.get("username"));
        String password = RequestValueUtil.toStringValue(body.get("password"));
        if (username == null || password == null) return Result.error("用户名和密码不能为空");
        if (adminMapper.selectOne(new LambdaQueryWrapper<Admin>().eq(Admin::getUsername, username)) != null) {
            return Result.error("用户名已存在");
        }
        Admin admin = new Admin();
        admin.setUsername(username);
        admin.setPassword(password);
        admin.setNickname(RequestValueUtil.toStringValue(body.get("nickname")));
        admin.setAvatar(imageStorageService.saveBase64ImageIfNeeded(
                RequestValueUtil.toStringValue(body.get("avatar")), "admin-avatar"));
        admin.setPhone(RequestValueUtil.toStringValue(body.get("phone")));
        admin.setRoleId(RequestValueUtil.toLong(body.get("roleId")));
        Integer isActive = RequestValueUtil.toInteger(body.get("isActive"));
        admin.setIsActive(isActive == null ? 1 : (isActive == 1 ? 1 : 0));
        adminMapper.insert(admin);
        return Result.success(admin);
    }

    @PutMapping("/{id}")
    public Result<Void> updateAdmin(@PathVariable String id, @RequestBody Map<String, Object> body) {
        Long pk = Long.parseLong(id);
        Admin admin = adminMapper.selectById(pk);
        if (admin == null) return Result.error("管理员不存在");
        if (body.containsKey("nickname")) admin.setNickname(RequestValueUtil.toStringValue(body.get("nickname")));
        if (body.containsKey("avatar")) {
            admin.setAvatar(imageStorageService.saveBase64ImageIfNeeded(
                    RequestValueUtil.toStringValue(body.get("avatar")), "admin-avatar"));
        }
        if (body.containsKey("phone")) admin.setPhone(RequestValueUtil.toStringValue(body.get("phone")));
        if (body.containsKey("roleId")) {
            admin.setRoleId(RequestValueUtil.toLong(body.get("roleId")));
        }
        if (body.containsKey("isActive")) {
            Integer isActive = RequestValueUtil.toInteger(body.get("isActive"));
            admin.setIsActive(isActive == null ? 1 : (isActive == 1 ? 1 : 0));
        }
        adminMapper.updateById(admin);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteAdmin(@PathVariable String id) {
        Long pk = Long.parseLong(id);
        if (adminMapper.selectById(pk) == null) return Result.error("管理员不存在");
        adminMapper.deleteById(pk);
        return Result.success();
    }

    @PutMapping("/{id}/password")
    public Result<Void> resetPassword(@PathVariable String id, @RequestBody Map<String, Object> body) {
        String password = RequestValueUtil.toStringValue(body != null ? body.get("password") : null);
        if (password == null || password.isEmpty()) return Result.error("密码不能为空");
        Long pk = Long.parseLong(id);
        Admin admin = adminMapper.selectById(pk);
        if (admin == null) return Result.error("管理员不存在");
        admin.setPassword(password);
        adminMapper.updateById(admin);
        return Result.success();
    }

    private Map<String, Object> adminToMap(Admin a) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", a.getId() != null ? String.valueOf(a.getId()) : null);
        map.put("username", a.getUsername());
        map.put("nickname", a.getNickname());
        map.put("avatar", imageDataUriResolver.normalize(
                menuImagePathResolver.resolveAdminAvatar(a.getAvatar()),
                menuImagePathResolver.defaultAdminAvatar()
        ));
        map.put("phone", a.getPhone());
        map.put("roleId", a.getRoleId() != null ? String.valueOf(a.getRoleId()) : null);
        map.put("roleName", roleName(a.getRoleId()));
        map.put("isActive", a.getIsActive() != null && a.getIsActive() == 1);
        map.put("lastLoginAt", a.getLastLoginAt());
        map.put("createdAt", a.getCreatedAt());
        return map;
    }

    private String roleName(Long roleId) {
        if (roleId == null) return "";
        Role r = roleMapper.selectById(roleId);
        return r != null ? r.getName() : "";
    }
}
