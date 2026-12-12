package com.codivora.education.beanlifecycle.repository;

import com.codivora.education.beanlifecycle.entity.AuditEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditEntryRepository extends JpaRepository<AuditEntry, Long> {}
