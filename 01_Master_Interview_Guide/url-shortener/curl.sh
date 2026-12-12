#!/usr/bin/env bash

echo "Shorten a URL:"
RESPONSE=$(curl -s -X POST http://localhost:8704/api/shorten \
  -H "Content-Type: application/json" \
  -d '{"longUrl":"https://example.com/some/very/long/path"}')
echo "$RESPONSE"

CODE=$(echo "$RESPONSE" | grep -o '"code":"[^"]*"' | cut -d'"' -f4)

echo
echo "Follow the short code (-v shows the 302 status and Location header):"
curl -v "http://localhost:8704/api/$CODE" 2>&1 | grep -E "^< HTTP|^< [Ll]ocation|^> GET"

echo
echo "Resolve a code that cannot possibly exist yet (-i shows the 404):"
curl -i http://localhost:8704/api/zzzzzzzz 2>&1 | head -5
