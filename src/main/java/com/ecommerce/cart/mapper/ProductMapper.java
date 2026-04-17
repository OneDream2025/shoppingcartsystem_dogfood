package com.ecommerce.cart.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.cart.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    int deductStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    int restoreStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
}
