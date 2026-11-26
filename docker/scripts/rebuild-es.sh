#!/usr/bin/env bash
set -e

echo "1. 清空 goods_index"
curl -s -XPOST 'http://localhost:9200/goods_index/_delete_by_query?refresh=true' \
  -H 'Content-Type: application/json' \
  -d '{"query":{"match_all":{}}}'
echo

echo "2. 从 MySQL 导出商品并生成 bulk 文件"
docker exec campus-mysql mysql -uroot -proot -N -B -r -e '
SELECT id, JSON_OBJECT(
  "id", id,
  "userId", user_id,
  "categoryId", category_id,
  "title", title,
  "description", description,
  "price", price,
  "originalPrice", original_price,
  "images", images,
  "condition", `condition`,
  "status", status,
  "viewCount", view_count,
  "location", location,
  "stock", stock,
  "createTime", DATE_FORMAT(create_time, "%Y-%m-%d %H:%i:%s"),
  "updateTime", DATE_FORMAT(update_time, "%Y-%m-%d %H:%i:%s")
) FROM campus_goods.tb_goods;
' 2>/dev/null | while IFS=$'\t' read -r id json; do
  printf '{"index":{"_index":"goods_index","_id":"%s"}}\n%s\n' "$id" "$json"
done > /tmp/goods_bulk.ndjson

echo "3. 写入 ES"
curl -s -XPOST 'http://localhost:9200/_bulk?refresh=true' \
  -H 'Content-Type: application/x-ndjson' \
  --data-binary @/tmp/goods_bulk.ndjson
echo

echo "4. 结果"
curl -s 'http://localhost:9200/_cat/indices/goods_index?h=index,docs.count'
curl -s 'http://localhost:9200/goods_index/_search?size=10&_source=id,title' | grep -o '"title":"[^"]*"'
