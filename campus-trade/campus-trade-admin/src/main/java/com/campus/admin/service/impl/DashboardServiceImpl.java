package com.campus.admin.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.admin.entity.Report;
import com.campus.admin.feign.GoodsFeignClient;
import com.campus.admin.feign.OrderFeignClient;
import com.campus.admin.feign.UserFeignClient;
import com.campus.admin.mapper.ReportMapper;
import com.campus.admin.service.DashboardService;
import com.campus.admin.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private static final String CACHE_KEY = "admin:dashboard";
    private static final Duration CACHE_TTL = Duration.ofSeconds(30);

    private final ReportMapper reportMapper;
    private final UserFeignClient userFeignClient;
    private final GoodsFeignClient goodsFeignClient;
    private final OrderFeignClient orderFeignClient;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public DashboardVO getDashboard() {
        // Redis 优先
        try {
            String cached = stringRedisTemplate.opsForValue().get(CACHE_KEY);
            if (cached != null) {
                return JSONUtil.toBean(cached, DashboardVO.class);
            }
        } catch (Exception e) {
            log.warn("[Dashboard] Redis读取失败，走实时查询: {}", e.getMessage());
        }

        // 实时查询
        DashboardVO vo = compute();

        // 写入缓存
        try {
            stringRedisTemplate.opsForValue().set(CACHE_KEY, JSONUtil.toJsonStr(vo), CACHE_TTL);
        } catch (Exception e) {
            log.warn("[Dashboard] Redis写入失败: {}", e.getMessage());
        }

        return vo;
    }

    /** 刷新缓存（举报处理、商品下架等操作后调用） */
    public void refreshCache() {
        try {
            stringRedisTemplate.delete(CACHE_KEY);
            DashboardVO vo = compute();
            stringRedisTemplate.opsForValue().set(CACHE_KEY, JSONUtil.toJsonStr(vo), CACHE_TTL);
        } catch (Exception e) {
            log.warn("[Dashboard] 刷新缓存失败: {}", e.getMessage());
        }
    }

    private DashboardVO compute() {
        DashboardVO vo = new DashboardVO();
        try { vo.setPendingReports(reportMapper.selectCount(
                new LambdaQueryWrapper<Report>().eq(Report::getStatus, 0))); } catch (Exception e) { vo.setPendingReports(0L); }
        try { vo.setTotalUsers(userFeignClient.count().getData()); } catch (Exception e) { vo.setTotalUsers(0L); }
        try { vo.setTotalGoods(goodsFeignClient.count().getData()); } catch (Exception e) { vo.setTotalGoods(0L); }
        try { vo.setTotalOrders(orderFeignClient.count().getData()); } catch (Exception e) { vo.setTotalOrders(0L); }
        vo.setTodayNewUsers(0L);
        vo.setTodayNewGoods(0L);
        vo.setTodayNewOrders(0L);
        vo.setTodayGmv("0.00");
        return vo;
    }
}
