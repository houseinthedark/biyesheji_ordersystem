package org.example.ordersystem.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireUser;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.UserAddress;
import org.example.ordersystem.mapper.UserAddressMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user/addresses")
@RequireUser
public class UserAddressController {

    @Autowired
    private UserAddressMapper userAddressMapper;

    @GetMapping
    public Result<List<UserAddress>> list(@RequestAttribute Long userId) {
        List<UserAddress> list = userAddressMapper.selectList(
                new LambdaQueryWrapper<UserAddress>().eq(UserAddress::getUserId, userId).orderByDesc(UserAddress::getIsDefault).orderByDesc(UserAddress::getId));
        return Result.success(list);
    }

    @PostMapping
    public Result<UserAddress> add(@RequestAttribute Long userId, @RequestBody Map<String, Object> body) {
        UserAddress addr = new UserAddress();
        applyBody(addr, body);
        addr.setUserId(userId);
        addr.setId(null);
        if (addr.getIsDefault() == null) addr.setIsDefault(0);
        if (addr.getIsDefault() != null && addr.getIsDefault() == 1) {
            userAddressMapper.update(null, new LambdaUpdateWrapper<UserAddress>().eq(UserAddress::getUserId, userId).set(UserAddress::getIsDefault, 0));
            addr.setIsDefault(1);
        }
        userAddressMapper.insert(addr);
        return Result.success(addr);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@RequestAttribute Long userId, @PathVariable Long id, @RequestBody Map<String, Object> body) {
        UserAddress addr = userAddressMapper.selectById(id);
        if (addr == null || !addr.getUserId().equals(userId)) return Result.error("地址不存在");
        applyBody(addr, body);
        addr.setId(id);
        addr.setUserId(userId);
        if (addr.getIsDefault() != null && addr.getIsDefault() == 1) {
            userAddressMapper.update(null, new LambdaUpdateWrapper<UserAddress>().eq(UserAddress::getUserId, userId).set(UserAddress::getIsDefault, 0));
        }
        userAddressMapper.updateById(addr);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestAttribute Long userId, @PathVariable Long id) {
        UserAddress addr = userAddressMapper.selectById(id);
        if (addr == null || !addr.getUserId().equals(userId)) return Result.error("地址不存在");
        userAddressMapper.deleteById(id);
        return Result.success();
    }

    private void applyBody(UserAddress addr, Map<String, Object> body) {
        if (body == null) return;
        if (body.containsKey("name")) addr.setName(RequestValueUtil.toStringValue(body.get("name")));
        if (body.containsKey("phone")) addr.setPhone(RequestValueUtil.toStringValue(body.get("phone")));
        if (body.containsKey("province")) addr.setProvince(RequestValueUtil.toStringValue(body.get("province")));
        if (body.containsKey("city")) addr.setCity(RequestValueUtil.toStringValue(body.get("city")));
        if (body.containsKey("district")) addr.setDistrict(RequestValueUtil.toStringValue(body.get("district")));
        if (body.containsKey("address")) addr.setAddress(RequestValueUtil.toStringValue(body.get("address")));
        if (body.containsKey("isDefault")) addr.setIsDefault(RequestValueUtil.toInteger(body.get("isDefault")));
    }
}
