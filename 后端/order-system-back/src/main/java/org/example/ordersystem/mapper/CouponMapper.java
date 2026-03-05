package org.example.ordersystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.ordersystem.entity.Coupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 优惠券Mapper
 */
@Mapper
public interface CouponMapper extends BaseMapper<Coupon> {

    /**
     * 领取优惠券（乐观锁）
     * @param id 优惠券ID
     * @param version 当前版本号
     * @return 更新行数，0表示版本不匹配或已领完
     */
    @Update("UPDATE coupon SET claimed_count = claimed_count + 1, version = version + 1, updated_at = NOW() " +
            "WHERE id = #{id} AND claimed_count < total_count AND version = #{version}")
    int claimCouponWithVersion(@Param("id") Long id, @Param("version") Integer version);

    /**
     * 使用优惠券（乐观锁）
     * @param id 优惠券ID
     * @param version 当前版本号
     * @return 更新行数
     */
    @Update("UPDATE coupon SET used_count = used_count + 1, version = version + 1, updated_at = NOW() " +
            "WHERE id = #{id} AND version = #{version}")
    int useCouponWithVersion(@Param("id") Long id, @Param("version") Integer version);

    /**
     * 回退优惠券使用统计（乐观锁）
     * @param id 优惠券ID
     * @param version 当前版本号
     * @return 更新行数
     */
    @Update("UPDATE coupon SET used_count = used_count - 1, version = version + 1, updated_at = NOW() " +
            "WHERE id = #{id} AND used_count > 0 AND version = #{version}")
    int rollbackUsedCountWithVersion(@Param("id") Long id, @Param("version") Integer version);

    /**
     * 回退优惠券领取统计（乐观锁）
     * @param id 优惠券ID
     * @param version 当前版本号
     * @return 更新行数
     */
    @Update("UPDATE coupon SET claimed_count = claimed_count - 1, version = version + 1, updated_at = NOW() " +
            "WHERE id = #{id} AND claimed_count > 0 AND version = #{version}")
    int rollbackClaimedCountWithVersion(@Param("id") Long id, @Param("version") Integer version);
}
