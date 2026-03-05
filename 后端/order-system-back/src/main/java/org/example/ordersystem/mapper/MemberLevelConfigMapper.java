package org.example.ordersystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.ordersystem.entity.MemberLevelConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 会员等级配置Mapper
 */
@Mapper
public interface MemberLevelConfigMapper extends BaseMapper<MemberLevelConfig> {

    /**
     * 根据等级查询配置
     * @param level 等级
     * @return 等级配置
     */
    @Select("SELECT * FROM member_level_config WHERE level = #{level}")
    MemberLevelConfig selectByLevel(@Param("level") Integer level);

    /**
     * 查询下一级配置
     * @param currentLevel 当前等级
     * @return 下一级配置
     */
    @Select("SELECT * FROM member_level_config WHERE level = #{currentLevel} + 1 ORDER BY level LIMIT 1")
    MemberLevelConfig selectNextLevel(@Param("currentLevel") Integer currentLevel);
}
