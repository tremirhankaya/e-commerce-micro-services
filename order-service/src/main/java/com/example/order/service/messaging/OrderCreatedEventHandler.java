package com.example.order.service.messaging;

import com.example.common.dto.invoice.InvoiceCreateMessage;
import com.example.order.service.domain.OrderCreatedEvent;
import com.example.order.service.entity.Order;
import com.example.order.service.entity.OrderItem;
import com.example.order.service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

import static org.springframework.transaction.event.TransactionPhase.AFTER_COMMIT;

@Component
@RequiredArgsConstructor
public class OrderCreatedEventHandler {

    private final OrderRepository orderRepository;
    private final InvoiceEventPublisher publisher;

    @TransactionalEventListener(phase = AFTER_COMMIT)
    public void onAfterCommit(OrderCreatedEvent event) {
        Order o = orderRepository.findById(event.orderId())
                .orElseThrow(() -> new IllegalStateException("Order not found after commit: " + event.orderId()));

        List<InvoiceCreateMessage.Item> items = o.getItems().stream()
                .map(this::toItem)
                .toList();

        InvoiceCreateMessage msg = new InvoiceCreateMessage(
                o.getId(),
                o.getCustomerId(),
                o.getCustomerEmail(),
                o.getStreet(), o.getCity(), o.getState(), o.getPostalCode(), o.getCountry(),
                o.getTotalAmount(),
                o.getCreatedAt(),
                items
        );

        publisher.publish(msg);
    }

    private InvoiceCreateMessage.Item toItem(OrderItem i) {
        return new InvoiceCreateMessage.Item(
                i.getProductId(),
                i.getProductName(),
                i.getQuantity(),
                i.getUnitPrice(),
                i.getLineTotal()
        );
    }
}
