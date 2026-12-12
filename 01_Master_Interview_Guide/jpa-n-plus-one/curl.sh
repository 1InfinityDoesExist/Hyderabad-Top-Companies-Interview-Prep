#!/usr/bin/env bash

echo "Naive endpoint (watch the console log for the app: 1 SELECT for orders + 5 more, one per order, for items):"
curl -s http://localhost:8703/api/orders/naive
echo
echo

echo "Optimized endpoint (watch the console log: a single SELECT ... LEFT JOIN FETCH ... query):"
curl -s http://localhost:8703/api/orders/optimized
echo
