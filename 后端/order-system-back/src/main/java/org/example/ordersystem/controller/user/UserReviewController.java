package org.example.ordersystem.controller.user;

import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireUser;
import org.example.ordersystem.common.exception.BusinessException;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.Order;
import org.example.ordersystem.entity.Review;
import org.example.ordersystem.mapper.OrderMapper;
import org.example.ordersystem.mapper.ReviewMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Map;

@RestController
@RequestMapping("/api/user/orders")
@RequireUser
public class UserReviewController {

    @Autowired
    private ReviewMapper reviewMapper;
    @Autowired
    private OrderMapper orderMapper;

    @PostMapping("/{orderId}/review")
    public Result<Review> submitReview(@RequestAttribute Long userId, @PathVariable Long orderId, @RequestBody Map<String, Object> body) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) return Result.error("订单不存在");
        if (!"completed".equals(order.getStatus())) return Result.error("仅能对已完成订单评价");

        Integer rating = RequestValueUtil.toInteger(body.get("rating"));
        String content = RequestValueUtil.toStringValue(body.get("content"));
        String tags = RequestValueUtil.toJsonString(body.get("tags"));
        String images = RequestValueUtil.toJsonString(body.get("images"));

        // 一单仅一条评价：已存在则更新，避免唯一键异常直接透传到前端
        Review existing = reviewMapper.selectOne(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getOrderId, orderId)
                        .last("LIMIT 1"));
        if (existing != null) {
            if (!existing.getUserId().equals(userId)) {
                throw new BusinessException("该订单评价记录异常，请联系管理员");
            }
            existing.setRating(rating == null ? 5 : rating);
            existing.setContent(content);
            existing.setTags(tags);
            existing.setImages(images);
            reviewMapper.updateById(existing);
            return Result.success(existing);
        }

        Review r = new Review();
        r.setOrderId(orderId);
        r.setUserId(userId);
        r.setRating(rating == null ? 5 : rating);
        r.setContent(content);
        r.setTags(tags);
        r.setImages(images);
        r.setIsFeatured(0);
        reviewMapper.insert(r);
        return Result.success(r);
    }
}
