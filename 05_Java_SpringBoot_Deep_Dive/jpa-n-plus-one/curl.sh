#!/usr/bin/env bash

BASE=http://localhost:8722

echo "1) NAIVE - findAll() then touch items (expect selectsExecuted = 1 + N = 7):"
curl -s "$BASE/api/orders/naive"

echo
echo
echo "2) JOIN FETCH - one query, items already joined (expect selectsExecuted = 1):"
curl -s "$BASE/api/orders/join-fetch"

echo
echo
echo "3) ENTITY GRAPH page 0 size 2 (expect selectsExecuted = 2: data + count, 2 orders):"
curl -s "$BASE/api/orders/entity-graph?page=0&size=2"

echo
echo
echo "4) ENTITY GRAPH page 1 size 2 (pagination really works - orders 3 and 4):"
curl -s "$BASE/api/orders/entity-graph?page=1&size=2"

echo
echo
echo "5) JOIN FETCH + Pageable (same result, same HHH90003004 in-memory paging):"
curl -s "$BASE/api/orders/join-fetch-paged?page=1&size=2"

echo
echo
echo "6) TWO-PHASE - the only variant the DATABASE pages (expect a real 'fetch first' in SQL):"
curl -s "$BASE/api/orders/paged-two-phase?page=1&size=2"

echo
echo
echo "7) Invalid page size (expect 400 BAD_REQUEST, not a stack trace):"
curl -s "$BASE/api/orders/entity-graph?page=0&size=0"

echo
echo
echo "Now read the application console: count 'Hibernate:' lines between calls and look"
echo "for 'HHH90003004: firstResult/maxResults specified with collection fetch'."
