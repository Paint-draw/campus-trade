package com.campus.search.config;

import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.CreateIndexRequest;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.common.xcontent.XContentType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.Resource;

/**
 * Elasticsearch索引初始化配置
 */
@Slf4j
@Configuration
public class ElasticsearchIndexInitializer {

    @Resource
    private RestHighLevelClient restHighLevelClient;

    @Value("${elasticsearch.host:192.168.62.134}")
    private String host;

    @Value("${elasticsearch.port:9200}")
    private Integer port;

    private static final String INDEX_NAME = "goods_index";

    /**
     * 在应用启动时初始化ES索引
     * 使用 @PostConstruct 确保在 Bean 初始化后执行
     */
    // @Bean 注解会导致方法返回值被注册为Bean，void方法不应该用@Bean
    // 改为使用 @PostConstruct 或在 @Bean 方法中返回 this
    @Bean
    public ElasticsearchIndexInitializer initGoodsIndex() {
        try {
            log.info("开始初始化 Elasticsearch 索引...");
            log.info("ES 服务器: {}: {}", host, port);
            
            // 检查 ES 连接
            boolean ping = restHighLevelClient.ping(RequestOptions.DEFAULT);
            if (!ping) {
                log.error("无法连接到 Elasticsearch 服务器: {}:{}", host, port);
                return this;
            }
            log.info("Elasticsearch 连接成功");
            
            // 检查索引是否已存在
            GetIndexRequest getRequest = new GetIndexRequest(INDEX_NAME);
            boolean exists = restHighLevelClient.indices().exists(getRequest, RequestOptions.DEFAULT);
            
            if (exists) {
                log.info("ES索引 {} 已存在，跳过初始化", INDEX_NAME);
                return this;
            }

            log.info("开始创建 ES索引 {}...", INDEX_NAME);

            // 创建索引
            CreateIndexRequest createRequest = new CreateIndexRequest(INDEX_NAME);
            
            // 定义索引映射（Mapping）
            // 注意：使用 CreateIndexRequest.mapping() 时，不需要外层的 "mappings" 包装
            String mapping = "{\n" +
                    "  \"properties\": {\n" +
                    "    \"id\": {\n" +
                    "      \"type\": \"long\"\n" +
                    "    },\n" +
                    "    \"userId\": {\n" +
                    "      \"type\": \"long\"\n" +
                    "    },\n" +
                    "    \"categoryId\": {\n" +
                    "      \"type\": \"long\"\n" +
                    "    },\n" +
                    "    \"title\": {\n" +
                    "      \"type\": \"text\",\n" +
                    "      \"analyzer\": \"ik_max_word\",\n" +
                    "      \"search_analyzer\": \"ik_smart\"\n" +
                    "    },\n" +
                    "    \"description\": {\n" +
                    "      \"type\": \"text\",\n" +
                    "      \"analyzer\": \"ik_max_word\",\n" +
                    "      \"search_analyzer\": \"ik_smart\"\n" +
                    "    },\n" +
                    "    \"price\": {\n" +
                    "      \"type\": \"scaled_float\",\n" +
                    "      \"scaling_factor\": 100\n" +
                    "    },\n" +
                    "    \"originalPrice\": {\n" +
                    "      \"type\": \"scaled_float\",\n" +
                    "      \"scaling_factor\": 100\n" +
                    "    },\n" +
                    "    \"images\": {\n" +
                    "      \"type\": \"keyword\"\n" +
                    "    },\n" +
                    "    \"condition\": {\n" +
                    "      \"type\": \"integer\"\n" +
                    "    },\n" +
                    "    \"status\": {\n" +
                    "      \"type\": \"integer\"\n" +
                    "    },\n" +
                    "    \"viewCount\": {\n" +
                    "      \"type\": \"integer\"\n" +
                    "    },\n" +
                    "    \"location\": {\n" +
                    "      \"type\": \"text\",\n" +
                    "      \"analyzer\": \"ik_smart\"\n" +
                    "    },\n" +
                    "    \"stock\": {\n" +
                    "      \"type\": \"integer\"\n" +
                    "    },\n" +
                    "    \"createTime\": {\n" +
                    "      \"type\": \"date\",\n" +
                    "      \"format\": \"yyyy-MM-dd HH:mm:ss||yyyy-MM-dd||epoch_millis\"\n" +
                    "    },\n" +
                    "    \"updateTime\": {\n" +
                    "      \"type\": \"date\",\n" +
                    "      \"format\": \"yyyy-MM-dd HH:mm:ss||yyyy-MM-dd||epoch_millis\"\n" +
                    "    }\n" +
                    "  }\n" +
                    "}";
            
            createRequest.mapping(mapping, XContentType.JSON);
            
            restHighLevelClient.indices().create(createRequest, RequestOptions.DEFAULT);
            log.info("✅ ES索引 {} 创建成功", INDEX_NAME);
            
        } catch (Exception e) {
            log.error("❌ ES索引初始化失败");
            log.error("错误类型: {}", e.getClass().getName());
            log.error("错误信息: {}", e.getMessage());
            log.error("");
            log.error("常见原因排查:");
            log.error("1. Elasticsearch 服务是否启动? 检查: docker ps | grep elasticsearch");
            log.error("2. ES 端口是否正确? 检查: {}: {}", host, port);
            log.error("3. 网络连接是否正常? 检查: ping {}", host);
            log.error("4. ES 是否安装了 IK 分词器? 检查: curl http://{}:{}/_cat/plugins", host, port);
            log.error("5. 防火墙是否开放 9200 端口?");
            log.error("");
            log.error("解决方法:");
            log.error("1. 启动 ES: docker start <es容器名>");
            log.error("2. 安装 IK 分词器: docker exec -it <es容器名> elasticsearch-plugin install https://github.com/medcl/elasticsearch-analysis-ik/releases/download/v7.12.1/elasticsearch-analysis-ik-7.12.1.zip");
            log.error("3. 重启 ES: docker restart <es容器名>");
            log.error("");
            log.error("详细堆栈信息:", e);
        }
        
        return this;
    }
}
