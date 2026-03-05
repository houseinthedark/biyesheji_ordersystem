package org.example.ordersystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.ordersystem.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 商品Mapper
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    /**
     * 扣减库存（乐观锁）
     * @param id 商品ID
     * @param quantity 扣减数量
     * @param version 当前版本号
     * @return 更新行数，0表示版本不匹配或库存不足
     */
    @Update("UPDATE product SET stock = stock - #{quantity}, version = version + 1, updated_at = NOW() " +
            "WHERE id = #{id} AND stock >= #{quantity} AND version = #{version}")
    int deductStockWithVersion(@Param("id") Long id, 
                              @Param("quantity") Integer quantity, 
                              @Param("version") Integer version);

    /**
     * 恢复库存（乐观锁）
     * @param id 商品ID
     * @param quantity 恢复数量
     * @param version 当前版本号
     * @return 更新行数
     */
    @Update("UPDATE product SET stock = stock + #{quantity}, version = version + 1, updated_at = NOW() " +
            "WHERE id = #{id} AND version = #{version}")
    int restoreStockWithVersion(@Param("id") Long id, 
                               @Param("quantity") Integer quantity, 
                               @Param("version") Integer version);
}
