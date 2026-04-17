package com.ecommerce.cart.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.cart.entity.ProductCategory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductCategoryMapper extends BaseMapper<ProductCategory> {
}
