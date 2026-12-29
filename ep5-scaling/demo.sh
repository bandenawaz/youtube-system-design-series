#!/usr/bin/env bash
# Adds a phone to the cart, then refreshes the cart 4 times through NGINX.
# Watch "server" and "count" in each line.
URL=${URL:-http://localhost:8080}
JAR=$(mktemp)
echo "Add phone:"
curl -s -c "$JAR" -b "$JAR" -X POST "$URL/cart/items?product=phone"; echo
echo "Refresh x4:"
for i in 1 2 3 4; do curl -s -c "$JAR" -b "$JAR" "$URL/cart"; echo; done
rm -f "$JAR"
