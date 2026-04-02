package com.cet.controller.admin;

import com.cet.dto.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportController {

    @GetMapping
    public ApiResponse<Void> disabled() {
        return ApiResponse.ok();
    }
}
