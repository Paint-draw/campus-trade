package com.campus.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.admin.dto.AnnouncementDTO;
import com.campus.admin.entity.SystemAnnouncement;
import com.campus.admin.vo.AnnouncementVO;
import com.campus.common.result.PageResult;

public interface AnnouncementService extends IService<SystemAnnouncement> {

    /** 管理员发布公告 */
    void publish(Long publisherId, String publisherName, AnnouncementDTO dto, String ip);

    /** 管理员编辑公告 */
    void updateAnnouncement(Long announcementId, AnnouncementDTO dto, Long operatorId, String operatorName, String ip);

    /** 管理员撤回公告 */
    void revoke(Long announcementId, Long operatorId, String operatorName, String ip);

    /** 管理员列表 */
    PageResult<AnnouncementVO> adminList(Integer page, Integer size);

    /** 公开列表（仅已发布） */
    PageResult<AnnouncementVO> publicList(Integer page, Integer size);

    /** 公告详情 */
    AnnouncementVO getDetail(Long id);
}
