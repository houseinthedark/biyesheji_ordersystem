package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.Agreement;
import org.example.ordersystem.mapper.AgreementMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/content/agreements")
@RequireAdmin
public class AgreementController {

    @Autowired
    private AgreementMapper agreementMapper;

    @GetMapping
    public Result<List<Agreement>> getAgreements() {
        List<Agreement> list = agreementMapper.selectList(null);
        return Result.success(list);
    }

    @PutMapping("/{id}")
    public Result<Void> updateAgreement(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Agreement a = agreementMapper.selectById(id);
        if (a == null) return Result.error("协议不存在");
        if (body != null) {
            if (body.containsKey("title")) a.setTitle(RequestValueUtil.toStringValue(body.get("title")));
            if (body.containsKey("content")) a.setContent(RequestValueUtil.toStringValue(body.get("content")));
        }
        agreementMapper.updateById(a);
        return Result.success();
    }
}
