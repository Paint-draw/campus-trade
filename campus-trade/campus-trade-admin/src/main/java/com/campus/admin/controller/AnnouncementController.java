package com.campus.admin.controller;

import com.campus.admin.dto.AnnouncementDTO;
import com.campus.admin.feign.UserFeignClient;
import com.campus.admin.service.AnnouncementService;
import com.campus.admin.vo.AnnouncementVO;
import com.campus.common.constant.CommonConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@Api(tags = "公告接口")
@RestController
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;
    private final UserFeignClient userFeignClient;

    private String getAdminName(Long id) {
        try { return String.valueOf(userFeignClient.getUserInfo(id).getData().getOrDefault("nickname", "")); }
        catch (Exception e) { log.warn("获取管理员昵称失败: adminId={}, error={}", id, e.getMessage()); return ""; }
    }

    /* ========== 公开接口 ========== */

    @ApiOperation("公告列表（公开）")
    @GetMapping("/announcements")
    public Result<PageResult<AnnouncementVO>> publicList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(announcementService.publicList(page, size));
    }

    @ApiOperation("公告详情")
    @GetMapping("/announcements/{id}")
    public Result<AnnouncementVO> getDetail(@PathVariable Long id) {
        return Result.success(announcementService.getDetail(id));
    }

    /* ========== 管理员端 ========== */

    @ApiOperation("管理员-发布公告")
    @PostMapping("/admin/announcements")
    public Result<Void> publish(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long publisherId,
            @Valid @RequestBody AnnouncementDTO dto,
            javax.servlet.http.HttpServletRequest request) {
        announcementService.publish(publisherId, getAdminName(publisherId), dto, request.getRemoteAddr());
        return Result.success();
    }

    @ApiOperation("管理员-编辑公告")
    @PutMapping("/admin/announcements/{id}")
    public Result<Void> update(
            @PathVariable Long id,
            @Valid @RequestBody AnnouncementDTO dto,
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long operatorId,
            javax.servlet.http.HttpServletRequest request) {
        String name = getAdminName(operatorId);
        announcementService.updateAnnouncement(id, dto, operatorId, name, request.getRemoteAddr());
        return Result.success();
    }

    @ApiOperation("管理员-撤回公告")
    @PutMapping("/admin/announcements/{id}/revoke")
    public Result<Void> revoke(@PathVariable Long id,
                                @RequestHeader(CommonConstants.USER_ID_HEADER) Long operatorId,
                                javax.servlet.http.HttpServletRequest request) {
        String name = getAdminName(operatorId);
        announcementService.revoke(id, operatorId, name, request.getRemoteAddr());
        return Result.success();
    }

    @ApiOperation("管理员-公告列表（含草稿/撤回）")
    @GetMapping("/admin/announcements")
    public Result<PageResult<AnnouncementVO>> adminList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(announcementService.adminList(page, size));
    }
}
