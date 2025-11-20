package com.example.common.dto.invoice;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
//değiştirilemez oldugu için record
public record InvoiceCreateMessage(
        Long orderId,
        Long customerId,
        String customerEmail,
        String street, String city, String state, String postalCode, String country,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        List<Item> items
) {
    public record Item(Long productId, String productName, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {}
}
