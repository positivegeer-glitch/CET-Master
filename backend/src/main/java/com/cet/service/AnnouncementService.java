package com.cet.service;

import com.cet.dto.CreateAnnouncementRequest;
import com.cet.entity.Announcement;

import java.util.List;

public interface AnnouncementService {
    Announcement create(CreateAnnouncementRequest req);
    List<Announcement> listAll();
    List<Announcement> listForUser(boolean onlyUnread);
    long unreadCount();
    void markRead(Long announcementId);
}
