package com.cet.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.dto.AttemptReportItem;
import com.cet.entity.Attempt;
import com.cet.entity.Paper;
import com.cet.entity.SysUser;
import com.cet.mapper.AttemptMapper;
import com.cet.mapper.PaperMapper;
import com.cet.mapper.SysUserMapper;
import com.cet.service.ReportService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AttemptMapper attemptMapper;
    private final SysUserMapper userMapper;
    private final PaperMapper paperMapper;

    public ReportServiceImpl(AttemptMapper attemptMapper, SysUserMapper userMapper, PaperMapper paperMapper) {
        this.attemptMapper = attemptMapper;
        this.userMapper = userMapper;
        this.paperMapper = paperMapper;
    }

    @Override
    public List<AttemptReportItem> list(String username, Long paperId) {
        // filter by user
        Set<Long> userIds = null;
        if (StringUtils.hasText(username)) {
            List<SysUser> users = userMapper.selectList(new LambdaQueryWrapper<SysUser>()
                    .like(SysUser::getUsername, username));
            userIds = users.stream().map(SysUser::getId).collect(Collectors.toSet());
            if (userIds.isEmpty()) return List.of();
        }

        LambdaQueryWrapper<Attempt> w = new LambdaQueryWrapper<Attempt>()
                .orderByDesc(Attempt::getId);
        if (paperId != null) w.eq(Attempt::getPaperId, paperId);
        if (userIds != null) w.in(Attempt::getUserId, userIds);

        List<Attempt> attempts = attemptMapper.selectList(w);
        if (attempts.isEmpty()) return List.of();

        Set<Long> uids = attempts.stream().map(Attempt::getUserId).collect(Collectors.toSet());
        Set<Long> pids = attempts.stream().map(Attempt::getPaperId).collect(Collectors.toSet());
        Map<Long, SysUser> uMap = userMapper.selectBatchIds(uids).stream().collect(Collectors.toMap(SysUser::getId, u -> u));
        Map<Long, Paper> pMap = paperMapper.selectBatchIds(pids).stream().collect(Collectors.toMap(Paper::getId, p -> p));

        List<AttemptReportItem> items = new ArrayList<>();
        for (Attempt a : attempts) {
            AttemptReportItem i = new AttemptReportItem();
            i.setAttemptId(a.getId());
            SysUser u = uMap.get(a.getUserId());
            Paper p = pMap.get(a.getPaperId());
            i.setUsername(u == null ? "" : u.getUsername());
            i.setPaperName(p == null ? "" : p.getName());
            i.setMode(a.getMode());
            i.setStatus(a.getStatus());
            i.setTotalScore(a.getTotalScore() == null ? "0" : a.getTotalScore().toPlainString());
            i.setSubmittedAt(a.getSubmittedAt() == null ? "" : a.getSubmittedAt().format(DT));
            items.add(i);
        }
        return items;
    }

    @Override
    public void export(String username, Long paperId, HttpServletResponse response) {
        try {
            List<AttemptReportItem> data = list(username, paperId);

            String fileName = URLEncoder.encode("attempt_report.xlsx", StandardCharsets.UTF_8);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName);

            EasyExcel.write(response.getOutputStream(), AttemptReportItem.class)
                    .sheet("report")
                    .doWrite(data);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
