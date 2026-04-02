package com.cet.controller.student;

import com.cet.dto.ApiResponse;
import com.cet.dto.StatsRadar;
import com.cet.dto.StatsTrendPoint;
import com.cet.service.StatsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student/stats")
public class StudentStatsController {

    private final StatsService statsService;

    public StudentStatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/trend")
    public ApiResponse<List<StatsTrendPoint>> trend(@RequestParam(value = "limit", required = false) Integer limit) {
        int lim = limit == null ? 10 : limit;
        return ApiResponse.ok(statsService.scoreTrend(lim));
    }

    @GetMapping("/radar")
    public ApiResponse<StatsRadar> radar(@RequestParam(value = "n", required = false) Integer n) {
        int recent = n == null ? 5 : n;
        return ApiResponse.ok(statsService.radar(recent));
    }

    @GetMapping("/radar-by-attempt")
    public ApiResponse<StatsRadar> radarByAttempt(@RequestParam("attemptId") Long attemptId) {
        return ApiResponse.ok(statsService.radarByAttempt(attemptId));
    }
}
