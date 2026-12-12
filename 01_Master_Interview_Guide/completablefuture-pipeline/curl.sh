#!/usr/bin/env bash

echo "Happy path (userId=42, all 3 downstream calls succeed):"
curl -s http://localhost:8701/api/dashboard/42
echo
echo

echo "Failure path (userId=0, recommendations call fails, exceptionally() fallback kicks in):"
curl -s http://localhost:8701/api/dashboard/0
echo
