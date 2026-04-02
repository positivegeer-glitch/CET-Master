package com.cet.service;

import com.cet.dto.AttemptReportItem;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

public interface ReportService {
    List<AttemptReportItem> list(String username, Long paperId);
    void export(String username, Long paperId, HttpServletResponse response);
}
