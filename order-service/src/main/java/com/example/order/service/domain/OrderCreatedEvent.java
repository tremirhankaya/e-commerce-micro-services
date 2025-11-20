package com.example.order.service.domain;


//Order oluştuğunda sonra  fırlatılacak

public record OrderCreatedEvent(Long orderId) {}