package org.example.ordersystem.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireUser;
import org.example.ordersystem.common.util.ImageDataUriResolver;
import org.example.ordersystem.common.util.MenuImagePathResolver;
import org.example.ordersystem.entity.Campaign;
import org.example.ordersystem.mapper.CampaignMapper;
import org.example.ordersystem.service.CampaignService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user/campaigns")
@RequireUser
public class UserCampaignController {

    @Autowired
    private CampaignMapper campaignMapper;
    @Autowired
    private ImageDataUriResolver imageDataUriResolver;
    @Autowired
    private MenuImagePathResolver menuImagePathResolver;
    @Autowired
    private CampaignService campaignService;

    @GetMapping
    public Result<List<Map<String, Object>>> list(@RequestAttribute(required = false) Long userId) {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Campaign> w = new LambdaQueryWrapper<>();
        w.eq(Campaign::getIsActive, 1);
        w.le(Campaign::getStartTime, now);
        w.ge(Campaign::getEndTime, now);
        w.orderByAsc(Campaign::getSort).orderByDesc(Campaign::getCreatedAt);
        List<Campaign> list = campaignMapper.selectList(w);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Campaign c : list) {
            c.setCoverImage(imageDataUriResolver.normalize(
                    menuImagePathResolver.resolveCampaignCover(c.getCoverImage()),
                    menuImagePathResolver.defaultCampaignCover()
            ));
            Map<String, Object> item = campaignToMap(c);
            if (userId != null) {
                int participated = campaignService.getUserParticipationCount(userId, c.getId());
                int limit = c.getPerUserLimit() != null ? c.getPerUserLimit() : 1;
                item.put("userParticipated", participated);
                item.put("canParticipate", participated < limit);
            }
            result.add(item);
        }
        return Result.success(result);
    }

    @GetMapping("/{id:\\d+}")
    public Result<Map<String, Object>> detail(@PathVariable Long id,
                                               @RequestAttribute(required = false) Long userId) {
        Campaign c = campaignMapper.selectById(id);
        if (c == null) return Result.error("活动不存在");
        c.setCoverImage(imageDataUriResolver.normalize(
                menuImagePathResolver.resolveCampaignCover(c.getCoverImage()),
                menuImagePathResolver.defaultCampaignCover()
        ));
        Map<String, Object> item = campaignToMap(c);
        if (userId != null) {
            int participated = campaignService.getUserParticipationCount(userId, c.getId());
            int limit = c.getPerUserLimit() != null ? c.getPerUserLimit() : 1;
            item.put("userParticipated", participated);
            item.put("canParticipate", participated < limit);
        }
        return Result.success(item);
    }

    @PostMapping("/{id}/participate")
    public Result<Map<String, Object>> participate(@RequestAttribute Long userId, @PathVariable Long id) {
        return Result.success(campaignService.participate(userId, id));
    }

    @GetMapping("/match-order")
    public Result<List<Map<String, Object>>> matchOrder(
            @RequestAttribute Long userId,
            @RequestParam String productIds,
            @RequestParam(required = false) String totalAmount) {
        List<Long> ids = Arrays.stream(productIds.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(s -> {
                    try {
                        return Long.parseLong(s);
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (ids.isEmpty()) return Result.success(Collections.emptyList());
        BigDecimal parsedTotal = null;
        if (totalAmount != null && !totalAmount.trim().isEmpty()) {
            try {
                parsedTotal = new BigDecimal(totalAmount.trim());
            } catch (Exception ignore) {}
        }
        return Result.success(campaignService.matchOrderCampaigns(userId, ids, parsedTotal));
    }

    private Map<String, Object> campaignToMap(Campaign c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("title", c.getTitle());
        m.put("subtitle", c.getSubtitle());
        m.put("coverImage", c.getCoverImage());
        m.put("type", c.getType());
        m.put("startTime", c.getStartTime());
        m.put("endTime", c.getEndTime());
        m.put("tag", c.getTag());
        m.put("reward", c.getReward());
        m.put("rules", c.getRules());
        m.put("ruleDescription", c.getRuleDescription());
        m.put("participantCount", c.getParticipantCount());
        m.put("maxParticipants", c.getMaxParticipants());
        m.put("perUserLimit", c.getPerUserLimit());
        m.put("fulfillMode", c.getFulfillMode());
        m.put("targetScope", c.getTargetScope());
        return m;
    }
}
