#!/usr/bin/env bash
curl -s -XPOST 'http://localhost:9200/goods_index/_delete_by_query?refresh=true' \
  -H 'Content-Type: application/json' \
  -d '{"query":{"match_phrase":{"title":"非法卖家商品"}}}'
echo
curl -s 'http://localhost:9200/_cat/indices/goods_index?h=index,docs.count'
