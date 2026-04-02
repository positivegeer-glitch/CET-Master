package com.cet.controller.admin;

import com.cet.dto.ApiResponse;
import com.cet.dto.CreateAnnouncementRequest;
import com.cet.entity.Announcement;
import com.cet.service.AnnouncementService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/announcements")
public class AdminAnnouncementController {

    private final AnnouncementService announcementService;

    public AdminAnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @PostMapping
    public ApiResponse<Announcement> create(@Valid @RequestBody CreateAnnouncementRequest req) {
        return ApiResponse.ok(announcementService.create(req));
    }

    @GetMapping
    public ApiResponse<List<Announcement>> list() {
        return ApiResponse.ok(announcementService.listAll());
    }
}
