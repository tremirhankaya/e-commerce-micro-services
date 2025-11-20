package com.example.log.service.repository; // Paket adı log-service'e göre güncellendi

import com.example.log.service.entity.LogEntry; // Kendi entity'sini import et
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LogEntryRepository extends JpaRepository<LogEntry, Long> {}