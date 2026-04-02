package com.cet.controller.student;

import com.cet.dto.*;
import com.cet.service.PaperService;
import com.cet.service.WrongPaperService;
import com.cet.service.WrongService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student/wrong-paper")
public class StudentWrongPaperController {

    private final WrongPaperService wrongPaperService;
    private final WrongService wrongService;
    private final PaperService paperService;

    public StudentWrongPaperController(WrongPaperService wrongPaperService, WrongService wrongService, PaperService paperService) {
        this.wrongPaperService = wrongPaperService;
        this.wrongService = wrongService;
        this.paperService = paperService;
    }

    @PostMapping("/generate")
    public ApiResponse<Map<String, Long>> generate(@Valid @RequestBody GenerateWrongPaperRequest req) {
        Long paperId = wrongPaperService.generateForCurrentUser(req.getBasePaperId(), req.getName(), req.getSelectedTypes());
        return ApiResponse.ok(Map.of("paperId", paperId));
    }

    @GetMapping("/wrongs")
    public ApiResponse<List<WrongItem>> listWrongs() {
        return ApiResponse.ok(wrongService.listForCurrentUser());
    }

    @PostMapping("/wrongs/batch-delete")
    public ApiResponse<Void> batchDelete(@Valid @RequestBody BatchIdsRequest req) {
        wrongService.deleteForCurrentUser(req.getIds());
        return ApiResponse.ok();
    }

    @DeleteMapping("/papers/{paperId}")
    public ApiResponse<Void> deleteWrongPaper(@PathVariable Long paperId) {
        paperService.deleteWrongPaperForCurrentUser(paperId);
        return ApiResponse.ok();
    }
}
