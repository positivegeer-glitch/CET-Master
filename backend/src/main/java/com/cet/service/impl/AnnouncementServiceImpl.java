package com.cet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.dto.CreateAnnouncementRequest;
import com.cet.entity.Announcement;
import com.cet.entity.AnnouncementRead;
import com.cet.exception.BizException;
import com.cet.mapper.AnnouncementMapper;
import com.cet.mapper.AnnouncementReadMapper;
import com.cet.service.AnnouncementService;
import com.cet.util.SecurityUtil;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementMapper announcementMapper;
    private final AnnouncementReadMapper readMapper;

    public AnnouncementServiceImpl(AnnouncementMapper announcementMapper, AnnouncementReadMapper readMapper) {
        this.announcementMapper = announcementMapper;
        this.readMapper = readMapper;
    }

    @Override
    public Announcement create(CreateAnnouncementRequest req) {
        Announcement a = new Announcement();
        a.setTitle(req.getTitle());
        a.setContentHtml(req.getContentHtml());
        a.setStatus(req.getStatus() == null ? "PUBLISHED" : req.getStatus());
        a.setCreatedBy(SecurityUtil.currentUserId());
        announcementMapper.insert(a);
        return a;
    }

    @Override
    public List<Announcement> listAll() {
        return announcementMapper.selectList(new LambdaQueryWrapper<Announcement>()
                .orderByDesc(Announcement::getId));
    }

    @Override
    public List<Announcement> listForUser(boolean onlyUnread) {
        Long uid = SecurityUtil.currentUserId();
        List<Announcement> all = announcementMapper.selectList(new LambdaQueryWrapper<Announcement>()
                .eq(Announcement::getStatus, "PUBLISHED")
                .orderByDesc(Announcement::getCreatedAt));
        if (!onlyUnread) return all;

        List<AnnouncementRead> reads = readMapper.selectList(new LambdaQueryWrapper<AnnouncementRead>()
                .eq(AnnouncementRead::getUserId, uid));
        if (reads.isEmpty()) return all;

        List<Long> readIds = reads.stream().map(AnnouncementRead::getAnnouncementId).toList();
        return all.stream().filter(a -> !readIds.contains(a.getId())).toList();
    }

    @Override
    public long unreadCount() {
        return listForUser(true).size();
    }

    @Override
    public void markRead(Long announcementId) {
        Long uid = SecurityUtil.currentUserId();
        Announcement a = announcementMapper.selectById(announcementId);
        if (a == null) throw BizException.notFound("公告不存在");
        AnnouncementRead r = new AnnouncementRead();
        r.setUserId(uid);
        r.setAnnouncementId(announcementId);
        try {
            readMapper.insert(r);
        } catch (Exception ignored) {
            // unique constraint -> already read
        }
    }
}
