package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ordersystem.common.PageQuery;
import org.example.ordersystem.common.PageResult;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.Feedback;
import org.example.ordersystem.mapper.FeedbackMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/content/feedbacks")
@RequireAdmin
public class FeedbackController {

    @Autowired
    private FeedbackMapper feedbackMapper;

    @GetMapping
    public Result<PageResult<Feedback>> getFeedbacks(PageQuery pageQuery,
                                                      @RequestParam(required = false) Integer status,
                                                      @RequestParam(required = false) Integer type) {
        Page<Feedback> page = new Page<>(pageQuery.getPage(), pageQuery.getPageSize());
        LambdaQueryWrapper<Feedback> w = new LambdaQueryWrapper<>();
        if (status != null) w.eq(Feedback::getStatus, status);
        if (type != null) w.eq(Feedback::getType, type);
        w.orderByDesc(Feedback::getCreatedAt);
        Page<Feedback> result = feedbackMapper.selectPage(page, w);
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), pageQuery.getPage(), pageQuery.getPageSize()));
    }

    @PutMapping("/{id}/reply")
    public Result<Void> replyFeedback(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Feedback f = feedbackMapper.selectById(id);
        if (f == null) return Result.error("反馈不存在");
        f.setReply(RequestValueUtil.toStringValue(body != null ? body.get("reply") : null));
        feedbackMapper.updateById(f);
        return Result.success();
    }

    @PutMapping("/{id}/reward")
    public Result<Void> rewardFeedback(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Feedback f = feedbackMapper.selectById(id);
        if (f == null) return Result.error("反馈不存在");
        if (body != null && body.containsKey("points")) f.setRewardPoints(RequestValueUtil.toInteger(body.get("points")));
        feedbackMapper.updateById(f);
        return Result.success();
    }
}
