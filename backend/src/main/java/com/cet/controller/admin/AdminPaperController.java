package com.cet.controller.admin;

import com.cet.dto.ApiResponse;
import com.cet.dto.BindPaperRequest;
import com.cet.dto.PaperListItem;
import com.cet.entity.Paper;
import com.cet.service.PaperService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/papers")
public class AdminPaperController {

    private final PaperService paperService;

    public AdminPaperController(PaperService paperService) {
        this.paperService = paperService;
    }

    @PostMapping("/bind")
    public ApiResponse<Paper> bind(@Valid @RequestBody BindPaperRequest req) {
        return ApiResponse.ok(paperService.bindAndCreate(req));
    }

    @GetMapping
    public ApiResponse<List<PaperListItem>> list() {
        return ApiResponse.ok(paperService.listAll());
    }
}
