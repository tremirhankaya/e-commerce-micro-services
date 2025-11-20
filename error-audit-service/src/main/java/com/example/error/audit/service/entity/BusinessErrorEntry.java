package com.example.error.audit.service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "business_errors")
@Getter
@Setter
@NoArgsConstructor
public class BusinessErrorEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "business_code", nullable = false, length = 50)
    private String businessCode;

    private LocalDateTime timestamp;
    private String serviceName;

    @Column(columnDefinition = "TEXT")
    private String resolvedMessage;

    @Column(columnDefinition = "TEXT")
    private String stackTrace;

}