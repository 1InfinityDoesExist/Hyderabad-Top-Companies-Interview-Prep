package com.codivora.education.nplusone.repository;

import com.codivora.education.nplusone.entity.Order;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long> {

  @Query("SELECT DISTINCT o FROM Order o JOIN FETCH o.items")
  List<Order> findAllWithJoinFetch();

  @EntityGraph(attributePaths = "items")
  @Query("SELECT o FROM Order o")
  Page<Order> findAllWithEntityGraph(Pageable pageable);

  @Query(
      value = "SELECT DISTINCT o FROM Order o JOIN FETCH o.items",
      countQuery = "SELECT COUNT(o) FROM Order o")
  Page<Order> findPageWithJoinFetch(Pageable pageable);

  @Query("SELECT o.id FROM Order o")
  Page<Long> findOrderIds(Pageable pageable);

  @Query("SELECT DISTINCT o FROM Order o JOIN FETCH o.items WHERE o.id IN :ids")
  List<Order> findAllWithItemsByIds(@Param("ids") List<Long> ids);
}
