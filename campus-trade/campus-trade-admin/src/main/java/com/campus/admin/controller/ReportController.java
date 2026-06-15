package com.campus.admin.controller;

import com.campus.admin.dto.ReportHandleDTO;
import com.campus.admin.dto.ReportSubmitDTO;
import com.campus.admin.entity.ReportReason;
import com.campus.admin.service.DashboardService;
import com.campus.admin.service.ReportService;
import com.campus.admin.vo.ReportVO;
import com.campus.common.constant.CommonConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Api(tags = "举报接口")
@RestController
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final DashboardService dashboardService;

    /* ========== 用户端 ========== */

    @ApiOperation("获取举报原因列表")
    @GetMapping("/report/reasons")
    public Result<List<ReportReason>> getReasons(@RequestParam(required = false) Integer targetType) {
        return Result.success(reportService.getReasons(targetType));
    }

    @ApiOperation("提交举报")
    @PostMapping("/report/submit")
    public Result<Void> submitReport(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @Valid @RequestBody ReportSubmitDTO dto) {
        reportService.submitReport(userId, dto);
        return Result.success();
    }

    @ApiOperation("我的举报列表")
    @GetMapping("/report/my")
    public Result<PageResult<ReportVO>> getMyReports(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(reportService.getMyReports(userId, page, size));
    }

    @ApiOperation("举报详情")
    @GetMapping("/report/{id}")
    public Result<ReportVO> getReportDetail(@PathVariable Long id) {
        return Result.success(reportService.getReportDetail(id));
    }

    /* ========== 管理员端 ========== */

    @ApiOperation("管理员-举报列表（支持状态筛选）")
    @GetMapping("/admin/reports")
    public Result<PageResult<ReportVO>> getPendingReports(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer targetType,
            @RequestParam(required = false) Integer status) {
        return Result.success(reportService.getPendingReports(page, size, targetType, status));
    }

    @ApiOperation("管理员-处理举报")
    @PutMapping("/admin/reports/{id}/handle")
    public Result<Void> handleReport(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long handlerId,
            @Valid @RequestBody ReportHandleDTO dto) {
        reportService.handleReport(id, handlerId, dto);
        dashboardService.refreshCache();
        return Result.success();
    }
}
