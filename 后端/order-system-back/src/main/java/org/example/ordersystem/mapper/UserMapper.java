package org.example.ordersystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.ordersystem.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 用户Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 增加积分
     */
    @Update("UPDATE user SET points = points + #{amount}, updated_at = NOW() WHERE id = #{userId}")
    int addPoints(@Param("userId") Long userId, @Param("amount") Integer amount);

    /**
     * 减少积分
     */
    @Update("UPDATE user SET points = points - #{amount}, updated_at = NOW() WHERE id = #{userId} AND points >= #{amount}")
    int subtractPoints(@Param("userId") Long userId, @Param("amount") Integer amount);

    /**
     * 增加余额
     */
    @Update("UPDATE user SET balance = balance + #{amount}, updated_at = NOW() WHERE id = #{userId}")
    int addBalance(@Param("userId") Long userId, @Param("amount") java.math.BigDecimal amount);

    /**
     * 增加累计充值
     */
    @Update("UPDATE user SET total_recharge = IFNULL(total_recharge, 0) + #{amount}, updated_at = NOW() WHERE id = #{userId}")
    int addTotalRecharge(@Param("userId") Long userId, @Param("amount") java.math.BigDecimal amount);

    /**
     * 减少余额
     */
    @Update("UPDATE user SET balance = balance - #{amount}, updated_at = NOW() WHERE id = #{userId} AND balance >= #{amount}")
    int subtractBalance(@Param("userId") Long userId, @Param("amount") java.math.BigDecimal amount);
}
