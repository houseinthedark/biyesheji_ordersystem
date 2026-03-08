package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ordersystem.common.PageQuery;
import org.example.ordersystem.common.PageResult;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.ImageDataUriResolver;
import org.example.ordersystem.common.util.ImageStorageService;
import org.example.ordersystem.common.util.MenuImagePathResolver;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.Campaign;
import org.example.ordersystem.mapper.CampaignMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/marketing/campaigns")
@RequireAdmin
public class CampaignController {

    @Autowired
    private CampaignMapper campaignMapper;
    @Autowired
    private ImageDataUriResolver imageDataUriResolver;
    @Autowired
    private MenuImagePathResolver menuImagePathResolver;
    @Autowired
    private ImageStorageService imageStorageService;

    @GetMapping
    public Result<PageResult<Campaign>> getCampaigns(PageQuery pageQuery,
                                                     @RequestParam(required = false) String status,
                                                     @RequestParam(required = false) String type,
                                                     @RequestParam(required = false) String keyword) {
        Page<Campaign> page = new Page<>(pageQuery.getPage(), pageQuery.getPageSize());
        LambdaQueryWrapper<Campaign> w = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) w.eq(Campaign::getType, type);
        if (keyword != null && !keyword.isEmpty()) w.and(q -> q.like(Campaign::getTitle, keyword).or().like(Campaign::getSubtitle, keyword));
        if (status != null && !status.isEmpty()) {
            LocalDateTime now = LocalDateTime.now();
            switch (status) {
                case "ongoing":
                    w.eq(Campaign::getIsActive, 1)
                            .le(Campaign::getStartTime, now)
                            .ge(Campaign::getEndTime, now);
                    break;
                case "upcoming":
                    w.gt(Campaign::getStartTime, now);
                    break;
                case "ended":
                    w.lt(Campaign::getEndTime, now);
                    break;
                case "draft":
                    w.eq(Campaign::getIsActive, 0);
                    break;
                default:
                    break;
            }
        }
        w.orderByDesc(Campaign::getCreatedAt);
        Page<Campaign> result = campaignMapper.selectPage(page, w);
        for (Campaign c : result.getRecords()) {
            c.setCoverImage(imageDataUriResolver.normalize(
                    menuImagePathResolver.resolveCampaignCover(c.getCoverImage()),
                    menuImagePathResolver.defaultCampaignCover()
            ));
        }
        PageResult<Campaign> pr = new PageResult<>(result.getRecords(), result.getTotal(), pageQuery.getPage(), pageQuery.getPageSize());
        return Result.success(pr);
    }

    @GetMapping("/{id}")
    public Result<Campaign> getCampaign(@PathVariable Long id) {
        Campaign c = campaignMapper.selectById(id);
        if (c == null) return Result.error("活动不存在");
        c.setCoverImage(imageDataUriResolver.normalize(
                menuImagePathResolver.resolveCampaignCover(c.getCoverImage()),
                menuImagePathResolver.defaultCampaignCover()
        ));
        return Result.success(c);
    }

    @PostMapping
    public Result<Void> createCampaign(@RequestBody Map<String, Object> body) {
        Campaign campaign = new Campaign();
        applyBody(campaign, body);
        if (campaign.getIsActive() == null) campaign.setIsActive(1);
        campaignMapper.insert(campaign);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> updateCampaign(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Campaign campaign = campaignMapper.selectById(id);
        if (campaign == null) return Result.error("活动不存在");
        applyBody(campaign, body);
        campaign.setId(id);
        campaignMapper.updateById(campaign);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteCampaign(@PathVariable Long id) {
        campaignMapper.deleteById(id);
        return Result.success();
    }

    @PutMapping("/{id}/toggle")
    public Result<Void> toggleCampaign(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Campaign c = campaignMapper.selectById(id);
        if (c == null) return Result.error("活动不存在");
        if (body != null && body.containsKey("isActive")) c.setIsActive(RequestValueUtil.toInteger(body.get("isActive")));
        campaignMapper.updateById(c);
        return Result.success();
    }

    private void applyBody(Campaign campaign, Map<String, Object> body) {
        if (body == null) return;
        if (body.containsKey("title")) campaign.setTitle(RequestValueUtil.toStringValue(body.get("title")));
        if (body.containsKey("subtitle")) campaign.setSubtitle(RequestValueUtil.toStringValue(body.get("subtitle")));
        if (body.containsKey("coverImage")) {
            campaign.setCoverImage(imageStorageService.saveBase64ImageIfNeeded(RequestValueUtil.toStringValue(body.get("coverImage")), "campaign"));
        }
        if (body.containsKey("type")) campaign.setType(RequestValueUtil.toStringValue(body.get("type")));
        if (body.containsKey("startTime")) campaign.setStartTime(toDateTime(body.get("startTime")));
        if (body.containsKey("endTime")) campaign.setEndTime(toDateTime(body.get("endTime")));
        if (body.containsKey("rules")) campaign.setRules(RequestValueUtil.toJsonString(body.get("rules")));
        if (body.containsKey("reward")) campaign.setReward(RequestValueUtil.toJsonString(body.get("reward")));
        if (body.containsKey("targetScope")) campaign.setTargetScope(RequestValueUtil.toStringValue(body.get("targetScope")));
        if (body.containsKey("targetIds")) campaign.setTargetIds(RequestValueUtil.toJsonString(body.get("targetIds")));
        if (body.containsKey("perUserLimit")) campaign.setPerUserLimit(RequestValueUtil.toInteger(body.get("perUserLimit")));
        if (body.containsKey("maxParticipants")) campaign.setMaxParticipants(RequestValueUtil.toInteger(body.get("maxParticipants")));
        if (body.containsKey("minSpend")) campaign.setMinSpend(RequestValueUtil.toBigDecimal(body.get("minSpend")));
        if (body.containsKey("fulfillMode")) campaign.setFulfillMode(RequestValueUtil.toStringValue(body.get("fulfillMode")));
        if (body.containsKey("ruleDescription")) campaign.setRuleDescription(RequestValueUtil.toStringValue(body.get("ruleDescription")));
        if (body.containsKey("tag")) campaign.setTag(RequestValueUtil.toStringValue(body.get("tag")));
        if (body.containsKey("sort")) campaign.setSort(RequestValueUtil.toInteger(body.get("sort")));
        if (body.containsKey("isActive")) campaign.setIsActive(RequestValueUtil.toInteger(body.get("isActive")));
        if (body.containsKey("participantCount")) campaign.setParticipantCount(RequestValueUtil.toInteger(body.get("participantCount")));
        if (body.containsKey("pageViews")) campaign.setPageViews(RequestValueUtil.toInteger(body.get("pageViews")));
    }

    private LocalDateTime toDateTime(Object value) {
        if (value == null) return null;
        if (value instanceof LocalDateTime) return (LocalDateTime) value;
        String s = String.valueOf(value).trim();
        if (s.isEmpty()) return null;
        try {
            return LocalDateTime.parse(s);
        } catch (Exception ignore) {
            try {
                return LocalDateTime.parse(s, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            } catch (Exception ignore2) {
                return null;
            }
        }
    }
}
