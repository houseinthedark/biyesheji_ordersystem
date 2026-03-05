package org.example.ordersystem.controller.user;

import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireUser;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.Order;
import org.example.ordersystem.entity.Review;
import org.example.ordersystem.mapper.OrderMapper;
import org.example.ordersystem.mapper.ReviewMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
        Review r = new Review();
        r.setOrderId(orderId);
        r.setUserId(userId);
        Integer rating = RequestValueUtil.toInteger(body.get("rating"));
        r.setRating(rating == null ? 5 : rating);
        r.setContent(RequestValueUtil.toStringValue(body.get("content")));
        r.setImages(RequestValueUtil.toJsonString(body.get("images")));
        r.setIsFeatured(0);
        reviewMapper.insert(r);
        return Result.success(r);
    }
}
