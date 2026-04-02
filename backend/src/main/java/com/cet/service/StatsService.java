package com.cet.service;

import com.cet.dto.StatsRadar;
import com.cet.dto.StatsTrendPoint;

import java.util.List;

public interface StatsService {
    List<StatsTrendPoint> scoreTrend(int limit);
    StatsRadar radar(int recentAttempts);
    StatsRadar radarByAttempt(Long attemptId);
}
