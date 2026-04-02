package com.cet.controller.admin;

import com.cet.dto.ApiResponse;
import com.cet.dto.CreateAudioPackRequest;
import com.cet.entity.AudioPack;
import com.cet.entity.AudioResource;
import com.cet.service.AudioService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin/audio-packs")
public class AdminAudioController {

    private final AudioService audioService;

    public AdminAudioController(AudioService audioService) {
        this.audioService = audioService;
    }

    @PostMapping
    public ApiResponse<AudioPack> create(@Valid @RequestBody CreateAudioPackRequest req) {
        return ApiResponse.ok(audioService.createPack(req));
    }

    @GetMapping
    public ApiResponse<List<AudioPack>> list() {
        return ApiResponse.ok(audioService.listPacks());
    }

    @GetMapping("/{packId}/resources")
    public ApiResponse<List<AudioResource>> listResources(@PathVariable Long packId) {
        return ApiResponse.ok(audioService.listResources(packId));
    }

    @PostMapping("/{packId}/upload")
    public ApiResponse<Void> upload(@PathVariable Long packId,
                                   @RequestParam("files") MultipartFile[] files) {
        audioService.upload(packId, files);
        return ApiResponse.ok();
    }

    @DeleteMapping("/{packId}")
    public ApiResponse<Void> deletePack(@PathVariable Long packId) {
        audioService.deletePack(packId);
        return ApiResponse.ok();
    }

    @DeleteMapping("/resources/{resourceId}")
    public ApiResponse<Void> deleteResource(@PathVariable Long resourceId) {
        audioService.deleteResource(resourceId);
        return ApiResponse.ok();
    }
}
