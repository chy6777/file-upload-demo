package chy.cs.fileupload.service.impl;


import chy.cs.fileupload.entity.ChunkInfo;
import chy.cs.fileupload.entity.FileInfo;
import chy.cs.fileupload.mapper.FileChunkMapper;
import chy.cs.fileupload.mapper.FileInfoMapper;
import chy.cs.fileupload.service.ChunkUploadService;
import chy.cs.fileupload.util.MinioUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChunkUploadServiceImpl implements ChunkUploadService {

    private final FileChunkMapper fileChunkMapper;
    private final FileInfoMapper fileInfoMapper;
    private final MinioUtil minioUtil;

    @Override
    public List<Integer> initUpload(String fileMd5, String fileName, int totalChunks) {
        // 1. 检查文件是否已完整上传过（通过 file_info 表查完整文件）
        FileInfo existFile = fileInfoMapper.selectOne(
                new LambdaQueryWrapper<FileInfo>().eq(FileInfo::getFilePath, fileMd5)
        );

        // 2. 查询已上传的分片
        List<Integer> uploadedChunks = fileChunkMapper.findUploadedChunks(fileMd5);

        log.info("文件 {} 初始化上传，总分片: {}，已上传: {}，秒传: {}",
                fileName, totalChunks, uploadedChunks.size(), existFile != null);

        return uploadedChunks;
    }

    @Override
    @Transactional
    public void uploadChunk(MultipartFile file, String fileMd5, int chunkIndex) {
        // 1. 构建分片路径
        String chunkPath = minioUtil.createChunkPath(fileMd5, chunkIndex);

        // 2. 上传分片到 MinIO
        try {
            minioUtil.uploadChunk(file.getBytes(), chunkPath, file.getSize());
        } catch (IOException e) {
            throw new RuntimeException("读取分片数据失败", e);
        }

        // 3. 保存分片信息到数据库
        ChunkInfo chunkInfo = fileChunkMapper.findByMd5AndIndex(fileMd5, chunkIndex);
        if (chunkInfo == null) {
            chunkInfo = new ChunkInfo();
            chunkInfo.setFileMd5(fileMd5);
            chunkInfo.setChunkIndex(chunkIndex);
            chunkInfo.setChunkPath(chunkPath);
            chunkInfo.setChunkSize(file.getSize());
            chunkInfo.setIsUploaded(1);
            fileChunkMapper.insert(chunkInfo);
        } else {
            chunkInfo.setChunkPath(chunkPath);
            chunkInfo.setChunkSize(file.getSize());
            chunkInfo.setIsUploaded(1);
            fileChunkMapper.updateById(chunkInfo);
        }

        log.debug("分片上传成功: fileMd5={}, index={}", fileMd5, chunkIndex);
    }

    @Override
    @Transactional
    public FileInfo mergeChunks(String fileMd5, String fileName, String contentType) {
        // 1. 查询所有已上传的分片
        List<ChunkInfo> chunks = fileChunkMapper.selectList(
                new LambdaQueryWrapper<ChunkInfo>()
                        .eq(ChunkInfo::getFileMd5, fileMd5)
                        .eq(ChunkInfo::getIsUploaded, 1)
                        .orderByAsc(ChunkInfo::getChunkIndex)
        );

        if (chunks.isEmpty()) {
            throw new RuntimeException("没有找到已上传的分片");
        }

        // 2. 获取所有分片路径
        List<String> chunkPaths = chunks.stream()
                .map(ChunkInfo::getChunkPath)
                .collect(Collectors.toList());

        // 3. 生成最终文件路径
        String targetPath = minioUtil.createNewFileName(fileName);

        // 4. 合并分片
        minioUtil.composeFile(chunkPaths, targetPath);

        // 5. 获取访问URL
        String fileUrl = minioUtil.getFileUrl(targetPath);

        // 6. 计算总大小
        long totalSize = chunks.stream().mapToLong(ChunkInfo::getChunkSize).sum();

        // 7. 保存文件信息
        FileInfo fileInfo = new FileInfo();
        fileInfo.setOriginalName(fileName);
        fileInfo.setFilePath(targetPath);
        fileInfo.setFileUrl(fileUrl);
        fileInfo.setFileSize(totalSize);
        fileInfo.setContentType(contentType);
        fileInfoMapper.insert(fileInfo);

        // 8. 清理分片
        fileChunkMapper.delete(
                new LambdaQueryWrapper<ChunkInfo>().eq(ChunkInfo::getFileMd5, fileMd5)
        );
        minioUtil.removeFiles(chunkPaths);

        log.info("文件合并成功: {}, 总分片: {}", fileName, chunks.size());
        return fileInfo;
    }
}