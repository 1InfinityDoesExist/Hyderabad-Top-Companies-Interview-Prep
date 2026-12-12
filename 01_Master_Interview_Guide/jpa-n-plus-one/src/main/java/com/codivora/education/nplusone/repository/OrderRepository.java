package com.codivora.education.nplusone.repository;

import com.codivora.education.nplusone.domain.Order;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<Order, Long> {

  @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items")
  List<Order> findAllWithItems();
}
