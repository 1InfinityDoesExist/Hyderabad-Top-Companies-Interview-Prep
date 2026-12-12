package com.codivora.education.nplusone.controller;

import com.codivora.education.nplusone.dto.QueryReport;
import com.codivora.education.nplusone.service.OrderQueryService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

  private static final int MAX_PAGE_SIZE = 50;

  private final OrderQueryService orderQueryService;

  public OrderController(OrderQueryService orderQueryService) {
    this.orderQueryService = orderQueryService;
  }

  @GetMapping("/naive")
  public QueryReport naive() {
    return orderQueryService.naive();
  }

  @GetMapping("/join-fetch")
  public QueryReport joinFetch() {
    return orderQueryService.joinFetch();
  }

  @GetMapping("/entity-graph")
  public QueryReport entityGraph(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "2") int size) {
    return orderQueryService.entityGraph(pageRequest(page, size));
  }

  @GetMapping("/join-fetch-paged")
  public QueryReport joinFetchPaged(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "2") int size) {
    return orderQueryService.joinFetchPaged(pageRequest(page, size));
  }

  @GetMapping("/paged-two-phase")
  public QueryReport pagedTwoPhase(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "2") int size) {
    return orderQueryService.pagedTwoPhase(pageRequest(page, size));
  }

  private PageRequest pageRequest(int page, int size) {
    if (page < 0) {
      throw new IllegalArgumentException("page must not be negative");
    }
    if (size < 1 || size > MAX_PAGE_SIZE) {
      throw new IllegalArgumentException("size must be between 1 and " + MAX_PAGE_SIZE);
    }
    return PageRequest.of(page, size, Sort.by("id"));
  }
}
