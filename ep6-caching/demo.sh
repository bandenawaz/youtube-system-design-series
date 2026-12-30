#!/usr/bin/env bash
# The four runs from the video. Watch "cache" and "tookMs" on each line.
URL=${URL:-http://localhost:8080}
get() { curl -s "$URL/products/phone-x"; echo; }
step() { echo; echo "== $1"; }

step "1. First read: cache MISS, ~500 ms"; get
step "2. Second read: cache HIT, a few ms"; get
step "3. Price drops to 15000 (database updated, cached copy deleted)"
curl -s -X PUT "$URL/products/phone-x/price?value=15000"; echo
get; get
step "4. Wait 11 s for the 10 s TTL to run out"; sleep 11; get
step "Checkout always reads the database"; curl -s -X POST "$URL/checkout/phone-x"; echo
