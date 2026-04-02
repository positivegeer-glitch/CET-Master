package com.cet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.dto.CreateAudioPackRequest;
import com.cet.entity.*;
import com.cet.exception.BizException;
import com.cet.mapper.*;
import com.cet.service.AudioService;
import com.cet.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.*;
import java.util.List;

@Service
public class AudioServiceImpl implements AudioService {

    private final AudioPackMapper packMapper;
    private final AudioResourceMapper resMapper;
    private final PaperMapper paperMapper;
    private final PaperQuestionMapper paperQuestionMapper;
    private final AttemptMapper attemptMapper;
    private final AttemptAnswerMapper attemptAnswerMapper;

    @Value("${app.file.upload-dir}")
    private String uploadDir;

    public AudioServiceImpl(AudioPackMapper packMapper,
                            AudioResourceMapper resMapper,
                            PaperMapper paperMapper,
                            PaperQuestionMapper paperQuestionMapper,
                            AttemptMapper attemptMapper,
                            AttemptAnswerMapper attemptAnswerMapper) {
        this.packMapper = packMapper;
        this.resMapper = resMapper;
        this.paperMapper = paperMapper;
        this.paperQuestionMapper = paperQuestionMapper;
        this.attemptMapper = attemptMapper;
        this.attemptAnswerMapper = attemptAnswerMapper;
    }

    @Override
    public AudioPack createPack(CreateAudioPackRequest req) {
        AudioPack p = new AudioPack();
        p.setName(req.getName());
        p.setLevel(req.getLevel());
        p.setCreatedBy(SecurityUtil.currentUserId());
        packMapper.insert(p);
        return p;
    }

    @Override
    public List<AudioPack> listPacks() {
        return packMapper.selectList(new LambdaQueryWrapper<AudioPack>()
                .orderByDesc(AudioPack::getId));
    }

    @Override
    public List<AudioResource> listResources(Long packId) {
        return resMapper.selectList(new LambdaQueryWrapper<AudioResource>()
                .eq(AudioResource::getPackId, packId)
                .orderByAsc(AudioResource::getAudioCode));
    }

    @Override
    public void upload(Long packId, MultipartFile[] files) {
        AudioPack pack = packMapper.selectById(packId);
        if (pack == null) throw BizException.notFound("音频包不存在: " + packId);
        if (files == null || files.length == 0) throw BizException.badRequest("请选择音频文件");

        try {
            Path base = Paths.get(StringUtils.hasText(uploadDir) ? uploadDir : "./uploads")
                    .toAbsolutePath().normalize()
                    .resolve("audio")
                    .resolve(String.valueOf(packId));
            Files.createDirectories(base);

            for (MultipartFile f : files) {
                String original = f.getOriginalFilename();
                if (!StringUtils.hasText(original)) continue;

                String filename = original.replaceAll("[\\/]+", "_");
                Path target = base.resolve(filename);
                f.transferTo(target.toFile());

                String audioCode = filename;
                int dot = filename.lastIndexOf('.');
                if (dot > 0) audioCode = filename.substring(0, dot);

                // Store path as /uploads/audio/{packId}/{filename} for frontend
                String webPath = "/uploads/audio/" + packId + "/" + filename;

                AudioResource existing = resMapper.selectOne(new LambdaQueryWrapper<AudioResource>()
                        .eq(AudioResource::getPackId, packId)
                        .eq(AudioResource::getAudioCode, audioCode));
                if (existing == null) {
                    AudioResource r = new AudioResource();
                    r.setPackId(packId);
                    r.setAudioCode(audioCode);
                    r.setFilePath(webPath);
                    r.setDurationSec(null);
                    resMapper.insert(r);
                } else {
                    existing.setFilePath(webPath);
                    resMapper.updateById(existing);
                }
            }
        } catch (Exception e) {
            throw BizException.badRequest("上传失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteResource(Long resourceId) {
        AudioResource r = resMapper.selectById(resourceId);
        if (r == null) return;

        // best-effort delete physical file
        try {
            Path base = Paths.get(StringUtils.hasText(uploadDir) ? uploadDir : "./uploads")
                    .toAbsolutePath().normalize()
                    .resolve("audio")
                    .resolve(String.valueOf(r.getPackId()));
            // file_path like /uploads/audio/{packId}/{filename}
            String fp = r.getFilePath();
            if (StringUtils.hasText(fp)) {
                String filename = fp.substring(fp.lastIndexOf('/') + 1);
                Files.deleteIfExists(base.resolve(filename));
            }
        } catch (Exception ignore) {
        }

        resMapper.deleteById(resourceId);
    }

    @Override
    public void deletePack(Long packId) {
        AudioPack pack = packMapper.selectById(packId);
        if (pack == null) return;

        // delete related papers (those bound to this audio pack)
        List<Paper> papers = paperMapper.selectList(new LambdaQueryWrapper<Paper>()
                .eq(Paper::getAudioPackId, packId));
        List<Long> pids = papers.stream().map(Paper::getId).toList();
        if (!pids.isEmpty()) {
            paperQuestionMapper.delete(new LambdaQueryWrapper<PaperQuestion>().in(PaperQuestion::getPaperId, pids));
            List<Attempt> attempts = attemptMapper.selectList(new LambdaQueryWrapper<Attempt>().in(Attempt::getPaperId, pids));
            List<Long> aids = attempts.stream().map(Attempt::getId).toList();
            if (!aids.isEmpty()) {
                attemptAnswerMapper.delete(new LambdaQueryWrapper<AttemptAnswer>().in(AttemptAnswer::getAttemptId, aids));
                attemptMapper.delete(new LambdaQueryWrapper<Attempt>().in(Attempt::getId, aids));
            }
            paperMapper.delete(new LambdaQueryWrapper<Paper>().in(Paper::getId, pids));
        }

        // delete audio resources
        resMapper.delete(new LambdaQueryWrapper<AudioResource>().eq(AudioResource::getPackId, packId));

        // best-effort delete directory
        try {
            Path base = Paths.get(StringUtils.hasText(uploadDir) ? uploadDir : "./uploads")
                    .toAbsolutePath().normalize()
                    .resolve("audio")
                    .resolve(String.valueOf(packId));
            if (Files.exists(base)) {
                try (var stream = Files.list(base)) {
                    stream.forEach(p -> {
                        try { Files.deleteIfExists(p); } catch (Exception ignore) {}
                    });
                }
                Files.deleteIfExists(base);
            }
        } catch (Exception ignore) {
        }

        packMapper.deleteById(packId);
    }
}
