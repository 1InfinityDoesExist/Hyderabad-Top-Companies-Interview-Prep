#!/usr/bin/env bash

BASE=http://localhost:8711

echo "1) Place an order (order row + outbox row in ONE transaction):"
curl -s -X POST "$BASE/api/orders" \
  -H "Content-Type: application/json" \
  -d '{"customerId":"CUST-1001","sku":"KEYBOARD-87","quantity":2,"amount":7499.00}'

echo
echo
echo "2) Outbox immediately after (expect pending=1, sent=0, status PENDING):"
curl -s "$BASE/api/outbox"

echo
echo
echo "3) Published events right now (expect [] - the relay has not run yet):"
curl -s "$BASE/api/published"

echo
echo
echo "4) Waiting 2.5s for the scheduled relay to poll..."
sleep 2.5

echo "5) Outbox again (expect pending=0, sent=1, publishedAt set, attemptCount 1):"
curl -s "$BASE/api/outbox"

echo
echo
echo "6) Published events (expect the OrderPlaced event with its JSON payload):"
curl -s "$BASE/api/published"

echo
echo
echo "7) Now the BROKEN dual write (expect 502 BROKER_UNAVAILABLE):"
curl -s -X POST "$BASE/api/orders/broken" \
  -H "Content-Type: application/json" \
  -d '{"customerId":"CUST-2002","sku":"MOUSE-PRO","quantity":1,"amount":2999.00}'

echo
echo
echo "8) Orders (expect BOTH orders - the broken one committed anyway):"
curl -s "$BASE/api/orders"

echo
echo
echo "9) Outbox after the broken write (still only ONE event - order 2 has no event, ever):"
curl -s "$BASE/api/outbox"

echo
echo
echo "10) Wait 2.5s and re-check published (order 2 will never appear - permanent inconsistency):"
sleep 2.5
curl -s "$BASE/api/published"

echo
echo
echo "11) Validation failure (expect 400 with fieldErrors):"
curl -s -X POST "$BASE/api/orders" \
  -H "Content-Type: application/json" \
  -d '{"customerId":"","sku":"KEYBOARD-87","quantity":0,"amount":-5}'
echo
