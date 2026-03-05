package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.Permission;
import org.example.ordersystem.mapper.PermissionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/system/permissions")
@RequireAdmin
public class PermissionController {

    @Autowired
    private PermissionMapper permissionMapper;

    @GetMapping
    public Result<List<Map<String, Object>>> getPermissions() {
        List<Permission> list = permissionMapper.selectList(
                new LambdaQueryWrapper<Permission>().orderByAsc(Permission::getSort).orderByAsc(Permission::getId));
        List<Map<String, Object>> out = new ArrayList<>();
        for (Permission p : list) {
            out.add(permissionToMap(p));
        }
        return Result.success(out);
    }

    @PostMapping
    public Result<Permission> createPermission(@RequestBody Map<String, Object> body) {
        Permission p = mapToPermission(body);
        permissionMapper.insert(p);
        return Result.success(p);
    }

    @PutMapping("/{id}")
    public Result<Void> updatePermission(@PathVariable String id, @RequestBody Map<String, Object> body) {
        Long pk = Long.parseLong(id);
        Permission p = permissionMapper.selectById(pk);
        if (p == null) return Result.error("权限不存在");
        if (body.get("name") != null) p.setName(RequestValueUtil.toStringValue(body.get("name")));
        if (body.get("code") != null) p.setCode(RequestValueUtil.toStringValue(body.get("code")));
        if (body.get("type") != null) p.setType(typeToInt(body.get("type")));
        if (body.containsKey("parentId")) {
            Object v = body.get("parentId");
            p.setParentId(v == null || "".equals(v) ? null : RequestValueUtil.toLong(v));
        }
        if (body.containsKey("path")) p.setPath(RequestValueUtil.toStringValue(body.get("path")));
        if (body.containsKey("icon")) p.setIcon(RequestValueUtil.toStringValue(body.get("icon")));
        if (body.get("sort") != null) p.setSort(RequestValueUtil.toInteger(body.get("sort")));
        permissionMapper.updateById(p);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deletePermission(@PathVariable String id) {
        Long pk = Long.parseLong(id);
        if (permissionMapper.selectById(pk) == null) return Result.error("权限不存在");
        permissionMapper.deleteById(pk);
        return Result.success();
    }

    private static int typeToInt(Object type) {
        if (type == null) return 1;
        if (type instanceof Number) return ((Number) type).intValue();
        if ("button".equalsIgnoreCase(type.toString())) return 2;
        return 1;
    }

    private static String intToType(int type) {
        return type == 2 ? "button" : "menu";
    }

    private static Map<String, Object> permissionToMap(Permission p) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", p.getId() != null ? String.valueOf(p.getId()) : null);
        map.put("name", p.getName());
        map.put("code", p.getCode());
        map.put("type", intToType(p.getType() != null ? p.getType() : 1));
        map.put("parentId", p.getParentId() != null ? String.valueOf(p.getParentId()) : null);
        map.put("path", p.getPath());
        map.put("icon", p.getIcon());
        map.put("sort", p.getSort() != null ? p.getSort() : 0);
        return map;
    }

    private static Permission mapToPermission(Map<String, Object> body) {
        Permission p = new Permission();
        p.setName(RequestValueUtil.toStringValue(body.get("name")));
        p.setCode(RequestValueUtil.toStringValue(body.get("code")));
        p.setType(typeToInt(body.get("type")));
        Object parentId = body.get("parentId");
        p.setParentId(parentId == null || "".equals(parentId) ? null : RequestValueUtil.toLong(parentId));
        p.setPath(RequestValueUtil.toStringValue(body.get("path")));
        p.setIcon(RequestValueUtil.toStringValue(body.get("icon")));
        p.setSort(body.get("sort") != null ? RequestValueUtil.toInteger(body.get("sort")) : 0);
        return p;
    }
}
