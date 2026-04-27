package com.campus.search.mq;

import cn.hutool.json.JSONUtil;
import com.campus.search.entity.GoodsDoc;
import com.campus.search.service.GoodsSearchService;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Canal数据同步消费�?
 * 监听Canal发送的MySQL binlog变更消息，异步同步商品数据到Elasticsearch
 */
@Slf4j
@Component
public class CanalGoodsConsumer {

    @Resource
    private GoodsSearchService goodsSearchService;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 监听商品表变更队�?
     */
    @RabbitListener(queues = CanalSyncMQConfig.GOODS_SYNC_QUEUE)
    public void handleGoodsChange(Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        
        try {
            // 从消息体中获取JSON字符串
            String jsonBody = new String(message.getBody(), "UTF-8");
            log.info("收到Canal商品变更消息: {}", jsonBody);
            
            // 手动反序列化为本地 CanalMessage 类型
            CanalMessage canalMessage = JSONUtil.toBean(jsonBody, CanalMessage.class);

            log.info("解析Canal消息成功: type={}, table={}, database={}", 
                    canalMessage.getType(), canalMessage.getTable(), canalMessage.getDatabase());

            // 只处理campus_goods数据库的tb_goods�?
            if (!"campus_goods".equals(canalMessage.getDatabase()) || 
                !"tb_goods".equals(canalMessage.getTable())) {
                log.warn("非商品表数据，忽略处�? database={}, table={}", 
                        canalMessage.getDatabase(), canalMessage.getTable());
                channel.basicAck(deliveryTag, false);
                return;
            }

            List<Map<String, String>> dataList = canalMessage.getData();
            if (dataList == null || dataList.isEmpty()) {
                log.warn("Canal消息数据为空");
                channel.basicAck(deliveryTag, false);
                return;
            }

            // 处理每条数据变更
            for (Map<String, String> data : dataList) {
                processGoodsData(canalMessage.getType(), data);
            }

            // 手动确认消息
            channel.basicAck(deliveryTag, false);
            log.info("Canal商品变更消息处理成功: type={}", canalMessage.getType());
            
        } catch (Exception e) {
            log.error("处理Canal商品变更消息失败: type={}", canalMessage.getType(), e);
            
            // 判断是否重新入队
            Boolean redelivered = message.getMessageProperties().getRedelivered();
            if (Boolean.TRUE.equals(redelivered)) {
                // 已经重试过，拒绝消息并进入死信队�?
                log.error("消息重试失败，进入死信队�? type={}", canalMessage.getType());
                channel.basicNack(deliveryTag, false, false);
            } else {
                // 重新入队重试
                log.warn("消息处理失败，重新入�? type={}", canalMessage.getType());
                channel.basicNack(deliveryTag, false, true);
            }
        }
    }

    /**
     * 处理商品数据
     */
    private void processGoodsData(String type, Map<String, String> data) {
        Long goodsId = Long.parseLong(data.get("id"));
        
        switch (type.toUpperCase()) {
            case "INSERT":
                // 新增商品到ES
                GoodsDoc insertDoc = convertToGoodsDoc(data);
                goodsSearchService.addGoods(insertDoc);
                log.info("商品新增到ES成功: goodsId={}", goodsId);
                break;
                
            case "UPDATE":
                // 更新ES中的商品
                GoodsDoc updateDoc = convertToGoodsDoc(data);
                goodsSearchService.updateGoods(updateDoc);
                log.info("商品更新到ES成功: goodsId={}", goodsId);
                break;
                
            case "DELETE":
                // 从ES删除商品
                goodsSearchService.deleteGoods(goodsId);
                log.info("商品从ES删除成功: goodsId={}", goodsId);
                break;
                
            default:
                log.warn("未知的操作类�? {}", type);
                break;
        }
    }

    /**
     * 将Canal数据转换为GoodsDoc
     */
    private GoodsDoc convertToGoodsDoc(Map<String, String> data) {
        GoodsDoc doc = new GoodsDoc();
        
        doc.setId(parseLong(data.get("id")));
        doc.setUserId(parseLong(data.get("user_id")));
        doc.setCategoryId(parseLong(data.get("category_id")));
        doc.setTitle(data.get("title"));
        doc.setDescription(data.get("description"));
        doc.setPrice(parseBigDecimal(data.get("price")));
        doc.setOriginalPrice(parseBigDecimal(data.get("original_price")));
        doc.setImages(data.get("images"));
        doc.setCondition(parseInt(data.get("condition")));
        doc.setStatus(parseInt(data.get("status")));
        doc.setViewCount(parseInt(data.get("view_count")));
        doc.setLocation(data.get("location"));
        doc.setStock(parseInt(data.get("stock")));
        
        if (data.get("create_time") != null) {
            doc.setCreateTime(LocalDateTime.parse(data.get("create_time"), FORMATTER));
        }
        if (data.get("update_time") != null) {
            doc.setUpdateTime(LocalDateTime.parse(data.get("update_time"), FORMATTER));
        }
        
        return doc;
    }

    private Long parseLong(String value) {
        return value != null && !value.isEmpty() ? Long.parseLong(value) : null;
    }

    private Integer parseInt(String value) {
        return value != null && !value.isEmpty() ? Integer.parseInt(value) : null;
    }

    private BigDecimal parseBigDecimal(String value) {
        return value != null && !value.isEmpty() ? new BigDecimal(value) : null;
    }
}
