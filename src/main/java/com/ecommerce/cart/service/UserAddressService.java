package com.ecommerce.cart.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.cart.common.BusinessException;
import com.ecommerce.cart.dto.AddressDTO;
import com.ecommerce.cart.entity.UserAddress;
import com.ecommerce.cart.mapper.UserAddressMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserAddressService extends ServiceImpl<UserAddressMapper, UserAddress> {

    private static final Long DEFAULT_USER_ID = 1L;

    public List<UserAddress> getAddressList() {
        Long userId = DEFAULT_USER_ID;
        return list(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .orderByDesc(UserAddress::getIsDefault)
                .orderByDesc(UserAddress::getCreateTime));
    }

    public UserAddress getAddressDetail(Long id) {
        UserAddress address = getById(id);
        if (address == null) {
            throw new BusinessException("地址不存在");
        }
        return address;
    }

    @Transactional(rollbackFor = Exception.class)
    public void addAddress(AddressDTO dto) {
        Long userId = DEFAULT_USER_ID;

        if (dto.getIsDefault() == 1) {
            cancelDefaultAddress(userId);
        }

        UserAddress address = new UserAddress();
        BeanUtils.copyProperties(dto, address);
        address.setUserId(userId);
        save(address);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(AddressDTO dto) {
        Long userId = DEFAULT_USER_ID;

        UserAddress existAddress = getById(dto.getId());
        if (existAddress == null || !existAddress.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }

        if (dto.getIsDefault() == 1) {
            cancelDefaultAddress(userId);
        }

        UserAddress address = new UserAddress();
        BeanUtils.copyProperties(dto, address);
        updateById(address);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Long id) {
        removeById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long id) {
        Long userId = DEFAULT_USER_ID;
        cancelDefaultAddress(userId);

        LambdaUpdateWrapper<UserAddress> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UserAddress::getId, id)
                .set(UserAddress::getIsDefault, 1);
        update(wrapper);
    }

    private void cancelDefaultAddress(Long userId) {
        LambdaUpdateWrapper<UserAddress> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UserAddress::getUserId, userId)
                .eq(UserAddress::getIsDefault, 1)
                .set(UserAddress::getIsDefault, 0);
        update(wrapper);
    }
}
