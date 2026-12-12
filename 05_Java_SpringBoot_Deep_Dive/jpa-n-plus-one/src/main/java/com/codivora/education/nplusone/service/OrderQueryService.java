package com.codivora.education.nplusone.service;

import com.codivora.education.nplusone.config.SqlStatementCounter;
import com.codivora.education.nplusone.dto.OrderSummary;
import com.codivora.education.nplusone.dto.QueryReport;
import com.codivora.education.nplusone.entity.Order;
import com.codivora.education.nplusone.repository.OrderRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderQueryService {

  private final OrderRepository orderRepository;
  private final SqlStatementCounter statementCounter;

  public OrderQueryService(OrderRepository orderRepository, SqlStatementCounter statementCounter) {
    this.orderRepository = orderRepository;
    this.statementCounter = statementCounter;
  }

  @Transactional(readOnly = true)
  public QueryReport naive() {
    statementCounter.reset();
    long startedAt = System.currentTimeMillis();
    List<OrderSummary> summaries =
        orderRepository.findAll().stream().map(OrderSummary::from).toList();
    return new QueryReport(
        "findAll() then touch order.getItems() - N+1",
        statementCounter.selectCount(),
        "1 query for the orders plus 1 per order = 1 + N",
        System.currentTimeMillis() - startedAt,
        summaries.size(),
        null,
        summaries);
  }

  @Transactional(readOnly = true)
  public QueryReport joinFetch() {
    statementCounter.reset();
    long startedAt = System.currentTimeMillis();
    List<OrderSummary> summaries =
        orderRepository.findAllWithJoinFetch().stream().map(OrderSummary::from).toList();
    return new QueryReport(
        "@Query with JOIN FETCH DISTINCT",
        statementCounter.selectCount(),
        "exactly 1 query, items already in the result set",
        System.currentTimeMillis() - startedAt,
        summaries.size(),
        null,
        summaries);
  }

  @Transactional(readOnly = true)
  public QueryReport entityGraph(Pageable pageable) {
    statementCounter.reset();
    long startedAt = System.currentTimeMillis();
    Page<Order> page = orderRepository.findAllWithEntityGraph(pageable);
    List<OrderSummary> summaries = page.getContent().stream().map(OrderSummary::from).toList();
    return new QueryReport(
        "@EntityGraph with Pageable",
        statementCounter.selectCount(),
        "1 LEFT JOIN data query plus 1 count query - but watch the console for "
            + "HHH90003004: the page is sliced IN MEMORY, there is no SQL LIMIT",
        System.currentTimeMillis() - startedAt,
        summaries.size(),
        (int) page.getTotalElements(),
        summaries);
  }

  @Transactional(readOnly = true)
  public QueryReport joinFetchPaged(Pageable pageable) {
    statementCounter.reset();
    long startedAt = System.currentTimeMillis();
    Page<Order> page = orderRepository.findPageWithJoinFetch(pageable);
    List<OrderSummary> summaries = page.getContent().stream().map(OrderSummary::from).toList();
    return new QueryReport(
        "JOIN FETCH with Pageable and an explicit countQuery",
        statementCounter.selectCount(),
        "compiles and returns the right page, but Hibernate logs HHH90003004 and "
            + "pages in memory - every matching row is loaded first",
        System.currentTimeMillis() - startedAt,
        summaries.size(),
        (int) page.getTotalElements(),
        summaries);
  }

  @Transactional(readOnly = true)
  public QueryReport pagedTwoPhase(Pageable pageable) {
    statementCounter.reset();
    long startedAt = System.currentTimeMillis();
    Page<Long> ids = orderRepository.findOrderIds(pageable);
    List<Order> orders =
        ids.getContent().isEmpty()
            ? List.of()
            : orderRepository.findAllWithItemsByIds(ids.getContent());
    List<OrderSummary> summaries = orders.stream().map(OrderSummary::from).toList();
    return new QueryReport(
        "two-phase: page the ids with a real SQL LIMIT, then fetch those roots",
        statementCounter.selectCount(),
        "3 queries (count, limited id page, one fetch by id) and NO HHH90003004 - "
            + "the database does the paging",
        System.currentTimeMillis() - startedAt,
        summaries.size(),
        (int) ids.getTotalElements(),
        summaries);
  }
}
