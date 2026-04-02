package com.cet.controller.student;

import com.cet.dto.ApiResponse;
import com.cet.entity.Announcement;
import com.cet.service.AnnouncementService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student/announcements")
public class StudentAnnouncementController {

    private final AnnouncementService announcementService;

    public StudentAnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping
    public ApiResponse<List<Announcement>> list(@RequestParam(value = "onlyUnread", required = false) Integer onlyUnread) {
        boolean unread = onlyUnread != null && onlyUnread == 1;
        return ApiResponse.ok(announcementService.listForUser(unread));
    }

    @GetMapping("/unread-count")
    public ApiResponse<Map<String, Long>> unreadCount() {
        return ApiResponse.ok(Map.of("count", announcementService.unreadCount()));
    }

    @PostMapping("/{id}/read")
    public ApiResponse<Void> markRead(@PathVariable("id") Long id) {
        announcementService.markRead(id);
        return ApiResponse.ok();
    }
}
