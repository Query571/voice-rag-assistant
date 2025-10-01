package com.customercare.service;

import com.customercare.model.OrderStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Service
public class OrderStatusService {

    private final Random random = new Random();

    private static final List<String> STATUSES = Arrays.asList(
            "Processing",
            "Shipped",
            "In Transit",
            "Out for Delivery",
            "Delivered"
    );

    private static final List<String> LOCATIONS = Arrays.asList(
            "Distribution Center - New York",
            "Distribution Center - Los Angeles",
            "Local Facility - Your City",
            "In Transit to Destination",
            "Out for Delivery"
    );

    public OrderStatus getOrderStatus(String orderId) {
        // Mock order status - in real scenario, this would query a database
        String status = STATUSES.get(random.nextInt(STATUSES.size()));
        String location = LOCATIONS.get(random.nextInt(LOCATIONS.size()));
        
        LocalDate estimatedDelivery = LocalDate.now().plusDays(random.nextInt(5) + 1);
        String trackingNumber = "TRK" + (100000 + random.nextInt(900000));

        return OrderStatus.builder()
                .orderId(orderId)
                .status(status)
                .currentLocation(location)
                .estimatedDelivery(estimatedDelivery.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")))
                .trackingNumber(trackingNumber)
                .build();
    }

    public String extractOrderId(String query) {
        // Simple extraction - looks for patterns like #12345 or order 12345
        String[] words = query.split("\\s+");
        for (String word : words) {
            if (word.matches("#?\\d{4,6}")) {
                return word.replaceAll("#", "");
            }
        }
        // Return a default order ID if none found
        return "12345";
    }
}

