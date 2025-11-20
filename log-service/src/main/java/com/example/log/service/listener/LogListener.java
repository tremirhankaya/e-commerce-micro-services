package com.example.log.service.listener;

import com.example.common.logging.dto.LogMessage;   // RabbitMQ'dan gelen DTO (common-dto'dan)
import com.example.log.service.entity.LogEntry;    // Veritabanı Entity'si (log-service içinden)
import com.example.log.service.repository.LogEntryRepository; // Repository (log-service içinden)
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional; // Veritabanı işlemi için
import java.time.LocalDateTime; // Zaman damgası için

@Component
public class LogListener {


    private static final Logger log = LoggerFactory.getLogger(LogListener.class);

    private final LogEntryRepository logEntryRepository;

    public LogListener(LogEntryRepository logEntryRepository) {
        this.logEntryRepository = logEntryRepository;
    }


    @RabbitListener(queues = "${logging.rabbitmq.queue}") // Dinlenecek kuyruk adı ENV'den alınır
    @Transactional // Bu metot içindeki veritabanı işlemi tek bir transaction'da yapılır
    public void handleLogMessage(@Payload LogMessage message) {
        if (message == null) {
            log.warn("Alınan log mesajı null.");
            return;
        }

        log.debug("RabbitMQ'dan log mesajı alındı: {}", message);

        try {
            LogEntry entry = new LogEntry(
                    message.logLevel(),      // Log seviyesi
                    message.loggerName(),    // Logu yazan sınıf
                    message.message(),       // Log mesajı
                    message.stackTrace(),    // Stack trace (varsa)
                    message.serviceName()    // Logu gönderen servis adı
            );

            entry.setTimestamp(message.timestamp() != null ? message.timestamp() : LocalDateTime.now());

            logEntryRepository.save(entry);

            log.trace("Log mesajı veritabanına kaydedildi: ID={}", entry.getId());

        } catch (Exception e) {
            log.error("Alınan log mesajı veritabanına kaydedilemedi! Mesaj: {}", message, e);
        }
    }
}