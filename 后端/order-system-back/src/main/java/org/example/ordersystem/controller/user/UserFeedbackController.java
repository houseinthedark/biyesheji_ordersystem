package org.example.ordersystem.controller.user;

import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireUser;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.Feedback;
import org.example.ordersystem.mapper.FeedbackMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user/feedback")
@RequireUser
public class UserFeedbackController {

    @Autowired
    private FeedbackMapper feedbackMapper;

    @PostMapping
    public Result<Feedback> submit(@RequestAttribute Long userId, @RequestBody Map<String, Object> body) {
        Feedback f = new Feedback();
        f.setUserId(userId);
        Integer type = RequestValueUtil.toInteger(body.get("type"));
        f.setType(type == null ? 0 : type);
        f.setContent(RequestValueUtil.toStringValue(body.get("content")));
        f.setImages(RequestValueUtil.toJsonString(body.get("images")));
        f.setContact(RequestValueUtil.toStringValue(body.get("contact")));
        f.setStatus(1);
        feedbackMapper.insert(f);
        return Result.success(f);
    }
}
