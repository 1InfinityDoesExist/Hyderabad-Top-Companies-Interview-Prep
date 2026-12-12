#!/usr/bin/env bash

BASE=http://localhost:8710

echo "1) Shorten a long URL (expect 201 Created + Base62 code):"
RESPONSE=$(curl -s -X POST "$BASE/api/shorten" \
  -H "Content-Type: application/json" \
  -d '{"longUrl":"https://www.codivora.com/hld/system-design/consistent-hashing"}')
echo "$RESPONSE"
CODE=$(echo "$RESPONSE" | grep -o '"code":"[^"]*"' | cut -d'"' -f4)
echo "short code = $CODE"

echo
echo "2) Resolve it the first time (cache MISS -> database lookup, expect 302 + Location):"
curl -s -v "$BASE/api/$CODE" 2>&1 | grep -E "^< HTTP|^< [Ll]ocation"

echo
echo "3) Resolve it again (cache HIT -> no database lookup, same 302):"
curl -s -v "$BASE/api/$CODE" 2>&1 | grep -E "^< HTTP|^< [Ll]ocation"

echo
echo "4) Resolve it three more times to make the hit ratio obvious:"
for _ in 1 2 3; do curl -s -o /dev/null "$BASE/api/$CODE"; done
echo "done"

echo
echo "5) Cache stats (hits should be 4, misses 1, databaseLookups 1):"
curl -s "$BASE/api/stats"

echo
echo
echo "6) Unknown but syntactically valid code (expect 404):"
curl -s -i "$BASE/api/zzzzzz" | head -1

echo
echo "7) Code with characters outside the Base62 alphabet (expect 404, not 500):"
curl -s -i "$BASE/api/no_such_code" | head -1

echo
echo "8) Invalid request body (expect 400 with fieldErrors):"
curl -s -X POST "$BASE/api/shorten" \
  -H "Content-Type: application/json" \
  -d '{"longUrl":"not-a-url"}'

echo
echo
echo "9) Stats again (the two 404s counted as misses but no extra cached entries):"
curl -s "$BASE/api/stats"
echo
