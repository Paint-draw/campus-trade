#!/usr/bin/env bash
ids=$(cat /tmp/jmeter_goods_ids.json)
curl -s -XPOST 'http://localhost:9200/goods_index/_delete_by_query?refresh=true' \
  -H 'Content-Type: application/json' \
  -d "{\"query\":{\"terms\":{\"id\":$ids}}}"
echo
curl -s 'http://localhost:9200/_cat/indices/goods_index?h=index,docs.count'
