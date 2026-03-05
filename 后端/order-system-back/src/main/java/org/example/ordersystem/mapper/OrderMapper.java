package org.example.ordersystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.ordersystem.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 订单Mapper
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /**
     * 根据订单号查询订单
     * @param orderNo 订单号
     * @return 订单
     */
    @Select("SELECT * FROM orders WHERE order_no = #{orderNo}")
    Order selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 统计用户已完成订单数
     * @param userId 用户ID
     * @return 订单数
     */
    @Select("SELECT COUNT(*) FROM orders WHERE user_id = #{userId} AND status = 'completed'")
    long countCompletedByUserId(@Param("userId") Long userId);
}
