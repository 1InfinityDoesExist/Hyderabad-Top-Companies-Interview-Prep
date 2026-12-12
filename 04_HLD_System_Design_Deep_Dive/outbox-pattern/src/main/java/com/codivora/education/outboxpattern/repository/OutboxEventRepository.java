package com.codivora.education.outboxpattern.repository;

import com.codivora.education.outboxpattern.domain.OutboxEvent;
import com.codivora.education.outboxpattern.domain.OutboxStatus;
import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

  List<OutboxEvent> findByStatusOrderByIdAsc(OutboxStatus status, Limit limit);

  long countByStatus(OutboxStatus status);
}
