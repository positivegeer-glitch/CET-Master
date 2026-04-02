package com.cet.controller.student;

import com.cet.dto.*;
import com.cet.service.AttemptService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/student/attempts")
public class StudentAttemptController {

    private final AttemptService attemptService;

    public StudentAttemptController(AttemptService attemptService) {
        this.attemptService = attemptService;
    }

    @PostMapping("/start")
    public ApiResponse<Map<String, Long>> start(@Valid @RequestBody StartAttemptRequest req) {
        Long id = attemptService.start(req);
        return ApiResponse.ok(Map.of("attemptId", id));
    }

    @GetMapping("/{attemptId}/detail")
    public ApiResponse<AttemptDetailResponse> detail(@PathVariable Long attemptId) {
        return ApiResponse.ok(attemptService.detail(attemptId));
    }

    @PutMapping("/{attemptId}/answer")
    public ApiResponse<Void> saveAnswer(@PathVariable Long attemptId,
                                       @Valid @RequestBody SaveAnswerRequest req) {
        attemptService.saveAnswer(attemptId, req);
        return ApiResponse.ok();
    }

    @PostMapping("/{attemptId}/submit")
    public ApiResponse<SubmitResponse> submit(@PathVariable Long attemptId) {
        return ApiResponse.ok(attemptService.submit(attemptId));
    }

    @PostMapping("/{attemptId}/self-score")
    public ApiResponse<Void> selfScore(@PathVariable Long attemptId,
                                      @Valid @RequestBody SelfScoreRequest req) {
        attemptService.setSelfScore(attemptId, req.getSubjectiveScore());
        return ApiResponse.ok();
    }


    @PostMapping("/{attemptId}/reset")
    public ApiResponse<Void> reset(@PathVariable Long attemptId) {
        attemptService.resetPracticeAttempt(attemptId);
        return ApiResponse.ok();
    }

}
