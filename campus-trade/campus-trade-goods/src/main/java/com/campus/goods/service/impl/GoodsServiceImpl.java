package com.campus.goods.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.constant.CommonConstants;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import com.campus.goods.dto.GoodsPublishDTO;
import com.campus.goods.dto.GoodsQueryDTO;
import com.campus.goods.entity.Category;
import com.campus.goods.entity.Goods;
import com.campus.goods.feign.UserFeignClient;
import com.campus.goods.mapper.GoodsMapper;
import com.campus.goods.service.CategoryService;
import com.campus.goods.service.GoodsService;
import com.campus.goods.service.GoodsStockService;
import com.campus.goods.vo.GoodsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService {

    private final CategoryService categoryService;
    private final UserFeignClient userFeignClient;
    private final GoodsStockService goodsStockService;
    private final com.campus.goods.mq.GoodsEsSyncProducer goodsEsSyncProducer;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String[] CONDITION_DESC = {"", "全新", "几乎全新", "轻微使用痕迹", "明显使用痕迹", "有破损"};

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publish(Long userId, GoodsPublishDTO dto) {
        if (!dto.isValidCategory()) {
            throw new BusinessException(400, "商品分类无效，请选择正确的分类");
        }
        Goods goods = new Goods();
        BeanUtil.copyProperties(dto, goods);
        goods.setUserId(userId);
        goods.setStatus(1);
        goods.setViewCount(0);
        if (goods.getStock() == null) {
            goods.setStock(1);
        }
        save(goods);
        goodsStockService.initStock(goods.getId(), goods.getStock());

        try {
            com.campus.goods.mq.GoodsSyncMessage syncMessage =
                com.campus.goods.mq.GoodsSyncMessage.createInsert(
                    goods.getId(), goods.getUserId(), goods.getTitle(), goods.getDescription(),
                    goods.getPrice(), goods.getStock(), goods.getCondition(), goods.getCategoryId(),
                    goods.getLocation(), goods.getCreateTime() != null ? goods.getCreateTime().toString() : null,
                    goods.getImages());
            goodsEsSyncProducer.sendInsertMessage(syncMessage);
        } catch (Exception e) {
            log.error("发送 ES 同步消息失败，但不影响主流程: goodsId={}", goods.getId(), e);
        }
        return goods.getId();
    }

    @Override
    public GoodsVO getGoodsDetail(Long goodsId) {
        Goods goods = getById(goodsId);
        if (goods == null) {
            throw new BusinessException(ResultCode.GOODS_NOT_FOUND);
        }
        // Redis INCR 浏览量，避免每次都写 MySQL
        String viewKey = CommonConstants.VIEW_COUNT_KEY + goodsId;
        redisTemplate.opsForValue().increment(viewKey);
        return convertToVO(goods, null);
    }

    @Override
    public PageResult<GoodsVO> queryGoods(GoodsQueryDTO dto) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<Goods>()
                .eq(Goods::getStatus, 1)
                .eq(dto.getCategoryId() != null, Goods::getCategoryId, dto.getCategoryId())
                .ge(dto.getMinPrice() != null, Goods::getPrice, dto.getMinPrice())
                .le(dto.getMaxPrice() != null, Goods::getPrice, dto.getMaxPrice())
                .eq(dto.getCondition() != null, Goods::getCondition, dto.getCondition())
                .like(StringUtils.hasText(dto.getKeyword()), Goods::getTitle, dto.getKeyword());

        if ("price".equals(dto.getSortField())) {
            wrapper.orderBy(true, "asc".equalsIgnoreCase(dto.getSortOrder()), Goods::getPrice);
        } else if ("viewCount".equals(dto.getSortField())) {
            wrapper.orderByDesc(Goods::getViewCount);
        } else {
            wrapper.orderByDesc(Goods::getCreateTime);
        }

        Page<Goods> page = page(new Page<>(dto.getPage(), dto.getSize()), wrapper);
        Map<Long, Category> categoryMap = loadCategoryMap(page.getRecords());
        Map<Long, Map<String, Object>> sellerMap = loadSellerMap(page.getRecords());
        List<GoodsVO> records = page.getRecords().stream()
                .map(g -> convertToVO(g, categoryMap, sellerMap))
                .collect(Collectors.toList());
        return PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    @Override
    public PageResult<GoodsVO> getMyGoods(Long userId, Integer status, Integer page, Integer size) {
        Page<Goods> p = page(new Page<>(page, size),
                new LambdaQueryWrapper<Goods>()
                        .eq(Goods::getUserId, userId)
                        .eq(status != null, Goods::getStatus, status)
                        .orderByDesc(Goods::getCreateTime));
        Map<Long, Category> categoryMap = loadCategoryMap(p.getRecords());
        Map<Long, Map<String, Object>> sellerMap = loadSellerMap(p.getRecords());
        List<GoodsVO> records = p.getRecords().stream()
                .map(g -> convertToVO(g, categoryMap, sellerMap))
                .collect(Collectors.toList());
        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGoods(Long userId, Long goodsId, GoodsPublishDTO dto) {
        if (!dto.isValidCategory()) {
            throw new BusinessException(400, "商品分类无效，请选择正确的分类");
        }
        Goods goods = getById(goodsId);
        if (goods == null) throw new BusinessException(ResultCode.GOODS_NOT_FOUND);
        if (!goods.getUserId().equals(userId)) throw new BusinessException(ResultCode.GOODS_OWNER_NOT_MATCH);
        Long originalUserId = goods.getUserId();
        Integer originalStatus = goods.getStatus();
        Integer originalViewCount = goods.getViewCount();
        Integer originalFavoriteCount = goods.getFavoriteCount();
        Integer originalSoldCount = goods.getSoldCount();
        BeanUtil.copyProperties(dto, goods, true);
        goods.setUserId(originalUserId);
        goods.setStatus(originalStatus);
        goods.setViewCount(originalViewCount);
        goods.setFavoriteCount(originalFavoriteCount);
        goods.setSoldCount(originalSoldCount);
        updateById(goods);
        if (dto.getStock() != null) {
            goodsStockService.initStock(goodsId, dto.getStock());
        }

        try {
            com.campus.goods.mq.GoodsSyncMessage syncMessage =
                com.campus.goods.mq.GoodsSyncMessage.createUpdate(
                    goods.getId(), goods.getUserId(), goods.getTitle(), goods.getDescription(),
                    goods.getPrice(), goods.getStock(), goods.getCondition(), goods.getCategoryId(),
                    goods.getLocation(), goods.getStatus(), goods.getViewCount(),
                    goods.getCreateTime() != null ? goods.getCreateTime().toString() : null, goods.getImages());
            goodsEsSyncProducer.sendUpdateMessage(syncMessage);
        } catch (Exception e) {
            log.error("发送 ES 同步消息失败，但不影响主流程: goodsId={}", goodsId, e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offShelf(Long userId, Long goodsId) {
        Goods goods = getById(goodsId);
        if (goods == null) throw new BusinessException(ResultCode.GOODS_NOT_FOUND);
        if (!goods.getUserId().equals(userId)) throw new BusinessException(ResultCode.GOODS_OWNER_NOT_MATCH);
        goods.setStatus(0);
        updateById(goods);
        try {
            com.campus.goods.mq.GoodsSyncMessage syncMessage =
                com.campus.goods.mq.GoodsSyncMessage.createUpdate(
                    goods.getId(), goods.getUserId(), goods.getTitle(), goods.getDescription(),
                    goods.getPrice(), goods.getStock(), goods.getCondition(), goods.getCategoryId(),
                    goods.getLocation(), 0, goods.getViewCount(),
                    goods.getCreateTime() != null ? goods.getCreateTime().toString() : null, goods.getImages());
            goodsEsSyncProducer.sendUpdateMessage(syncMessage);
        } catch (Exception e) {
            log.error("发送 ES 同步消息失败，但不影响主流程: goodsId={}", goodsId, e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminOffShelf(Long goodsId) {
        Goods goods = getById(goodsId);
        if (goods == null) throw new BusinessException(ResultCode.GOODS_NOT_FOUND);
        goods.setStatus(0);
        updateById(goods);
        log.info("[管理员] 强制下架商品: goodsId={}, title={}", goodsId, goods.getTitle());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onShelf(Long userId, Long goodsId) {
        Goods goods = getById(goodsId);
        if (goods == null) throw new BusinessException(ResultCode.GOODS_NOT_FOUND);
        if (!goods.getUserId().equals(userId)) throw new BusinessException(ResultCode.GOODS_OWNER_NOT_MATCH);
        Integer stock = goodsStockService.getStock(goodsId);
        if (stock == null || stock <= 0) throw new BusinessException(400, "库存为0，无法上架。请先补充库存");
        goods.setStatus(1);
        updateById(goods);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markSold(Long goodsId) {
        Goods goods = getById(goodsId);
        if (goods == null) throw new BusinessException(ResultCode.GOODS_NOT_FOUND);
        // Redis 售出数 +1
        String soldKey = CommonConstants.SOLD_COUNT_KEY + goodsId;
        redisTemplate.opsForValue().increment(soldKey);
        // 检查剩余库存，为0则下架
        Integer stock = goodsStockService.getStock(goodsId);
        if (stock != null && stock <= 0) {
            goods.setStatus(0); // 库存归零 → 下架
        } else {
            goods.setStatus(1); // 还有库存则保持在售
        }
        updateById(goods);
        // 同步库存到MySQL
        try { goodsStockService.syncStockToDb(goodsId); } catch (Exception e) { log.error("同步库存失败", e); }
    }

    @Override
    public Integer checkStock(Long goodsId) {
        return goodsStockService.getStock(goodsId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoOffShelf(Long goodsId) {
        Goods goods = getById(goodsId);
        if (goods != null && goods.getStock() != null && goods.getStock() == 0) {
            goods.setStatus(0);
            updateById(goods);
            try {
                com.campus.goods.mq.GoodsSyncMessage syncMessage =
                    com.campus.goods.mq.GoodsSyncMessage.createUpdate(
                        goods.getId(), goods.getUserId(), goods.getTitle(), goods.getDescription(),
                        goods.getPrice(), goods.getStock(), goods.getCondition(), goods.getCategoryId(),
                        goods.getLocation(), 0, goods.getViewCount(),
                        goods.getCreateTime() != null ? goods.getCreateTime().toString() : null, goods.getImages());
                goodsEsSyncProducer.sendUpdateMessage(syncMessage);
            } catch (Exception e) {
                log.error("发送 ES 同步消息失败，但不影响主流程: goodsId={}", goodsId, e);
            }
        }
    }

    private Map<Long, Category> loadCategoryMap(List<Goods> goodsList) {
        if (goodsList.isEmpty()) return Collections.emptyMap();
        List<Long> categoryIds = goodsList.stream().map(Goods::getCategoryId).distinct().collect(Collectors.toList());
        return categoryService.listByIds(categoryIds).stream().collect(Collectors.toMap(Category::getId, c -> c));
    }

    /** 批量加载卖家信息，避免 N+1 */
    private Map<Long, Map<String, Object>> loadSellerMap(List<Goods> goodsList) {
        try {
            List<Long> userIds = goodsList.stream()
                    .map(Goods::getUserId)
                    .distinct()
                    .collect(Collectors.toList());
            if (userIds.isEmpty()) return Collections.emptyMap();
            var result = userFeignClient.batchGetUserInfo(userIds);
            if (result != null && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.warn("批量获取卖家信息失败，将降级为逐个查询: {}", e.getMessage());
        }
        return Collections.emptyMap();
    }

    private GoodsVO convertToVO(Goods goods) {
        return convertToVO(goods, null, null);
    }

    private GoodsVO convertToVO(Goods goods, Map<Long, Category> categoryMap) {
        return convertToVO(goods, categoryMap, null);
    }

    private GoodsVO convertToVO(Goods goods, Map<Long, Category> categoryMap, Map<Long, Map<String, Object>> sellerMap) {
        GoodsVO vo = new GoodsVO();
        BeanUtil.copyProperties(goods, vo);
        if (StringUtils.hasText(goods.getImages())) {
            vo.setImageList(Arrays.asList(goods.getImages().split(",")));
        }
        if (goods.getCondition() != null && goods.getCondition() >= 1 && goods.getCondition() <= 5) {
            vo.setConditionDesc(CONDITION_DESC[goods.getCondition()]);
        }

        // 浏览量：Redis优先 → MySQL兜底
        String viewKey = CommonConstants.VIEW_COUNT_KEY + goods.getId();
        Object viewCached = redisTemplate.opsForValue().get(viewKey);
        if (viewCached != null) {
            vo.setViewCount(Integer.valueOf(viewCached.toString()));
        }

        // 售出数：Redis优先 → MySQL兜底
        String soldKey = CommonConstants.SOLD_COUNT_KEY + goods.getId();
        Object soldCached = redisTemplate.opsForValue().get(soldKey);
        if (soldCached != null) {
            vo.setSoldCount(Integer.valueOf(soldCached.toString()));
        }

        if (categoryMap != null) {
            Category category = categoryMap.get(goods.getCategoryId());
            if (category != null) vo.setCategoryName(category.getName());
        } else {
            Category category = categoryService.getById(goods.getCategoryId());
            if (category != null) vo.setCategoryName(category.getName());
        }

        vo.setStock(goodsStockService.getStock(goods.getId()));

        // 优先从批量缓存获取卖家信息，缺失时单个查询降级
        fillSellerInfo(vo, goods.getUserId(), sellerMap);
        return vo;
    }

    /** 填充卖家信息：批量缓存优先，缺失时单个查询降级 */
    private void fillSellerInfo(GoodsVO vo, Long userId, Map<Long, Map<String, Object>> sellerMap) {
        if (sellerMap != null && sellerMap.containsKey(userId)) {
            Map<String, Object> userInfo = sellerMap.get(userId);
            vo.setSellerNickname((String) userInfo.get("nickname"));
            vo.setSellerAvatar((String) userInfo.get("avatar"));
            vo.setSellerSchool((String) userInfo.get("school"));
            vo.setSellerPhone((String) userInfo.get("phone"));
            return;
        }
        try {
            var userResult = userFeignClient.getUserInfo(userId);
            if (userResult != null && userResult.getData() != null) {
                Map<String, Object> userInfo = userResult.getData();
                vo.setSellerNickname((String) userInfo.get("nickname"));
                vo.setSellerAvatar((String) userInfo.get("avatar"));
                vo.setSellerSchool((String) userInfo.get("school"));
                vo.setSellerPhone((String) userInfo.get("phone"));
            }
        } catch (Exception e) {
            log.warn("获取卖家信息失败: userId={}", userId, e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> getAllGoodsForES(Integer status) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(Goods::getStatus, status);
        List<Goods> goodsList = list(wrapper);
        return goodsList.stream().map(goods -> {
            Map<String, Object> map = BeanUtil.beanToMap(goods);
            return map;
        }).collect(Collectors.toList());
    }
}