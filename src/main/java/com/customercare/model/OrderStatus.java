package com.customercare.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatus {
    private String orderId;
    private String status;
    private String estimatedDelivery;
    private String trackingNumber;
    private String currentLocation;
}

