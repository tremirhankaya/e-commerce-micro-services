package com.example.order.service.business;

import com.example.order.service.config.ProductStockClient;
import com.example.order.service.dto.OrderItemRequest;
import com.example.order.service.dto.OrderRequest;
import com.example.order.service.exception.OrderValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
public class OrderValidator {

    @Autowired
    private ProductStockClient stockClient;

    private static final int MAX_ITEMS = 100;
    private static final int MAX_QTY_PER_ITEM = 10_000;
    private static final int MAX_DISTINCT_PRODUCTS = 100;

    public void validateForCreate(OrderRequest request) {
        if (request == null) throw new OrderValidationException("ORD-VAL-1001");
        if (request.getCustomerId() == null) throw new OrderValidationException("ORD-VAL-1002");
        if (request.getItems() == null || request.getItems().isEmpty())
            throw new OrderValidationException("ORD-VAL-1003");

        request.getItems().forEach(this::validateItem);

        assertItemCount(request.getItems());
        assertNoDuplicateProducts(request.getItems());
        assertQuantityLimits(request.getItems());
        assertStock(request.getItems());

        log.debug("Order request passed validation for customerId={}", request.getCustomerId());
    }

    private void validateItem(OrderItemRequest item) {
        if (item == null) throw new OrderValidationException("ORD-VAL-1004");
        if (item.getProductId() == null) throw new OrderValidationException("ORD-VAL-1005");
        if (item.getQuantity() == null || item.getQuantity() <= 0)
            throw new OrderValidationException("ORD-VAL-1006");
    }

    private void assertStock(List<OrderItemRequest> items) {
        for (var it : items) {
            int available = stockClient.getAvailableStock(it.getProductId());
            if (available < it.getQuantity()) {
                throw new OrderValidationException(
                        "ORD-VAL-1013",
                        it.getProductId(), available, it.getQuantity()
                );
            }
        }
    }


    private void assertItemCount(List<OrderItemRequest> items) {
        if (items.size() > MAX_ITEMS)
            throw new OrderValidationException("ORD-VAL-1007");
        long distinct = items.stream().map(OrderItemRequest::getProductId).distinct().count();
        if (distinct > MAX_DISTINCT_PRODUCTS)
            throw new OrderValidationException("ORD-VAL-1008");
    }

    private void assertNoDuplicateProducts(List<OrderItemRequest> items) {
        Set<Long> seen = new HashSet<>();
        for (OrderItemRequest it : items) {
            Long pid = it.getProductId();
            if (!seen.add(pid)) {
                throw new OrderValidationException("ORD-VAL-1009", pid);
            }
        }
    }

    private void assertQuantityLimits(List<OrderItemRequest> items) {
        for (OrderItemRequest it : items) {
            if (it.getQuantity() > MAX_QTY_PER_ITEM)
                throw new OrderValidationException("ORD-VAL-1010", it.getProductId());
        }
    }
}