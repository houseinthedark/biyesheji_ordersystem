package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ordersystem.common.PageQuery;
import org.example.ordersystem.common.PageResult;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.Feedback;
import org.example.ordersystem.entity.User;
import org.example.ordersystem.mapper.FeedbackMapper;
import org.example.ordersystem.mapper.UserMapper;
import org.example.ordersystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/content/feedbacks")
@RequireAdmin
public class FeedbackController {

    @Autowired
    private FeedbackMapper feedbackMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private UserService userService;

    @GetMapping
    public Result<PageResult<Map<String, Object>>> getFeedbacks(PageQuery pageQuery,
                                                                 @RequestParam(required = false) String status,
                                                                 @RequestParam(required = false) String type) {
        Page<Feedback> page = new Page<>(pageQuery.getPage(), pageQuery.getPageSize());
        LambdaQueryWrapper<Feedback> w = new LambdaQueryWrapper<>();
        Integer parsedStatus = parseStatus(status);
        Integer parsedType = parseType(type);
        if (parsedStatus != null) w.eq(Feedback::getStatus, parsedStatus);
        if (parsedType != null) w.eq(Feedback::getType, parsedType);
        w.orderByDesc(Feedback::getCreatedAt);
        Page<Feedback> result = feedbackMapper.selectPage(page, w);

        ArrayList<Map<String, Object>> list = new ArrayList<>();
        for (Feedback f : result.getRecords()) {
            User u = f.getUserId() == null ? null : userMapper.selectById(f.getUserId());
            HashMap<String, Object> vo = new HashMap<>();
            vo.put("id", f.getId());
            vo.put("userId", f.getUserId());
            vo.put("userName", u == null ? ("用户#" + f.getUserId()) : (u.getNickname() == null || u.getNickname().isEmpty() ? u.getPhone() : u.getNickname()));
            vo.put("userPhone", u == null ? "" : u.getPhone());
            vo.put("type", mapTypeToString(f.getType()));
            vo.put("content", f.getContent());
            vo.put("images", parseStringArray(f.getImages()));
            vo.put("contact", f.getContact());
            vo.put("reply", f.getReply());
            vo.put("rewardPoints", f.getRewardPoints());
            vo.put("status", mapStatusToString(f.getStatus()));
            vo.put("createdAt", f.getCreatedAt());
            list.add(vo);
        }
        return Result.success(new PageResult<>(list, result.getTotal(), pageQuery.getPage(), pageQuery.getPageSize()));
    }

    @PutMapping("/{id}/reply")
    public Result<Void> replyFeedback(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Feedback f = feedbackMapper.selectById(id);
        if (f == null) return Result.error("反馈不存在");
        f.setReply(RequestValueUtil.toStringValue(body != null ? body.get("reply") : null));
        f.setStatus(2);
        feedbackMapper.updateById(f);
        return Result.success();
    }

    @PutMapping("/{id}/reward")
    public Result<Void> rewardFeedback(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Feedback f = feedbackMapper.selectById(id);
        if (f == null) return Result.error("反馈不存在");
        int points = (body != null && body.containsKey("points")) ? RequestValueUtil.toInteger(body.get("points")) : 0;
        if (points <= 0) points = 100;
        if (f.getUserId() == null) return Result.error("反馈无对应用户，无法发放积分");
        // 仅当尚未采纳时给用户增加积分，避免重复发放
        if (f.getStatus() == null || f.getStatus() != 3) {
            userService.addPoints(f.getUserId(), points, "反馈采纳奖励", 2, null, "feedback", f.getId());
        }
        f.setRewardPoints(points);
        f.setStatus(3);
        feedbackMapper.updateById(f);
        return Result.success();
    }

    private Integer parseStatus(String status) {
        if (status == null || status.trim().isEmpty()) return null;
        String s = status.trim().toLowerCase();
        if ("pending".equals(s)) return 1;
        if ("replied".equals(s)) return 2;
        if ("resolved".equals(s)) return 3;
        return RequestValueUtil.toInteger(status);
    }

    private Integer parseType(String type) {
        if (type == null || type.trim().isEmpty()) return null;
        String s = type.trim().toLowerCase();
        if ("food".equals(s)) return 1;
        if ("delivery".equals(s)) return 2;
        if ("bug".equals(s)) return 3;
        if ("feature".equals(s)) return 4;
        if ("other".equals(s)) return 5;
        return RequestValueUtil.toInteger(type);
    }

    private String mapStatusToString(Integer status) {
        if (status == null) return "pending";
        switch (status) {
            case 1: return "pending";
            case 2: return "replied";
            case 3: return "resolved";
            default: return "pending";
        }
    }

    private String mapTypeToString(Integer type) {
        if (type == null) return "other";
        switch (type) {
            case 1: return "food";
            case 2: return "delivery";
            case 3: return "bug";
            case 4: return "feature";
            case 5: return "other";
            default: return "other";
        }
    }

    private java.util.List<String> parseStringArray(String raw) {
        if (raw == null || raw.trim().isEmpty()) return java.util.Collections.emptyList();
        String s = raw.trim();
        if (s.startsWith("[") && s.endsWith("]")) {
            String body = s.substring(1, s.length() - 1).trim();
            if (body.isEmpty()) return java.util.Collections.emptyList();
            java.util.ArrayList<String> out = new java.util.ArrayList<>();
            for (String token : body.split(",")) {
                String v = token.trim();
                if ((v.startsWith("\"") && v.endsWith("\"")) || (v.startsWith("'") && v.endsWith("'"))) {
                    v = v.substring(1, v.length() - 1).trim();
                }
                if (!v.isEmpty()) out.add(v);
            }
            return out;
        }
        if (s.contains(",")) {
            java.util.ArrayList<String> out = new java.util.ArrayList<>();
            for (String token : s.split(",")) {
                String v = token.trim();
                if (!v.isEmpty()) out.add(v);
            }
            return out;
        }
        return java.util.Collections.singletonList(s);
    }
}
