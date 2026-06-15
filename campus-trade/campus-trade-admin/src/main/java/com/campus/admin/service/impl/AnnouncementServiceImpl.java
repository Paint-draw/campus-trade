package com.campus.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.admin.dto.AnnouncementDTO;
import com.campus.admin.entity.AdminOperationLog;
import com.campus.admin.entity.SystemAnnouncement;
import com.campus.admin.feign.MessageFeignClient;
import com.campus.admin.feign.UserFeignClient;
import com.campus.admin.mapper.AdminOperationLogMapper;
import com.campus.admin.mapper.SystemAnnouncementMapper;
import com.campus.admin.service.AnnouncementService;
import com.campus.admin.vo.AnnouncementVO;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnnouncementServiceImpl extends ServiceImpl<SystemAnnouncementMapper, SystemAnnouncement>
        implements AnnouncementService {

    private final UserFeignClient userFeignClient;
    private final MessageFeignClient messageFeignClient;
    private final AdminOperationLogMapper operationLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long publisherId, String publisherName, AnnouncementDTO dto, String ip) {
        SystemAnnouncement ann = BeanUtil.copyProperties(dto, SystemAnnouncement.class);
        ann.setPublisherId(publisherId);
        ann.setPublisherName(publisherName);
        if (dto.getStatus() != null && dto.getStatus() == 1) {
            ann.setPublishedAt(LocalDateTime.now());
        }
        save(ann);
        log.info("[公告] 管理员{}发布了公告: {}, status={}", publisherId, dto.getTitle(), dto.getStatus());
        saveOpLog(publisherId, publisherName, "ANNOUNCEMENT_PUBLISH", "announcement", ann.getId(),
                (dto.getStatus() == 1 ? "发布" : "保存草稿") + "公告: " + dto.getTitle(), ip);

        // 仅当status=1(已发布)时推送通知
        if (dto.getStatus() != null && dto.getStatus() == 1) {
            log.info("[公告通知] 公告状态=1，触发推送");
            sendNotifyToAll("平台公告", ann.getTitle(), ann.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAnnouncement(Long id, AnnouncementDTO dto, Long operatorId, String operatorName, String ip) {
        SystemAnnouncement ann = getById(id);
        if (ann == null) throw new BusinessException(ResultCode.NOT_FOUND);
        BeanUtil.copyProperties(dto, ann);
        if (dto.getStatus() != null && dto.getStatus() == 1 && ann.getPublishedAt() == null) {
            ann.setPublishedAt(LocalDateTime.now());
            // 首次发布（从草稿→发布），推送通知
            updateById(ann);
            sendNotifyToAll("平台公告", ann.getTitle(), ann.getId());
            return;
        }
        updateById(ann);
        saveOpLog(operatorId, operatorName, "ANNOUNCEMENT_EDIT", "announcement", id, "编辑公告: " + dto.getTitle(), ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revoke(Long id, Long operatorId, String operatorName, String ip) {
        SystemAnnouncement ann = getById(id);
        if (ann == null) throw new BusinessException(ResultCode.NOT_FOUND);
        // 撤回前记录原状态
        boolean wasPublished = ann.getStatus() != null && ann.getStatus() == 1;
        String title = ann.getTitle();
        ann.setStatus(2);
        updateById(ann);

        // 撤回已发布公告→通知用户
        if (wasPublished) {
            sendNotifyToAll(title, "平台公告「" + title + "」已被撤回", ann.getId());
        }
        saveOpLog(operatorId, operatorName, "ANNOUNCEMENT_REVOKE", "announcement", id, "撤回公告: " + title, ip);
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

    private void sendNotifyToAll(String title, String content, Long relatedId) {
        log.info("[公告通知] 开始推送, title={}", title);
        try {
            List<Long> userIds = userFeignClient.getSystemNotifyEnabledUsers().getData();
            log.info("[公告通知] 查询到 {} 位用户开启系统通知", userIds == null ? 0 : userIds.size());
            if (userIds == null || userIds.isEmpty()) {
                log.warn("[公告通知] 无用户订阅系统通知，跳过推送");
                return;
            }
            int success = 0;
            for (Long uid : userIds) {
                try {
                    Map<String, Object> notif = new HashMap<>();
                    notif.put("userId", uid);
                    notif.put("type", "SYSTEM");
                    notif.put("title", title);
                    notif.put("content", content);
                    notif.put("relatedId", relatedId);
                    notif.put("isRead", 0);
                    notif.put("createTime", LocalDateTime.now().toString());
                    messageFeignClient.createNotification(notif);
                    success++;
                } catch (Exception e) {
                    log.error("[公告通知] 推送给用户{}失败: {}", uid, e.getMessage());
                }
            }
            log.info("[公告通知] 推送完成: {}/{} 成功", success, userIds.size());
        } catch (Exception e) {
            log.error("[公告通知] 批量推送异常: ", e);
        }
    }

    @Override
    public PageResult<AnnouncementVO> adminList(Integer page, Integer size) {
        Page<SystemAnnouncement> pg = page(new Page<>(page, size),
                new LambdaQueryWrapper<SystemAnnouncement>()
                        .last("ORDER BY CASE WHEN is_top > 0 THEN 0 ELSE 1 END, is_top ASC, create_time DESC"));
        return PageResult.of(pg.getCurrent(), pg.getSize(), pg.getTotal(),
                pg.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
    }

    @Override
    public PageResult<AnnouncementVO> publicList(Integer page, Integer size) {
        Page<SystemAnnouncement> pg = page(new Page<>(page, size),
                new LambdaQueryWrapper<SystemAnnouncement>()
                        .eq(SystemAnnouncement::getStatus, 1)
                        .last("ORDER BY CASE WHEN is_top > 0 THEN 0 ELSE 1 END, is_top ASC, published_at DESC"));
        return PageResult.of(pg.getCurrent(), pg.getSize(), pg.getTotal(),
                pg.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
    }

    @Override
    public AnnouncementVO getDetail(Long id) {
        SystemAnnouncement ann = getById(id);
        if (ann == null) throw new BusinessException(ResultCode.NOT_FOUND);
        return toVO(ann);
    }

    private AnnouncementVO toVO(SystemAnnouncement a) {
        return BeanUtil.copyProperties(a, AnnouncementVO.class);
    }
}
