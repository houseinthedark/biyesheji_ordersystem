package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ordersystem.common.PageQuery;
import org.example.ordersystem.common.PageResult;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.ImageDataUriResolver;
import org.example.ordersystem.common.util.MenuImagePathResolver;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.Order;
import org.example.ordersystem.entity.Review;
import org.example.ordersystem.entity.User;
import org.example.ordersystem.mapper.OrderMapper;
import org.example.ordersystem.mapper.ReviewMapper;
import org.example.ordersystem.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/reviews")
@RequireAdmin
public class ReviewController {

    @Autowired
    private ReviewMapper reviewMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private ImageDataUriResolver imageDataUriResolver;
    @Autowired
    private MenuImagePathResolver menuImagePathResolver;

    @GetMapping
    public Result<PageResult<Map<String, Object>>> getReviews(PageQuery pageQuery,
                                                              @RequestParam(required = false) Integer rating,
                                                              @RequestParam(required = false) Boolean isFeatured) {
        Page<Review> page = new Page<>(pageQuery.getPage(), pageQuery.getPageSize());
        LambdaQueryWrapper<Review> w = new LambdaQueryWrapper<>();
        if (rating != null) w.eq(Review::getRating, rating);
        if (isFeatured != null) w.eq(Review::getIsFeatured, isFeatured ? 1 : 0);
        w.orderByDesc(Review::getCreatedAt);
        Page<Review> result = reviewMapper.selectPage(page, w);

        ArrayList<Map<String, Object>> records = new ArrayList<>();
        for (Review review : result.getRecords()) {
            User user = review.getUserId() == null ? null : userMapper.selectById(review.getUserId());
            Order order = review.getOrderId() == null ? null : orderMapper.selectById(review.getOrderId());
            records.add(buildReviewVO(review, user, order));
        }

        PageResult<Map<String, Object>> pr = new PageResult<>(records, result.getTotal(), pageQuery.getPage(), pageQuery.getPageSize());
        return Result.success(pr);
    }

    @PutMapping("/{id}/reply")
    public Result<Void> replyReview(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Review r = reviewMapper.selectById(id);
        if (r == null) return Result.error("评价不存在");
        r.setReply(RequestValueUtil.toStringValue(body != null ? body.get("reply") : null));
        reviewMapper.updateById(r);
        return Result.success();
    }

    @PutMapping("/{id}/featured")
    public Result<Void> setFeatured(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Review r = reviewMapper.selectById(id);
        if (r == null) return Result.error("评价不存在");
        Integer featured = RequestValueUtil.toInteger(body != null ? body.get("isFeatured") : null);
        r.setIsFeatured(featured != null && featured == 1 ? 1 : 0);
        reviewMapper.updateById(r);
        return Result.success();
    }

    private Map<String, Object> buildReviewVO(Review review, User user, Order order) {
        java.util.HashMap<String, Object> vo = new java.util.HashMap<>();
        vo.put("id", review.getId());
        vo.put("orderId", review.getOrderId());
        vo.put("orderNo", order == null ? null : order.getOrderNo());
        vo.put("userId", review.getUserId());
        vo.put("userName", user == null ? ("用户#" + review.getUserId()) : (user.getNickname() == null || user.getNickname().isEmpty() ? user.getPhone() : user.getNickname()));
        vo.put("userAvatar", user == null ? null : imageDataUriResolver.normalize(
                menuImagePathResolver.resolveUserAvatar(user.getAvatar()),
                menuImagePathResolver.defaultUserAvatar()
        ));
        vo.put("rating", review.getRating());
        vo.put("tags", parseStringArray(review.getTags()));
        vo.put("content", review.getContent());
        vo.put("images", parseStringArray(review.getImages()).stream().map(imageDataUriResolver::normalize).collect(Collectors.toList()));
        vo.put("reply", review.getReply());
        vo.put("isFeatured", review.getIsFeatured());
        vo.put("createdAt", review.getCreatedAt());
        return vo;
    }

    private java.util.List<String> parseStringArray(String raw) {
        if (raw == null || raw.trim().isEmpty()) return Collections.emptyList();
        String s = raw.trim();
        if (s.startsWith("[") && s.endsWith("]")) {
            String body = s.substring(1, s.length() - 1).trim();
            if (body.isEmpty()) return Collections.emptyList();
            return Arrays.stream(body.split(","))
                    .map(this::trimQuotes)
                    .filter(v -> !v.isEmpty())
                    .collect(Collectors.toList());
        }
        if (s.contains(",")) {
            return Arrays.stream(s.split(","))
                    .map(String::trim)
                    .filter(v -> !v.isEmpty())
                    .collect(Collectors.toList());
        }
        return Collections.singletonList(trimQuotes(s));
    }

    private String trimQuotes(String s) {
        String x = s == null ? "" : s.trim();
        if ((x.startsWith("\"") && x.endsWith("\"")) || (x.startsWith("'") && x.endsWith("'"))) {
            return x.substring(1, x.length() - 1).trim();
        }
        return x;
    }
}
