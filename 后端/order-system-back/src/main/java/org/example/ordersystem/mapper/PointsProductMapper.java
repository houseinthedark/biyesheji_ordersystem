package org.example.ordersystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.ordersystem.entity.PointsProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 积分商城商品Mapper
 */
@Mapper
public interface PointsProductMapper extends BaseMapper<PointsProduct> {

    /**
     * 扣减库存（乐观锁）
     * @param id 商品ID
     * @param version 当前版本号
     * @return 更新行数，0表示版本不匹配或库存不足
     */
    @Update("UPDATE points_product SET stock = stock - 1, version = version + 1, updated_at = NOW() " +
            "WHERE id = #{id} AND stock > 0 AND version = #{version}")
    int deductStockWithVersion(@Param("id") Long id, @Param("version") Integer version);

    /**
     * 恢复库存（乐观锁）
     * @param id 商品ID
     * @param version 当前版本号
     * @return 更新行数
     */
    @Update("UPDATE points_product SET stock = stock + 1, version = version + 1, updated_at = NOW() " +
            "WHERE id = #{id} AND version = #{version}")
    int restoreStockWithVersion(@Param("id") Long id, @Param("version") Integer version);
}
