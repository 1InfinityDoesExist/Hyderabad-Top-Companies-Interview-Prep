#!/usr/bin/env bash

echo "Firing 15 rapid requests to /api/ping (bucket capacity=10, refill=5 tokens/sec):"
for i in $(seq 1 15); do
  status=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8702/api/ping)
  echo "request $i -> $status"
done

echo
echo "A different client id has its own independent bucket:"
curl -s -o /dev/null -w "X-Client-Id: other-client -> %{http_code}\n" \
  -H "X-Client-Id: other-client" http://localhost:8702/api/ping

echo
echo "Full response body of a 429 (bucket already drained above):"
curl -s http://localhost:8702/api/ping
echo
