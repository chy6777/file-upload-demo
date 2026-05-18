package chy.cs.fileupload.controller;

import chy.cs.fileupload.entity.FileInfo;
import chy.cs.fileupload.service.ChunkUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chunk")
@RequiredArgsConstructor
public class ChunkUploadController {

    private final ChunkUploadService chunkUploadService;

    /**
     * 初始化上传（检查已上传分片，实现秒传）
     */
    @PostMapping("/init")
    public Map<String, Object> initUpload(@RequestBody Map<String, Object> params) {
        String fileMd5 = (String) params.get("fileMd5");
        String fileName = (String) params.get("fileName");
        int totalChunks = (int) params.get("totalChunks");

        List<Integer> uploadedChunks = chunkUploadService.initUpload(fileMd5, fileName, totalChunks);

        return Map.of(
                "code", 200,
                "uploadedChunks", uploadedChunks,
                "needUpload", totalChunks - uploadedChunks.size()
        );
    }

    /**
     * 上传单个分片
     */
    @PostMapping("/upload")
    public Map<String, Object> uploadChunk(
            @RequestParam("file") MultipartFile file,
            @RequestParam("fileMd5") String fileMd5,
            @RequestParam("chunkIndex") int chunkIndex) {

        chunkUploadService.uploadChunk(file, fileMd5, chunkIndex);

        return Map.of("code", 200, "message", "分片上传成功");
    }

    /**
     * 合并分片
     */
    @PostMapping("/merge")
    public FileInfo mergeChunks(@RequestBody Map<String, Object> params) {
        String fileMd5 = (String) params.get("fileMd5");
        String fileName = (String) params.get("fileName");
        String contentType = (String) params.getOrDefault("contentType", "application/octet-stream");

        return chunkUploadService.mergeChunks(fileMd5, fileName, contentType);
    }
}