package com.example.order.service.service;
import com.example.common.logging.dto.LogMessage;
import com.example.common.logging.publisher.LogPublisher;
import com.example.order.service.config.ProductStockClient;
import com.example.order.service.domain.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;
import com.example.common.dto.CustomerResponse;
import com.example.common.dto.ProductResponse;
import com.example.order.service.business.OrderValidator;
import com.example.order.service.dto.OrderItemResponse;
import com.example.order.service.dto.OrderRequest;
import com.example.order.service.dto.OrderResponse;
import com.example.order.service.entity.Order;
import com.example.order.service.entity.OrderItem;
import com.example.order.service.entity.OrderStatus;
import com.example.order.service.exception.OrderNotFoundException;
import com.example.order.service.exception.OrderValidationException;
import com.example.order.service.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final ApplicationEventPublisher publisher;
    private final WebClient customerClient;
    private final WebClient productClient;
    private final OrderRepository orderRepository;
    private final OrderValidator orderValidator;
    private final ProductStockClient  productStockClient;
    private final LogPublisher logPublisher;
    private final String serviceName;

    public OrderServiceImpl(
            ApplicationEventPublisher publisher, @Qualifier("customerClient") WebClient customerClient,
            @Qualifier("productClient") WebClient productClient,
            OrderRepository orderRepository,
            OrderValidator orderValidator,
            ProductStockClient productStockClient,
            LogPublisher logPublisher,
            @Value("${spring.application.name}") String serviceName) {
        this.publisher = publisher;
        this.customerClient = customerClient;
        this.productClient = productClient;
        this.orderRepository = orderRepository;
        this.orderValidator = orderValidator;
        this.productStockClient = productStockClient;
        this.logPublisher = logPublisher;
        this.serviceName = serviceName;
    }

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        orderValidator.validateForCreate(request);

        CustomerResponse customer = customerClient.get()
                .uri("/api/customers/list/{id}", request.getCustomerId())
                .retrieve()
                .bodyToMono(CustomerResponse.class)
                .block();

        if (customer == null) {
            throw new OrderValidationException("ORD-VAL-1011", request.getCustomerId());
        }

        var orderItems = new java.util.ArrayList<OrderItem>();
        var total = java.math.BigDecimal.ZERO;

        for (var it : request.getItems()) {
            ProductResponse product = productClient.get()
                    .uri("/api/products/list/{id}", it.getProductId())
                    .retrieve()
                    .bodyToMono(ProductResponse.class)
                    .block();

            if (product == null) {
                throw new OrderValidationException("ORD-VAL-1012", it.getProductId());
            }

            var unitPrice = product.price();
            var lineTotal = unitPrice.multiply(java.math.BigDecimal.valueOf(it.getQuantity()));
            total = total.add(lineTotal);

            var oi = new OrderItem();
            oi.setProductId(product.id());
            oi.setQuantity(it.getQuantity());
            oi.setUnitPrice(unitPrice);
            oi.setProductName(product.name());
            oi.setLineTotal(lineTotal);

            orderItems.add(oi);
        }

        var order = new Order();
        order.setCustomerId(customer.id());
        order.setCustomerEmail(customer.email());
        order.setStreet(customer.street());
        order.setCity(customer.city());
        order.setState(customer.state());
        order.setPostalCode(customer.postalCode());
        order.setCountry(customer.country());
        order.setTotalAmount(total);
        order.setStatus(OrderStatus.PENDING);

        for (var oi : orderItems) {
            oi.setOrder(order);
        }

        order.setItems(orderItems);


        order = orderRepository.save(order);
        for (var oi:orderItems){
            productStockClient.decreaseStock(oi.getProductId(),oi.getQuantity());
        }
        publisher.publishEvent(new OrderCreatedEvent(order.getId()));

        String logText = "Order created successfully. ID: " + order.getId() + ", Customer ID: " + order.getCustomerId();
        logPublisher.publishLog(LogMessage.create(serviceName, "INFO", log.getName(), logText, null));

        return mapToOrderResponse(order);
    }


    @Override
    public OrderResponse findOrderById(Long id) {
        var order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        return mapToOrderResponse(order);
    }

    @Override
    public boolean deleteOrderById(Long id) {
        var order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        orderRepository.delete(order);

        String logText = "Order deleted successfully. ID: " + id;
        logPublisher.publishLog(LogMessage.create(serviceName, "INFO", log.getName(), logText, null));

        return true;
    }

    @Override
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(this::mapToOrderResponse)
                .toList();
    }

    private OrderResponse mapToOrderResponse(Order order) {
        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(this::mapToOrderItemResponse)
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getTotalAmount(),
                order.getStatus().name(),
                order.getCreatedAt(),
                items
        );
    }

    private OrderItemResponse mapToOrderItemResponse(OrderItem oi) {
        return new OrderItemResponse(
                oi.getProductId(),
                oi.getProductName(),
                oi.getUnitPrice(),
                oi.getQuantity(),
                oi.getLineTotal()
        );
    }
}