package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.AddressRequest;
import com.ecommerce.backend.dto.AddressResponse;
import com.ecommerce.backend.service.AddressService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@PreAuthorize("hasRole('USER')")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    // =====================
    // ADD ADDRESS
    // =====================
    @PostMapping
    public AddressResponse addAddress(
            @RequestBody @Valid AddressRequest request) {

        return addressService.addAddress(request);
    }

    // =====================
    // GET MY ADDRESSES
    // =====================
    @GetMapping
    public List<AddressResponse> getMyAddresses() {

        return addressService.getUserAddresses();
    }

    // =====================
    // UPDATE ADDRESS
    // =====================
    @PutMapping("/{addressId}")
    public AddressResponse updateAddress(
            @PathVariable Long addressId,
            @RequestBody @Valid AddressRequest request) {

        return addressService.updateAddress(addressId, request);
    }

    // =====================
    // DELETE ADDRESS
    // =====================
    @DeleteMapping("/{addressId}")
    public void deleteAddress(@PathVariable Long addressId) {

        addressService.deleteAddress(addressId);
    }
}
