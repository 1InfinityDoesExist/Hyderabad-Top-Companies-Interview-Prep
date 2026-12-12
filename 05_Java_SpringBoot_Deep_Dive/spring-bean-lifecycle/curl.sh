#!/usr/bin/env bash

BASE=http://localhost:8721

echo "1) The bean lifecycle, in the order Spring actually ran it:"
curl -s "$BASE/api/lifecycle"

echo
echo
echo "2) Self-invocation vs proxy call (expect 'NO transaction' then 'transaction ACTIVE'):"
curl -s "$BASE/api/proxy-demo"

echo
echo
echo "3) Audit rows written by both calls (transactionActive false, then true):"
curl -s "$BASE/api/audit"

echo
echo
echo "4) Unknown path (expect 404 from Spring, not a stack trace):"
curl -s -o /dev/null -w "HTTP %{http_code}\n" "$BASE/api/does-not-exist"

echo
echo "Stop the app with Ctrl+C and watch the console for the @PreDestroy line."
