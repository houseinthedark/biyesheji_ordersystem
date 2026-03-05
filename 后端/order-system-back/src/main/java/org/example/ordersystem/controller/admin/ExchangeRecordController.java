package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ordersystem.common.PageQuery;
import org.example.ordersystem.common.PageResult;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.PointsExchangeRecord;
import org.example.ordersystem.mapper.PointsExchangeRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/marketing/exchange-records")
@RequireAdmin
public class ExchangeRecordController {

    @Autowired
    private PointsExchangeRecordMapper pointsExchangeRecordMapper;

    @GetMapping
    public Result<PageResult<PointsExchangeRecord>> getExchangeRecords(PageQuery pageQuery,
                                                                      @RequestParam(required = false) String status) {
        Page<PointsExchangeRecord> page = new Page<>(pageQuery.getPage(), pageQuery.getPageSize());
        LambdaQueryWrapper<PointsExchangeRecord> w = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) w.eq(PointsExchangeRecord::getStatus, status);
        w.orderByDesc(PointsExchangeRecord::getCreatedAt);
        Page<PointsExchangeRecord> result = pointsExchangeRecordMapper.selectPage(page, w);
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), pageQuery.getPage(), pageQuery.getPageSize()));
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
