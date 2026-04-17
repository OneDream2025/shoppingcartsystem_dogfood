package com.ecommerce.cart.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.cart.entity.ProductCategory;
import com.ecommerce.cart.mapper.ProductCategoryMapper;
import com.ecommerce.cart.vo.CategoryVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductCategoryService extends ServiceImpl<ProductCategoryMapper, ProductCategory> {

    public List<CategoryVO> getCategoryTree() {
        List<ProductCategory> categories = list(new LambdaQueryWrapper<ProductCategory>()
                .eq(ProductCategory::getStatus, 1)
                .orderByAsc(ProductCategory::getSort));

        List<CategoryVO> rootCategories = categories.stream()
                .filter(cat -> cat.getParentId() == 0)
                .map(this::convertToVO)
                .collect(Collectors.toList());

        rootCategories.forEach(root -> buildChildrenTree(root, categories));

        return rootCategories;
    }

    private void buildChildrenTree(CategoryVO parent, List<ProductCategory> allCategories) {
        List<CategoryVO> children = allCategories.stream()
                .filter(cat -> cat.getParentId().equals(parent.getId()))
                .map(this::convertToVO)
                .collect(Collectors.toList());

        parent.setChildren(children);

        children.forEach(child -> buildChildrenTree(child, allCategories));
    }

    private CategoryVO convertToVO(ProductCategory category) {
        CategoryVO vo = new CategoryVO();
        BeanUtils.copyProperties(category, vo);
        return vo;
    }
}
