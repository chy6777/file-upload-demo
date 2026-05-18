package chy.cs.fileupload.service;


import chy.cs.fileupload.entity.FileInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ChunkUploadService {

    /** 初始化上传，检查哪些分片已上传（秒传检测） */
    List<Integer> initUpload(String fileMd5, String fileName, int totalChunks);

    /** 上传单个分片 */
    void uploadChunk(MultipartFile file, String fileMd5, int chunkIndex);

    /** 合并所有分片，返回完整文件信息 */
    FileInfo mergeChunks(String fileMd5, String fileName, String contentType);
}