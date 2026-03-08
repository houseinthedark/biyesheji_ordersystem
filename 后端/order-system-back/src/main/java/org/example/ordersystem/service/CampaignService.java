package org.example.ordersystem.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ordersystem.common.exception.BusinessException;
import org.example.ordersystem.entity.*;
import org.example.ordersystem.mapper.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class CampaignService {
    private static final Logger log = LoggerFactory.getLogger(CampaignService.class);

    @Autowired
    private CampaignMapper campaignMapper;
    @Autowired
    private CampaignParticipantMapper participantMapper;
    @Autowired
    private CouponMapper couponMapper;
    @Autowired
    private UserCouponMapper userCouponMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private ProductMapper productMapper;

    private static final ObjectMapper JSON = new ObjectMapper();

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> participate(Long userId, Long campaignId) {
        Campaign campaign = campaignMapper.selectById(campaignId);
        if (campaign == null) throw new BusinessException("活动不存在");

        LocalDateTime now = LocalDateTime.now();
        if (campaign.getIsActive() == null || campaign.getIsActive() != 1) throw new BusinessException("活动未上架");
        if (campaign.getStartTime() != null && now.isBefore(campaign.getStartTime())) throw new BusinessException("活动尚未开始");
        if (campaign.getEndTime() != null && now.isAfter(campaign.getEndTime())) throw new BusinessException("活动已结束");

        int userCount = participantMapper.countByUserAndCampaign(campaignId, userId);
        int perUserLimit = campaign.getPerUserLimit() != null ? campaign.getPerUserLimit() : 1;
        if (userCount >= perUserLimit) throw new BusinessException("您已达到参与上限");

        int maxParticipants = campaign.getMaxParticipants() != null ? campaign.getMaxParticipants() : 0;
        int currentCount = campaign.getParticipantCount() != null ? campaign.getParticipantCount() : 0;
        if (maxParticipants > 0 && currentCount >= maxParticipants) throw new BusinessException("活动参与名额已满");

        JsonNode reward = parseJson(campaign.getReward());
        String rewardType = reward != null && reward.has("type") ? reward.get("type").asText() : "";

        CampaignParticipant record = new CampaignParticipant();
        record.setCampaignId(campaignId);
        record.setUserId(userId);
        record.setStatus("fulfilled");
        record.setCreatedAt(now);

        Map<String, Object> result = new HashMap<>();
        result.put("campaignId", campaignId);
        result.put("rewardType", rewardType);

        boolean isInstant = !"order_bind".equals(campaign.getFulfillMode());
        if (isInstant) {
            switch (rewardType) {
                case "coupon":
                    fulfillCouponReward(userId, reward, campaign, record, result);
                    break;
                case "points":
                    fulfillPointsReward(userId, reward, campaignId, record, result);
                    break;
                case "gift_product":
                    fulfillGiftReward(reward, record, result);
                    break;
                case "discount_rate":
                    fulfillDiscountReward(reward, record, result);
                    break;
                default:
                    break;
            }
        } else {
            result.put("fulfillMode", "order_bind");
            result.put("message", "参与成功，下单时自动生效");
        }

        participantMapper.insert(record);
        participantMapper.incrementParticipantCount(campaignId);
        result.put("success", true);
        return result;
    }

    public int getUserParticipationCount(Long userId, Long campaignId) {
        return participantMapper.countByUserAndCampaign(campaignId, userId);
    }

    public List<Map<String, Object>> matchOrderCampaigns(Long userId, List<Long> productIds, BigDecimal totalAmount) {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Campaign> w = new LambdaQueryWrapper<>();
        w.eq(Campaign::getIsActive, 1)
                .le(Campaign::getStartTime, now)
                .ge(Campaign::getEndTime, now);
        List<Campaign> campaigns = campaignMapper.selectList(w);

        Set<Long> categoryIds = null;
        List<Map<String, Object>> matched = new ArrayList<>();

        for (Campaign c : campaigns) {
            try {
                int userCount = userId == null ? 0 : participantMapper.countByUserAndCampaign(c.getId(), userId);
                int perUserLimit = c.getPerUserLimit() != null ? c.getPerUserLimit() : 1;
                if (userCount >= perUserLimit) continue;

                int maxP = c.getMaxParticipants() != null ? c.getMaxParticipants() : 0;
                int curP = c.getParticipantCount() != null ? c.getParticipantCount() : 0;
                if (maxP > 0 && curP >= maxP) continue;

                if (c.getMinSpend() != null && totalAmount != null && totalAmount.compareTo(c.getMinSpend()) < 0) continue;

                String scope = c.getTargetScope();
                if ("product".equals(scope)) {
                    Set<Long> targetProdIds = parseIdSet(c.getTargetIds());
                    if (targetProdIds.isEmpty() || Collections.disjoint(targetProdIds, productIds)) continue;
                } else if ("category".equals(scope)) {
                    Set<Long> targetCatIds = parseIdSet(c.getTargetIds());
                    if (!targetCatIds.isEmpty()) {
                        if (categoryIds == null) {
                            categoryIds = new HashSet<>();
                            List<Product> prods = productMapper.selectBatchIds(productIds);
                            for (Product p : prods) {
                                if (p != null && p.getCategoryId() != null) categoryIds.add(p.getCategoryId());
                            }
                        }
                        if (Collections.disjoint(targetCatIds, categoryIds)) continue;
                    }
                }

                JsonNode reward = parseJson(c.getReward());
                String rewardType = reward != null && reward.has("type") ? reward.get("type").asText() : "";
                String rewardDesc = reward != null && reward.has("description") ? reward.get("description").asText() : "";

                Map<String, Object> item = new LinkedHashMap<>();
                item.put("id", c.getId());
                item.put("title", c.getTitle());
                item.put("tag", c.getTag());
                item.put("rewardType", rewardType);
                item.put("rewardDescription", rewardDesc);
                item.put("fulfillMode", c.getFulfillMode());
                item.put("participantCount", c.getParticipantCount());
                item.put("maxParticipants", c.getMaxParticipants());

                if ("coupon".equals(rewardType) && reward != null && reward.has("couponId")) {
                    Coupon coupon = couponMapper.selectById(reward.get("couponId").asLong());
                    if (coupon != null) {
                        item.put("couponName", coupon.getName());
                        item.put("couponRemaining", coupon.getTotalCount() - coupon.getClaimedCount());
                    }
                } else if ("points".equals(rewardType) && reward != null && reward.has("points")) {
                    item.put("points", reward.get("points").asInt());
                } else if ("gift_product".equals(rewardType)) {
                    item.put("giftProductName", reward != null && reward.has("giftProductName") ? reward.get("giftProductName").asText() : "赠品");
                } else if ("discount_rate".equals(rewardType) && reward != null && reward.has("discountRate")) {
                    item.put("discountRate", reward.get("discountRate").asText());
                }
                matched.add(item);
            } catch (Exception ex) {
                log.error("matchOrderCampaigns skip campaignId={}, userId={}, productIds={}, totalAmount={}",
                        c.getId(), userId, productIds, totalAmount, ex);
            }
        }
        return matched;
    }

    @Transactional(rollbackFor = Exception.class)
    public String fulfillOrderCampaign(Long userId, Long campaignId, Long orderId,
                                       List<Long> productIds, BigDecimal totalAmount) {
        Campaign campaign = campaignMapper.selectById(campaignId);
        if (campaign == null) return null;

        LocalDateTime now = LocalDateTime.now();
        if (campaign.getIsActive() == null || campaign.getIsActive() != 1) return null;
        if (campaign.getStartTime() != null && now.isBefore(campaign.getStartTime())) return null;
        if (campaign.getEndTime() != null && now.isAfter(campaign.getEndTime())) return null;

        int userCount = participantMapper.countByUserAndCampaign(campaignId, userId);
        int perUserLimit = campaign.getPerUserLimit() != null ? campaign.getPerUserLimit() : 1;
        if (userCount >= perUserLimit) return null;
        int maxP = campaign.getMaxParticipants() != null ? campaign.getMaxParticipants() : 0;
        int curP = campaign.getParticipantCount() != null ? campaign.getParticipantCount() : 0;
        if (maxP > 0 && curP >= maxP) return null;
        if (campaign.getMinSpend() != null && totalAmount != null && totalAmount.compareTo(campaign.getMinSpend()) < 0) return null;

        JsonNode reward = parseJson(campaign.getReward());
        String rewardType = reward != null && reward.has("type") ? reward.get("type").asText() : "";

        CampaignParticipant record = new CampaignParticipant();
        record.setCampaignId(campaignId);
        record.setUserId(userId);
        record.setOrderId(orderId);
        record.setStatus("fulfilled");
        record.setCreatedAt(now);

        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("campaignId", campaignId);
        snapshot.put("campaignTitle", campaign.getTitle());
        snapshot.put("rewardType", rewardType);
        switch (rewardType) {
            case "coupon":
                fulfillCouponReward(userId, reward, campaign, record, snapshot);
                break;
            case "points":
                fulfillPointsReward(userId, reward, campaignId, record, snapshot);
                break;
            case "gift_product":
                fulfillGiftReward(reward, record, snapshot);
                break;
            case "discount_rate":
                fulfillDiscountReward(reward, record, snapshot);
                break;
            default:
                break;
        }

        participantMapper.insert(record);
        participantMapper.incrementParticipantCount(campaignId);
        try {
            return JSON.writeValueAsString(snapshot);
        } catch (Exception e) {
            return "{}";
        }
    }

    private void fulfillCouponReward(Long userId, JsonNode reward, Campaign campaign,
                                     CampaignParticipant record, Map<String, Object> result) {
        Long couponId = reward != null && reward.has("couponId") ? reward.get("couponId").asLong() : null;
        if (couponId == null) throw new BusinessException("活动奖励配置异常：缺少优惠券");
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null) throw new BusinessException("奖励优惠券不存在");
        if (coupon.getClaimedCount() >= coupon.getTotalCount()) throw new BusinessException("奖励优惠券已被领完");

        int updated = couponMapper.claimCouponWithVersion(couponId, coupon.getVersion());
        if (updated == 0) throw new BusinessException("优惠券领取失败，请重试");

        LocalDateTime validStart = LocalDateTime.now();
        LocalDateTime validEnd = campaign.getEndTime() != null ? campaign.getEndTime() : validStart.plusDays(7);
        UserCoupon uc = new UserCoupon();
        uc.setUserId(userId);
        uc.setCouponId(couponId);
        uc.setStatus("unused");
        uc.setValidStart(validStart);
        uc.setValidEnd(validEnd);
        uc.setCreatedAt(LocalDateTime.now());
        userCouponMapper.insert(uc);

        record.setRewardCouponId(couponId);
        record.setRewardUserCouponId(uc.getId());
        result.put("couponName", coupon.getName());
        result.put("userCouponId", uc.getId());
        result.put("message", "优惠券已发放至卡包");
    }

    private void fulfillPointsReward(Long userId, JsonNode reward, Long campaignId,
                                     CampaignParticipant record, Map<String, Object> result) {
        int points = reward != null && reward.has("points") ? reward.get("points").asInt() : 0;
        if (points <= 0) throw new BusinessException("活动奖励配置异常：积分数无效");
        userService.addPoints(userId, points, "活动奖励", 1, null, "campaign", campaignId);
        record.setRewardPoints(points);
        result.put("points", points);
        result.put("message", "+" + points + " 积分已到账");
    }

    private void fulfillGiftReward(JsonNode reward, CampaignParticipant record, Map<String, Object> result) {
        Long productId = reward != null && reward.has("giftProductId") ? reward.get("giftProductId").asLong() : null;
        String productName = reward != null && reward.has("giftProductName") ? reward.get("giftProductName").asText() : "赠品";
        if (productId == null) throw new BusinessException("活动奖励配置异常：缺少赠品");
        record.setRewardGiftProductId(productId);
        result.put("giftProductId", productId);
        result.put("giftProductName", productName);
        result.put("message", "赠品「" + productName + "」已记录，下单时可选择");
    }

    private void fulfillDiscountReward(JsonNode reward, CampaignParticipant record, Map<String, Object> result) {
        BigDecimal rate = reward != null && reward.has("discountRate")
                ? new BigDecimal(reward.get("discountRate").asText())
                : null;
        if (rate == null) throw new BusinessException("活动奖励配置异常：缺少折扣比例");
        record.setRewardDiscountRate(rate);
        result.put("discountRate", rate);
        result.put("message", "已获得 " + rate.multiply(BigDecimal.valueOf(100)).intValue() + "% 折扣");
    }

    private Set<Long> parseIdSet(String idsJson) {
        Set<Long> result = new HashSet<>();
        if (idsJson == null || idsJson.isEmpty()) return result;
        try {
            JsonNode node = JSON.readTree(idsJson);
            if (node.isArray()) {
                for (JsonNode n : node) {
                    try { result.add(n.asLong()); } catch (Exception ignore) {}
                }
            }
        } catch (Exception e) {
            for (String s : idsJson.replace("[", "").replace("]", "").replace("\"", "").split(",")) {
                try { result.add(Long.parseLong(s.trim())); } catch (Exception ignore) {}
            }
        }
        return result;
    }

    private JsonNode parseJson(String json) {
        if (json == null || json.isEmpty()) return null;
        try {
            return JSON.readTree(json);
        } catch (Exception e) {
            return null;
        }
    }
}
