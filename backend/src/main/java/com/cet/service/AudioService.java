package com.cet.service;

import com.cet.dto.CreateAudioPackRequest;
import com.cet.entity.AudioPack;
import com.cet.entity.AudioResource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AudioService {
    AudioPack createPack(CreateAudioPackRequest req);

    List<AudioPack> listPacks();

    List<AudioResource> listResources(Long packId);

    void upload(Long packId, MultipartFile[] files);

    /** 删除音频包（含资源及其绑定的试卷/作答数据） */
    void deletePack(Long packId);

    /** 删除单个音频文件资源 */
    void deleteResource(Long resourceId);
}
