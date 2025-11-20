package com.example.error.audit.service.listener;

import com.example.common.error.dto.BusinessExceptionMessage;
import com.example.error.audit.service.entity.BusinessErrorEntry;
import com.example.error.audit.service.repository.BusinessErrorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class BusinessExceptionListener {

    private final BusinessErrorRepository repository;

    @RabbitListener(queues = "${ERROR_RABBITMQ_QUEUE}")
    @Transactional
    public void handleErrorMessage(@Payload BusinessExceptionMessage message) {
        log.debug("RabbitMQ'dan iş hatası mesajı alındı: {}", message.businessCode());

        try {
            BusinessErrorEntry entry = new BusinessErrorEntry();

            entry.setTimestamp(message.timestamp());
            entry.setServiceName(message.serviceName());
            entry.setBusinessCode(message.businessCode());
            entry.setResolvedMessage(message.resolvedMessage());
            entry.setStackTrace(message.stackTrace());

            repository.save(entry);
            log.trace("İş hatası veritabanına kaydedildi: ID={}", entry.getId());

        } catch (Exception e) {
            log.error("Alınan iş hatası mesajı veritabanına kaydedilemedi! Mesaj: {}", message, e);
            throw e;
        }
    }
}