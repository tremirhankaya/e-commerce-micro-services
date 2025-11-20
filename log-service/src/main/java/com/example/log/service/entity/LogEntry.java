package com.example.log.service.entity; // Paket adı log-service'e göre güncellendi

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "log_entries")
@Getter @Setter @NoArgsConstructor
public class LogEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @CreationTimestamp @Column(nullable = false, updatable = false) private LocalDateTime timestamp;
    @Column(nullable = false, length = 50) private String logLevel;
    @Column(length = 255) private String loggerName;
    @Column(nullable = false, columnDefinition = "TEXT") private String message;
    @Column(columnDefinition = "TEXT") private String stackTrace;
    @Column(length = 100) private String serviceName;

    public LogEntry(String logLevel, String loggerName, String message, String stackTrace, String serviceName) {
        this.logLevel = logLevel; this.loggerName = loggerName; this.message = message; this.stackTrace = stackTrace; this.serviceName = serviceName;
    }
}