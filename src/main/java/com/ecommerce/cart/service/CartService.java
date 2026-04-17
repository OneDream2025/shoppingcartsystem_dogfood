package com.ecommerce.cart.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.cart.common.BusinessException;
import com.ecommerce.cart.dto.CartAddDTO;
import com.ecommerce.cart.dto.CartUpdateDTO;
import com.ecommerce.cart.entity.Cart;
import com.ecommerce.cart.entity.Product;
import com.ecommerce.cart.mapper.CartMapper;
import com.ecommerce.cart.vo.CartVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService extends ServiceImpl<CartMapper, Cart> {

    private static final Long DEFAULT_USER_ID = 1L;

    @Resource
    private ProductService productService;

    public List<CartVO> getCartList() {
        Long userId = DEFAULT_USER_ID;
        return baseMapper.getCartListByUserId(userId);
    }

    public BigDecimal calculateSelectedTotal() {
        List<CartVO> cartList = getCartList();
        return cartList.stream()
                .filter(cart -> cart.getSelected() == 1)
                .map(cart -> cart.getPrice().multiply(new BigDecimal(cart.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional(rollbackFor = Exception.class)
    public void addToCart(CartAddDTO addDTO) {
        Long userId = DEFAULT_USER_ID;

        Product product = productService.getById(addDTO.getProductId());
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException("商品不存在或已下架");
        }

        if (addDTO.getQuantity() > product.getStock()) {
            throw new BusinessException("商品库存不足");
        }

        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId)
                .eq(Cart::getProductId, addDTO.getProductId())
                .eq(Cart::getSpec, addDTO.getSpec() != null ? addDTO.getSpec() : "");

        Cart existCart = getOne(wrapper);

        if (existCart != null) {
            int newQuantity = existCart.getQuantity() + addDTO.getQuantity();
            if (newQuantity > product.getStock()) {
                throw new BusinessException("商品库存不足");
            }
            existCart.setQuantity(newQuantity);
            updateById(existCart);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(addDTO.getProductId());
            cart.setSpec(addDTO.getSpec() != null ? addDTO.getSpec() : "");
            cart.setQuantity(addDTO.getQuantity());
            cart.setSelected(1);
            save(cart);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateCart(CartUpdateDTO updateDTO) {
        Cart cart = getById(updateDTO.getCartId());
        if (cart == null) {
            throw new BusinessException("购物车记录不存在");
        }

        if (updateDTO.getQuantity() != null) {
            Product product = productService.getById(cart.getProductId());
            if (updateDTO.getQuantity() > product.getStock()) {
                throw new BusinessException("商品库存不足");
            }
            cart.setQuantity(updateDTO.getQuantity());
        }

        if (updateDTO.getSelected() != null) {
            cart.setSelected(updateDTO.getSelected());
        }

        updateById(cart);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteCart(Long cartId) {
        removeById(cartId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void toggleSelectAll(Integer selected) {
        Long userId = DEFAULT_USER_ID;
        LambdaUpdateWrapper<Cart> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Cart::getUserId, userId)
                .set(Cart::getSelected, selected);
        update(wrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    public void clearSelectedCart() {
        Long userId = DEFAULT_USER_ID;
        LambdaUpdateWrapper<Cart> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Cart::getUserId, userId)
                .eq(Cart::getSelected, 1)
                .set(Cart::getDeleted, 1);
        update(wrapper);
    }
}
