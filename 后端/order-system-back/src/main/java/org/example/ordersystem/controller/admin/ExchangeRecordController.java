package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ordersystem.common.PageQuery;
import org.example.ordersystem.common.PageResult;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.PointsExchangeRecord;
import org.example.ordersystem.entity.PointsProduct;
import org.example.ordersystem.entity.User;
import org.example.ordersystem.mapper.PointsExchangeRecordMapper;
import org.example.ordersystem.mapper.PointsProductMapper;
import org.example.ordersystem.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin/marketing/exchange-records")
@RequireAdmin
public class ExchangeRecordController {

    @Autowired
    private PointsExchangeRecordMapper pointsExchangeRecordMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PointsProductMapper pointsProductMapper;

    @GetMapping
    public Result<PageResult<Map<String, Object>>> getExchangeRecords(PageQuery pageQuery,
                                                                      @RequestParam(required = false) String status) {
        Page<PointsExchangeRecord> page = new Page<>(pageQuery.getPage(), pageQuery.getPageSize());
        LambdaQueryWrapper<PointsExchangeRecord> w = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) w.eq(PointsExchangeRecord::getStatus, status);
        w.orderByDesc(PointsExchangeRecord::getCreatedAt);
        Page<PointsExchangeRecord> result = pointsExchangeRecordMapper.selectPage(page, w);

        List<Map<String, Object>> enrichedList = new ArrayList<>();
        for (PointsExchangeRecord r : result.getRecords()) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", r.getId());
            m.put("userId", r.getUserId());
            m.put("productId", r.getProductId());
            m.put("productNameSnapshot", r.getProductNameSnapshot());
            m.put("pointsPrice", r.getPointsPrice());
            m.put("cashPrice", r.getCashPrice());
            m.put("status", r.getStatus());
            m.put("trackingNo", r.getTrackingNo());
            m.put("createdAt", r.getCreatedAt());
            m.put("updatedAt", r.getUpdatedAt());

            User user = userMapper.selectById(r.getUserId());
            if (user != null) {
                m.put("userName", user.getNickname() != null ? user.getNickname() : "用户" + user.getId());
                m.put("userPhone", user.getPhone());
            } else {
                m.put("userName", "");
                m.put("userPhone", "");
            }

            PointsProduct p = pointsProductMapper.selectById(r.getProductId());
            m.put("productName", r.getProductNameSnapshot());
            m.put("productType", p != null ? p.getType() : "");

            enrichedList.add(m);
        }

        return Result.success(new PageResult<>(enrichedList, result.getTotal(), pageQuery.getPage(), pageQuery.getPageSize()));
    }

    @PutMapping("/{id}/ship")
    public Result<Void> ship(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        PointsExchangeRecord r = pointsExchangeRecordMapper.selectById(id);
        if (r == null) return Result.error("兑换记录不存在");
        if (body != null && body.containsKey("trackingNo")) r.setTrackingNo(RequestValueUtil.toStringValue(body.get("trackingNo")));
        r.setStatus("shipped");
        pointsExchangeRecordMapper.updateById(r);
        return Result.success();
    }
}
