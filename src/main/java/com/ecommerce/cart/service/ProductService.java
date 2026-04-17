package com.ecommerce.cart.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.cart.common.BusinessException;
import com.ecommerce.cart.dto.ProductQueryDTO;
import com.ecommerce.cart.entity.Product;
import com.ecommerce.cart.entity.ProductCategory;
import com.ecommerce.cart.mapper.ProductMapper;
import com.ecommerce.cart.vo.ProductVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;

@Service
public class ProductService extends ServiceImpl<ProductMapper, Product> {

    @Resource
    private ProductCategoryService categoryService;

    public Page<ProductVO> getProductPage(ProductQueryDTO queryDTO) {
        Page<Product> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);

        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.like(Product::getName, queryDTO.getKeyword());
        }

        if (queryDTO.getCategoryId() != null) {
            wrapper.eq(Product::getCategoryId, queryDTO.getCategoryId());
        }

        wrapper.orderByDesc(Product::getCreateTime);

        Page<Product> productPage = page(page, wrapper);

        Page<ProductVO> voPage = new Page<>();
        BeanUtils.copyProperties(productPage, voPage, "records");

        voPage.setRecords(productPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(java.util.stream.Collectors.toList()));

        return voPage;
    }

    public ProductVO getProductDetail(Long id) {
        Product product = getById(id);
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException("商品不存在或已下架");
        }
        return convertToVO(product);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deductStock(Long productId, Integer quantity) {
        int rows = baseMapper.deductStock(productId, quantity);
        if (rows == 0) {
            throw new BusinessException("库存不足");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void restoreStock(Long productId, Integer quantity) {
        baseMapper.restoreStock(productId, quantity);
    }

    private ProductVO convertToVO(Product product) {
        ProductVO vo = new ProductVO();
        BeanUtils.copyProperties(product, vo);

        ProductCategory category = categoryService.getById(product.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }

        return vo;
    }
}
