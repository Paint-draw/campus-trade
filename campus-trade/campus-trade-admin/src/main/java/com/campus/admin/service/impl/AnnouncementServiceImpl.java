package com.campus.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.admin.dto.AnnouncementDTO;
import com.campus.admin.entity.SystemAnnouncement;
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
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnnouncementServiceImpl extends ServiceImpl<SystemAnnouncementMapper, SystemAnnouncement>
        implements AnnouncementService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long publisherId, String publisherName, AnnouncementDTO dto) {
        SystemAnnouncement ann = BeanUtil.copyProperties(dto, SystemAnnouncement.class);
        ann.setPublisherId(publisherId);
        ann.setPublisherName(publisherName);
        if (dto.getStatus() != null && dto.getStatus() == 1) {
            ann.setPublishedAt(LocalDateTime.now());
        }
        save(ann);
        log.info("[公告] 管理员{}发布了公告: {}", publisherId, dto.getTitle());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAnnouncement(Long id, AnnouncementDTO dto) {
        SystemAnnouncement ann = getById(id);
        if (ann == null) throw new BusinessException(ResultCode.NOT_FOUND);
        BeanUtil.copyProperties(dto, ann);
        if (dto.getStatus() != null && dto.getStatus() == 1 && ann.getPublishedAt() == null) {
            ann.setPublishedAt(LocalDateTime.now());
        }
        updateById(ann);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revoke(Long id) {
        SystemAnnouncement ann = getById(id);
        if (ann == null) throw new BusinessException(ResultCode.NOT_FOUND);
        ann.setStatus(2);
        updateById(ann);
    }

    @Override
    public PageResult<AnnouncementVO> adminList(Integer page, Integer size) {
        Page<SystemAnnouncement> pg = page(new Page<>(page, size),
                new LambdaQueryWrapper<SystemAnnouncement>()
                        .orderByDesc(SystemAnnouncement::getIsTop)
                        .orderByDesc(SystemAnnouncement::getCreateTime));
        return PageResult.of(pg.getCurrent(), pg.getSize(), pg.getTotal(),
                pg.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
    }

    @Override
    public PageResult<AnnouncementVO> publicList(Integer page, Integer size) {
        Page<SystemAnnouncement> pg = page(new Page<>(page, size),
                new LambdaQueryWrapper<SystemAnnouncement>()
                        .eq(SystemAnnouncement::getStatus, 1)
                        .orderByDesc(SystemAnnouncement::getIsTop)
                        .orderByDesc(SystemAnnouncement::getPublishedAt));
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
