#!/usr/bin/env bash
set -e
ids="campus-trade-common.yaml campus-trade-gateway.yaml campus-trade-user.yaml campus-trade-goods.yaml campus-trade-order.yaml campus-trade-message.yaml campus-trade-search.yaml campus-trade-admin.yaml"
for d in $ids; do
  c=$(curl -s "http://localhost:8848/nacos/v1/cs/configs?dataId=$d&group=DEFAULT_GROUP")
  n=$(printf '%s' "$c" | sed 's/192\.168\.62\.134/127.0.0.1/g')
  curl -s -X POST "http://localhost:8848/nacos/v1/cs/configs" \
    --data-urlencode "dataId=$d" \
    --data-urlencode "group=DEFAULT_GROUP" \
    --data-urlencode "content=$n" >/dev/null
  if curl -s "http://localhost:8848/nacos/v1/cs/configs?dataId=$d&group=DEFAULT_GROUP" | grep -q '192.168.62.134'; then
    echo "FAIL $d"
  else
    echo "OK $d"
  fi
done
