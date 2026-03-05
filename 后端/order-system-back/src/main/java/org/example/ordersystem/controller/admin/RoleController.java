package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.Permission;
import org.example.ordersystem.entity.Role;
import org.example.ordersystem.entity.RolePermission;
import org.example.ordersystem.mapper.PermissionMapper;
import org.example.ordersystem.mapper.RoleMapper;
import org.example.ordersystem.mapper.RolePermissionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/system/roles")
@RequireAdmin
public class RoleController {

    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private RolePermissionMapper rolePermissionMapper;
    @Autowired
    private PermissionMapper permissionMapper;

    @GetMapping
    public Result<List<Map<String, Object>>> getRoles() {
        List<Role> roles = roleMapper.selectList(new LambdaQueryWrapper<Role>().orderByAsc(Role::getId));
        List<Map<String, Object>> list = new ArrayList<>();
        for (Role r : roles) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId() != null ? String.valueOf(r.getId()) : null);
            map.put("name", r.getName());
            map.put("code", r.getCode());
            map.put("description", r.getDescription());
            map.put("createdAt", r.getCreatedAt());
            map.put("permissions", roleMapper.selectPermissionCodesByRoleId(r.getId()));
            list.add(map);
        }
        return Result.success(list);
    }

    @PostMapping
    public Result<Role> createRole(@RequestBody Map<String, Object> body) {
        Role role = new Role();
        role.setName(RequestValueUtil.toStringValue(body.get("name")));
        role.setCode(RequestValueUtil.toStringValue(body.get("code")));
        role.setDescription(RequestValueUtil.toStringValue(body.get("description")));
        roleMapper.insert(role);
        saveRolePermissions(role.getId(), toStringList(body.get("permissions")));
        return Result.success(role);
    }

    @PutMapping("/{id}")
    public Result<Void> updateRole(@PathVariable String id, @RequestBody Map<String, Object> body) {
        Long pk = Long.parseLong(id);
        Role role = roleMapper.selectById(pk);
        if (role == null) return Result.error("角色不存在");
        if (body.get("name") != null) role.setName(RequestValueUtil.toStringValue(body.get("name")));
        if (body.get("code") != null) role.setCode(RequestValueUtil.toStringValue(body.get("code")));
        if (body.get("description") != null) role.setDescription(RequestValueUtil.toStringValue(body.get("description")));
        roleMapper.updateById(role);
        rolePermissionMapper.deleteByRoleId(pk);
        saveRolePermissions(pk, toStringList(body.get("permissions")));
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteRole(@PathVariable String id) {
        Long pk = Long.parseLong(id);
        if (roleMapper.selectById(pk) == null) return Result.error("角色不存在");
        rolePermissionMapper.deleteByRoleId(pk);
        roleMapper.deleteById(pk);
        return Result.success();
    }

    private void saveRolePermissions(Long roleId, List<String> codes) {
        if (codes == null || codes.isEmpty()) return;
        for (String code : codes) {
            List<Permission> ps = permissionMapper.selectList(
                    new LambdaQueryWrapper<Permission>().eq(Permission::getCode, code).last("LIMIT 1"));
            if (!ps.isEmpty()) {
                RolePermission rp = new RolePermission();
                rp.setRoleId(roleId);
                rp.setPermissionId(ps.get(0).getId());
                rolePermissionMapper.insert(rp);
            }
        }
    }

    private List<String> toStringList(Object value) {
        if (!(value instanceof List)) return null;
        List<?> raw = (List<?>) value;
        List<String> out = new ArrayList<>();
        for (Object item : raw) {
            String s = RequestValueUtil.toStringValue(item);
            if (s != null && !s.isEmpty()) out.add(s);
        }
        return out;
    }
}
