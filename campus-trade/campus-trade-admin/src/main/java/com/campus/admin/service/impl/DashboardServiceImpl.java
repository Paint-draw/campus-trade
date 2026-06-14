package com.campus.admin.service.impl;

import com.campus.admin.feign.GoodsFeignClient;
import com.campus.admin.feign.OrderFeignClient;
import com.campus.admin.feign.UserFeignClient;
import com.campus.admin.mapper.ReportMapper;
import com.campus.admin.service.DashboardService;
import com.campus.admin.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final ReportMapper reportMapper;
    private final UserFeignClient userFeignClient;
    private final GoodsFeignClient goodsFeignClient;
    private final OrderFeignClient orderFeignClient;

    @Override
    public DashboardVO getDashboard() {
        DashboardVO vo = new DashboardVO();
        try { vo.setPendingReports(reportMapper.selectCount(null)); } catch (Exception e) { vo.setPendingReports(0L); }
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
