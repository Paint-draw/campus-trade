package com.campus.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.admin.dto.ReportHandleDTO;
import com.campus.admin.dto.ReportSubmitDTO;
import com.campus.admin.entity.AdminOperationLog;
import com.campus.admin.entity.Report;
import com.campus.admin.entity.ReportReason;
import com.campus.admin.feign.GoodsFeignClient;
import com.campus.admin.feign.MessageFeignClient;
import com.campus.admin.mapper.AdminOperationLogMapper;
import com.campus.admin.mapper.ReportMapper;
import com.campus.admin.mapper.ReportReasonMapper;
import com.campus.admin.service.ReportService;
import com.campus.admin.vo.ReportVO;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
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
public class ReportServiceImpl extends ServiceImpl<ReportMapper, Report> implements ReportService {

    private final ReportReasonMapper reportReasonMapper;
    private final AdminOperationLogMapper operationLogMapper;
    private final MessageFeignClient messageFeignClient;
    private final GoodsFeignClient goodsFeignClient;

    private static final Map<Integer, String> TARGET_TYPE_MAP = Map.of(
            1, "商品", 2, "评论", 3, "用户"
    );
    private static final Map<Integer, String> STATUS_MAP = Map.of(
            0, "待处理", 1, "已处理", 2, "已驳回"
    );
    private static final Map<Integer, String> ACTION_MAP = Map.of(
            1, "下架商品", 2, "删除评论", 3, "警告用户", 4, "驳回"
    );

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitReport(Long reporterId, ReportSubmitDTO dto) {
        // 检查是否已举报过同一目标
        long count = count(new LambdaQueryWrapper<Report>()
                .eq(Report::getReporterId, reporterId)
                .eq(Report::getTargetType, dto.getTargetType())
                .eq(Report::getTargetId, dto.getTargetId())
                .eq(Report::getStatus, 0));
        if (count > 0) {
            throw new BusinessException("您已举报过该目标，请等待处理结果");
        }

        Report report = BeanUtil.copyProperties(dto, Report.class);
        report.setReporterId(reporterId);
        report.setStatus(0);
        log.info("[举报DTO] evidenceImages={}", dto.getEvidenceImages());
        log.info("[举报Entity] evidenceImages={}", report.getEvidenceImages());
        save(report);
        log.info("[举报] 用户{}举报了{}(id={}), 原因类型={}, 图片={}", reporterId, TARGET_TYPE_MAP.get(dto.getTargetType()), dto.getTargetId(), dto.getReasonType(), report.getEvidenceImages());
    }

    @Override
    public PageResult<ReportVO> getMyReports(Long userId, Integer page, Integer size) {
        Page<Report> pg = page(new Page<>(page, size),
                new LambdaQueryWrapper<Report>()
                        .eq(Report::getReporterId, userId)
                        .orderByDesc(Report::getCreateTime));
        return PageResult.of(pg.getCurrent(), pg.getSize(), pg.getTotal(),
                pg.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
    }

    @Override
    public ReportVO getReportDetail(Long reportId) {
        Report r = getById(reportId);
        if (r == null) throw new BusinessException(ResultCode.NOT_FOUND);
        return toVO(r);
    }

    @Override
    public List<ReportReason> getReasons(Integer targetType) {
        return reportReasonMapper.selectList(
                new LambdaQueryWrapper<ReportReason>()
                        .eq(targetType != null, ReportReason::getTargetType, targetType)
                        .eq(ReportReason::getStatus, 1)
                        .orderByAsc(ReportReason::getSort));
    }

    @Override
    public PageResult<ReportVO> getPendingReports(Integer page, Integer size, Integer targetType, Integer status) {
        Page<Report> pg = page(new Page<>(page, size),
                new LambdaQueryWrapper<Report>()
                        .eq(targetType != null, Report::getTargetType, targetType)
                        .eq(status != null, Report::getStatus, status)
                        .orderByAsc(Report::getCreateTime));
        return PageResult.of(pg.getCurrent(), pg.getSize(), pg.getTotal(),
                pg.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleReport(Long reportId, Long handlerId, String handlerName, ReportHandleDTO dto, String ip) {
        Report r = getById(reportId);
        if (r == null) throw new BusinessException(ResultCode.NOT_FOUND);
        if (r.getStatus() != 0) throw new BusinessException("该举报已处理");

        r.setStatus(dto.getHandleAction() == 4 ? 2 : 1); // 驳回=已驳回, 其他=已处理
        r.setHandlerId(handlerId);
        r.setHandleAction(dto.getHandleAction());
        r.setHandleResult(dto.getHandleResult());
        r.setHandledAt(LocalDateTime.now());
        updateById(r);

        // 先解析被举报者userId（删除评论前必须获取，删完后@TableLogic过滤查不到）
        Long targetUserId = resolveTargetUserId(r);

        // 执行处理动作
        if (dto.getHandleAction() == 1 && r.getTargetType() == 1) {
            // 下架商品
            try { goodsFeignClient.adminOffShelf(r.getTargetId()); log.info("[举报处理] 下架商品: goodsId={}", r.getTargetId()); }
            catch (Exception e) { log.error("[举报处理] 下架商品失败: goodsId={}", r.getTargetId(), e); }
        } else if (dto.getHandleAction() == 2 && r.getTargetType() == 2) {
            // 删除评论（userId=0 表示管理员操作）
            try { goodsFeignClient.deleteComment(r.getTargetId(), 0L); log.info("[举报处理] 删除评论: commentId={}", r.getTargetId()); }
            catch (Exception e) { log.error("[举报处理] 删除评论失败: commentId={}", r.getTargetId(), e); }
        } else if (dto.getHandleAction() == 3) {
            // 警告用户：通知被举报者（targetUserId已在前面解析）
            String targetUserMsg = "您收到了来自平台的警告，原因：" + (dto.getHandleResult() != null ? dto.getHandleResult() : "被其他用户举报");
            sendNotify(targetUserId != null ? targetUserId : r.getTargetId(), r.getTargetId(), "平台警告通知", targetUserMsg, "SYSTEM");
            log.info("[举报处理] 警告用户: userId={}", targetUserId);
        }

        // 记录操作日志
        AdminOperationLog opLog = new AdminOperationLog();
        opLog.setOperatorId(handlerId);
        opLog.setOperatorName(handlerName);
        opLog.setAction("HANDLE_REPORT");
        opLog.setTargetType("report");
        opLog.setTargetId(reportId);
        opLog.setDetail("处理举报#" + reportId + ", 动作:" + ACTION_MAP.get(dto.getHandleAction()) + ", 结果:" + dto.getHandleResult());
        opLog.setIp(ip);
        operationLogMapper.insert(opLog);
        log.info("[举报处理] 管理员{}处理举报#{}, 动作={}", handlerId, reportId, ACTION_MAP.get(dto.getHandleAction()));

        // 通知举报者
        String actionName = ACTION_MAP.getOrDefault(dto.getHandleAction(), "处理");
        String resultMsg = dto.getHandleAction() == 4
                ? "您举报的" + TARGET_TYPE_MAP.get(r.getTargetType()) + "经审核后已被驳回。"
                : "您举报的" + TARGET_TYPE_MAP.get(r.getTargetType()) + "已被" + actionName + "，感谢您的监督！";
        sendNotify(r.getReporterId(), r.getTargetId(), "举报处理结果", resultMsg, "SYSTEM");

        // 通知被举报者（驳回时不通知，targetUserId已在前面解析）
        if (dto.getHandleAction() != 4) {
            if (targetUserId != null) {
                String targetMsg = "您的" + TARGET_TYPE_MAP.get(r.getTargetType()) + "因被举报已被" + actionName
                        + (dto.getHandleResult() != null ? "，原因：" + dto.getHandleResult() : "。如有疑问请联系平台客服。");
                sendNotify(targetUserId, r.getTargetId(), "您的" + TARGET_TYPE_MAP.get(r.getTargetType()) + "被举报处理", targetMsg, "SYSTEM");
            }
        }
    }

    /** 根据举报目标类型获取实际用户ID */
    private Long resolveTargetUserId(Report r) {
        if (r.getTargetType() == 3) {
            // 举报用户：targetId就是用户ID
            return r.getTargetId();
        }
        try {
            if (r.getTargetType() == 1) {
                // 举报商品：从商品详情中取seller userId
                Map<String, Object> goods = goodsFeignClient.getGoodsDetail(r.getTargetId()).getData();
                if (goods != null) {
                    Object uid = goods.get("userId");
                    return uid != null ? Long.valueOf(uid.toString()) : null;
                }
            } else if (r.getTargetType() == 2) {
                // 举报评论：查评论作者userId
                Result<Long> res = goodsFeignClient.getCommentUserId(r.getTargetId());
                if (res != null && res.getData() != null) return res.getData();
                return null;
            }
        } catch (Exception e) {
            log.warn("[举报处理] 获取被举报方userId失败: targetType={}, targetId={}, error={}",
                    r.getTargetType(), r.getTargetId(), e.getMessage());
        }
        return null;
    }

    private void sendNotify(Long userId, Long relatedId, String title, String content, String type) {
        try {
            Map<String, Object> notif = new HashMap<>();
            notif.put("userId", userId);
            notif.put("type", type);
            notif.put("title", title);
            notif.put("content", content);
            notif.put("relatedId", relatedId);
            notif.put("isRead", 0);
            notif.put("createTime", LocalDateTime.now().toString());
            messageFeignClient.createNotification(notif);
            log.info("[通知] 已发送给userId={}: {}", userId, title);
        } catch (Exception e) {
            log.error("[通知] 发送失败: userId={}, error={}", userId, e.getMessage());
        }
    }

    private ReportVO toVO(Report r) {
        ReportVO vo = BeanUtil.copyProperties(r, ReportVO.class);
        vo.setTargetTypeDesc(TARGET_TYPE_MAP.getOrDefault(r.getTargetType(), "未知"));
        vo.setStatusDesc(STATUS_MAP.getOrDefault(r.getStatus(), "未知"));
        if (r.getHandleAction() != null) {
            vo.setHandleActionDesc(ACTION_MAP.getOrDefault(r.getHandleAction(), "未知"));
        }
        // 查询举报原因文本
        if (r.getReasonType() != null) {
            ReportReason reason = reportReasonMapper.selectById(r.getReasonType());
            if (reason != null) vo.setReasonContent(reason.getContent());
        }
        return vo;
    }
}
