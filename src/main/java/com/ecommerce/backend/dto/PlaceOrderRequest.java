package com.ecommerce.backend.dto;
import lombok.*;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlaceOrderRequest {
    private Long addressId;
}
