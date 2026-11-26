package com.campus.search.service.impl;

import cn.hutool.json.JSONUtil;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.search.dto.GoodsSearchDTO;
import com.campus.search.entity.GoodsDoc;
import com.campus.search.service.GoodsSearchService;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.xcontent.XContentType;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class GoodsSearchServiceImpl implements GoodsSearchService {

    @Resource
    private RestHighLevelClient restHighLevelClient;

    private static final String INDEX_NAME = "goods_index";

    @Override
    public void addGoods(GoodsDoc goodsDoc) {
        try {
            IndexRequest request = new IndexRequest(INDEX_NAME);
            request.id(goodsDoc.getId().toString());
            request.source(JSONUtil.toJsonStr(goodsDoc), XContentType.JSON);
            
            restHighLevelClient.index(request, RequestOptions.DEFAULT);
            log.debug("商品添加到ES成功: goodsId={}", goodsDoc.getId());
            
        } catch (IOException e) {
            log.error("商品添加到ES失败", e);
            throw new BusinessException("商品添加到ES失败");
        }
    }

    @Override
    public void updateGoods(GoodsDoc goodsDoc) {
        try {
            UpdateRequest request = new UpdateRequest(INDEX_NAME, goodsDoc.getId().toString());
            request.doc(JSONUtil.toJsonStr(goodsDoc), XContentType.JSON);
            request.upsert(JSONUtil.toJsonStr(goodsDoc), XContentType.JSON);
            
            restHighLevelClient.update(request, RequestOptions.DEFAULT);
            log.debug("商品更新到ES成功: goodsId={}", goodsDoc.getId());
            
        } catch (IOException e) {
            log.error("商品更新到ES失败", e);
            throw new BusinessException("商品更新到ES失败");
        }
    }

    @Override
    public void deleteGoods(Long goodsId) {
        try {
            DeleteRequest request = new DeleteRequest(INDEX_NAME, goodsId.toString());
            restHighLevelClient.delete(request, RequestOptions.DEFAULT);
            log.debug("商品从ES删除成功: goodsId={}", goodsId);
            
        } catch (IOException e) {
            log.error("商品从ES删除失败", e);
            throw new BusinessException("商品从ES删除失败");
        }
    }

    @Override
    public PageResult<GoodsDoc> searchGoods(GoodsSearchDTO searchDTO) {
        try {
            SearchRequest searchRequest = new SearchRequest(INDEX_NAME);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            
            // 构建查询条件
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
            
            // 关键词搜索（标题和描述）
            if (searchDTO.getKeyword() != null && !searchDTO.getKeyword().trim().isEmpty()) {
                boolQuery.must(QueryBuilders.multiMatchQuery(
                        searchDTO.getKeyword(), 
                        "title", 
                        "description"
                ));
            }
            
            // 分类筛选
            if (searchDTO.getCategoryId() != null) {
                boolQuery.filter(QueryBuilders.termQuery("categoryId", searchDTO.getCategoryId()));
            }
            
            // 价格范围筛选（price为scaled_float类型，支持数值范围查询）
            if (searchDTO.getMinPrice() != null || searchDTO.getMaxPrice() != null) {
                if (searchDTO.getMinPrice() != null) {
                    boolQuery.filter(QueryBuilders.rangeQuery("price")
                            .gte(searchDTO.getMinPrice().doubleValue()));
                }
                if (searchDTO.getMaxPrice() != null) {
                    boolQuery.filter(QueryBuilders.rangeQuery("price")
                            .lte(searchDTO.getMaxPrice().doubleValue()));
                }
            }
            
            // 商品成色筛选
            if (searchDTO.getCondition() != null) {
                boolQuery.filter(QueryBuilders.termQuery("condition", searchDTO.getCondition()));
            }
            
            // 地点筛选
            if (searchDTO.getLocation() != null && !searchDTO.getLocation().trim().isEmpty()) {
                boolQuery.filter(QueryBuilders.matchQuery("location", searchDTO.getLocation()));
            }
            
            // 只查询上架商品
            boolQuery.filter(QueryBuilders.termQuery("status", 1));
            
            sourceBuilder.query(boolQuery);
            
            // 排序
            if (searchDTO.getSortField() != null) {
                SortOrder sortOrder = "asc".equalsIgnoreCase(searchDTO.getSortOrder()) 
                        ? SortOrder.ASC : SortOrder.DESC;
                
                switch (searchDTO.getSortField()) {
                    case "price":
                        sourceBuilder.sort(SortBuilders.fieldSort("price").order(sortOrder));
                        break;
                    case "viewCount":
                        sourceBuilder.sort(SortBuilders.fieldSort("viewCount").order(sortOrder));
                        break;
                    case "createTime":
                        sourceBuilder.sort(SortBuilders.fieldSort("createTime").order(sortOrder));
                        break;
                    default:
                        // 默认按相关性排序
                        break;
                }
            } else {
                // 默认按创建时间降序
                sourceBuilder.sort(SortBuilders.fieldSort("createTime").order(SortOrder.DESC));
            }
            
            // 分页
            int from = (searchDTO.getPageNum() - 1) * searchDTO.getPageSize();
            sourceBuilder.from(from);
            sourceBuilder.size(searchDTO.getPageSize());
            
            searchRequest.source(sourceBuilder);
            
            // 执行搜索
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            SearchHits hits = searchResponse.getHits();
            
            // 解析结果
            List<GoodsDoc> goodsList = new ArrayList<>();
            for (SearchHit hit : hits.getHits()) {
                String sourceAsString = hit.getSourceAsString();
                GoodsDoc goodsDoc = JSONUtil.toBean(sourceAsString, GoodsDoc.class);
                goodsList.add(goodsDoc);
            }
            
            // 返回分页结果
            long total = hits.getTotalHits().value;
            return PageResult.of(
                (long) searchDTO.getPageNum(),
                (long) searchDTO.getPageSize(),
                total,
                goodsList
            );
            
        } catch (IOException e) {
            log.error("搜索商品失败", e);
            throw new BusinessException("搜索商品失败");
        }
    }

    @Override
    public GoodsDoc getGoodsById(Long goodsId) {
        try {
            SearchRequest searchRequest = new SearchRequest(INDEX_NAME);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            sourceBuilder.query(QueryBuilders.termQuery("_id", goodsId.toString()));
            sourceBuilder.size(1);
            searchRequest.source(sourceBuilder);
            
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            SearchHits hits = searchResponse.getHits();
            
            if (hits.getHits().length > 0) {
                String sourceAsString = hits.getHits()[0].getSourceAsString();
                return JSONUtil.toBean(sourceAsString, GoodsDoc.class);
            }
            
            return null;
            
        } catch (IOException e) {
            log.error("获取商品失败: goodsId={}", goodsId, e);
            throw new BusinessException("获取商品失败");
        }
    }
}
