package com.ecommerce.backend.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddressRequest {

    private String fullName;
    private String phone;
    private String street;
    private String landmark;
    private String city;
    private String state;
    private String postalCode;
    private String country;

}