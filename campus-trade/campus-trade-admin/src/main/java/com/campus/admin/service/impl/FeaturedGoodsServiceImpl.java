package com.campus.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.admin.dto.FeaturedDTO;
import com.campus.admin.entity.AdminOperationLog;
import com.campus.admin.entity.FeaturedGoods;
import com.campus.admin.mapper.AdminOperationLogMapper;
import com.campus.admin.mapper.FeaturedGoodsMapper;
import com.campus.admin.service.FeaturedGoodsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeaturedGoodsServiceImpl extends ServiceImpl<FeaturedGoodsMapper, FeaturedGoods>
        implements FeaturedGoodsService {

    private final AdminOperationLogMapper operationLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addFeatured(FeaturedDTO dto, Long operatorId, String operatorName, String ip) {
        FeaturedGoods fg = BeanUtil.copyProperties(dto, FeaturedGoods.class);
        fg.setOperatorId(operatorId);
        // 兼容多种日期格式
        fg.setStartTime(parseDateTime(dto.getStartTime()));
        fg.setEndTime(parseDateTime(dto.getEndTime()));
        fg.setStatus(1);
        save(fg);
        log.info("[精选] 添加精选商品: goodsId={}, start={}, end={}", dto.getGoodsId(), fg.getStartTime(), fg.getEndTime());
        saveOpLog(operatorId, operatorName, "FEATURED_ADD", "goods", dto.getGoodsId(), "设为精选: goodsId=" + dto.getGoodsId(), ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFeatured(Long id, Long operatorId, String operatorName, String ip) {
        FeaturedGoods fg = getById(id);
        if (fg != null) {
            fg.setStatus(0);
            updateById(fg);
            log.info("[精选] 移除精选商品: id={}", id);
            saveOpLog(operatorId, operatorName, "FEATURED_REMOVE", "goods", fg.getGoodsId(), "移除精选: goodsId=" + fg.getGoodsId(), ip);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeByGoodsId(Long goodsId, Long operatorId, String operatorName, String ip) {
        List<FeaturedGoods> list = list(new LambdaQueryWrapper<FeaturedGoods>()
                .eq(FeaturedGoods::getGoodsId, goodsId)
                .eq(FeaturedGoods::getStatus, 1));
        for (FeaturedGoods fg : list) {
            fg.setStatus(0);
            updateById(fg);
        }
        log.info("[精选] 取消精选: goodsId={}, 共 {} 条", goodsId, list.size());
        saveOpLog(operatorId, operatorName, "FEATURED_REMOVE", "goods", goodsId, "取消精选: goodsId=" + goodsId, ip);
    }

    private void saveOpLog(Long operatorId, String operatorName, String action, String targetType, Long targetId, String detail, String ip) {
        try {
            AdminOperationLog opLog = new AdminOperationLog();
            opLog.setOperatorId(operatorId);
            opLog.setOperatorName(operatorName);
            opLog.setAction(action);
            opLog.setTargetType(targetType);
            opLog.setTargetId(targetId);
            opLog.setDetail(detail);
            opLog.setIp(ip);
            operationLogMapper.insert(opLog);
        } catch (Exception e) {
            log.warn("[操作日志] 写入失败: {}", e.getMessage());
        }
    }

    @Override
    public List<FeaturedGoods> listActive() {
        return list(new LambdaQueryWrapper<FeaturedGoods>()
                .eq(FeaturedGoods::getStatus, 1)
                .orderByAsc(FeaturedGoods::getPosition));
    }

    private LocalDateTime parseDateTime(String s) {
        if (s == null) return LocalDateTime.now();
        try {
            // ISO 格式: "2026-06-15T10:30:00" 或 "2026-06-15 10:30:00"
            return LocalDateTime.parse(s.replace("T", " ").substring(0, Math.min(s.length(), 19)));
        } catch (Exception e) {
            return LocalDateTime.now();
        }
    }
}
