package com.ecommerce.backend.dto;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddressResponse {

    private Long id;
    private String fullName;
    private String phone;
    private String street;
    private String landmark;
    private String city;
    private String state;
    private String postalCode;
    private String country;

}