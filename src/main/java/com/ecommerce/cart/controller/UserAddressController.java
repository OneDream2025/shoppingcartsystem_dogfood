package com.ecommerce.cart.controller;

import com.ecommerce.cart.common.Result;
import com.ecommerce.cart.dto.AddressDTO;
import com.ecommerce.cart.entity.UserAddress;
import com.ecommerce.cart.service.UserAddressService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/addresses")
public class UserAddressController {

    @Resource
    private UserAddressService addressService;

    @GetMapping("/list")
    public Result<List<UserAddress>> getAddressList() {
        return Result.success(addressService.getAddressList());
    }

    @GetMapping("/{id}")
    public Result<UserAddress> getAddressDetail(@PathVariable Long id) {
        return Result.success(addressService.getAddressDetail(id));
    }

    @PostMapping("/add")
    public Result<Void> addAddress(@Validated @RequestBody AddressDTO dto) {
        addressService.addAddress(dto);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> updateAddress(@Validated @RequestBody AddressDTO dto) {
        addressService.updateAddress(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteAddress(@PathVariable Long id) {
        addressService.deleteAddress(id);
        return Result.success();
    }

    @PutMapping("/default/{id}")
    public Result<Void> setDefault(@PathVariable Long id) {
        addressService.setDefault(id);
        return Result.success();
    }
}
