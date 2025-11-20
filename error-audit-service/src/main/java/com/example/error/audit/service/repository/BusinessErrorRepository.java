package com.example.error.audit.service.repository;

import com.example.error.audit.service.entity.BusinessErrorEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BusinessErrorRepository extends JpaRepository<BusinessErrorEntry, Long> {
}