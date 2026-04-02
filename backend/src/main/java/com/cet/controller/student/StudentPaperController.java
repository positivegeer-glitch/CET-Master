package com.cet.controller.student;

import com.cet.dto.ApiResponse;
import com.cet.dto.PaperListItem;
import com.cet.service.PaperService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student/papers")
public class StudentPaperController {

    private final PaperService paperService;

    public StudentPaperController(PaperService paperService) {
        this.paperService = paperService;
    }

    @GetMapping
    public ApiResponse<List<PaperListItem>> list(@RequestParam(value = "type", required = false) String type) {
        return ApiResponse.ok(paperService.listForStudent(type));
    }
}
