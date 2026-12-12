package com.codivora.education.outboxpattern.repository;

import com.codivora.education.outboxpattern.domain.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {}
