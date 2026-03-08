package org.example.ordersystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.example.ordersystem.entity.CampaignParticipant;

@Mapper
public interface CampaignParticipantMapper extends BaseMapper<CampaignParticipant> {
    @Select("SELECT COUNT(*) FROM campaign_participant WHERE campaign_id = #{campaignId} AND user_id = #{userId}")
    int countByUserAndCampaign(@Param("campaignId") Long campaignId, @Param("userId") Long userId);

    @Update("UPDATE campaign SET participant_count = participant_count + 1 WHERE id = #{campaignId}")
    int incrementParticipantCount(@Param("campaignId") Long campaignId);
}
