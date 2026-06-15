package com.campus.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.admin.dto.ReportHandleDTO;
import com.campus.admin.dto.ReportSubmitDTO;
import com.campus.admin.entity.Report;
import com.campus.admin.entity.ReportReason;
import com.campus.admin.vo.ReportVO;
import com.campus.common.result.PageResult;

import java.util.List;

public interface ReportService extends IService<Report> {

    /** 用户提交举报 */
    void submitReport(Long reporterId, ReportSubmitDTO dto);

    /** 用户查看我的举报列表 */
    PageResult<ReportVO> getMyReports(Long userId, Integer page, Integer size);

    /** 举报详情 */
    ReportVO getReportDetail(Long reportId);

    /** 获取举报原因列表 */
    List<ReportReason> getReasons(Integer targetType);

    /* ---- 管理员 ---- */

    /** 管理员查看举报列表（支持状态筛选，status=null则查全部） */
    PageResult<ReportVO> getPendingReports(Integer page, Integer size, Integer targetType, Integer status);

    /** 管理员处理举报 */
    void handleReport(Long reportId, Long handlerId, String handlerName, ReportHandleDTO dto, String ip);
}
