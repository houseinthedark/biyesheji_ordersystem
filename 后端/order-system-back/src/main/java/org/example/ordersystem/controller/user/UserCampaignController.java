package org.example.ordersystem.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.util.ImageDataUriResolver;
import org.example.ordersystem.entity.Campaign;
import org.example.ordersystem.mapper.CampaignMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/user/campaigns")
public class UserCampaignController {

    @Autowired
    private CampaignMapper campaignMapper;
    @Autowired
    private ImageDataUriResolver imageDataUriResolver;

    @GetMapping
    public Result<List<Campaign>> list() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Campaign> w = new LambdaQueryWrapper<>();
        w.eq(Campaign::getIsActive, 1);
        w.le(Campaign::getStartTime, now);
        w.ge(Campaign::getEndTime, now);
        w.orderByAsc(Campaign::getSort).orderByDesc(Campaign::getCreatedAt);
        List<Campaign> list = campaignMapper.selectList(w);
        for (Campaign c : list) {
            c.setCoverImage(imageDataUriResolver.normalize(c.getCoverImage()));
        }
        return Result.success(list);
    }
}
