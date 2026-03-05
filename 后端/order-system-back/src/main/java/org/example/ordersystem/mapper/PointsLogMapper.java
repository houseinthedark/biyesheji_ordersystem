package org.example.ordersystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.ordersystem.entity.PointsLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 积分日志Mapper
 */
@Mapper
public interface PointsLogMapper extends BaseMapper<PointsLog> {
}
