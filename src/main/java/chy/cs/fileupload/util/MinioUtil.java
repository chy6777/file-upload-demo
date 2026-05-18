package chy.cs.fileupload.util;

import chy.cs.fileupload.config.MinioConfig;
import cn.hutool.core.util.StrUtil;
import io.minio.*;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;


@Slf4j
@Component
@RequiredArgsConstructor
public class MinioUtil {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    /**
     * 上传文件到 MinIO
     */
    public String uploadFile(MultipartFile file, String objectPath) {
        try {
            PutObjectArgs args = PutObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectPath)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build();
            minioClient.putObject(args);
            log.debug("文件上传成功: {}", objectPath);
            return objectPath;
        } catch (Exception e) {
            throw new RuntimeException("文件上传到MinIO失败", e);
        }
    }

    /**
     * 上传分片到 MinIO
     */
    public void uploadChunk(byte[] chunkData, String chunkPath, long chunkSize) {
        try {
            PutObjectArgs args = PutObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(chunkPath)
                    .stream(new java.io.ByteArrayInputStream(chunkData), chunkSize, -1)
                    .build();
            minioClient.putObject(args);
        } catch (Exception e) {
            throw new RuntimeException("分片上传失败", e);
        }
    }

    /**
     * 合并分片文件（MinIO 原生方式）
     */
    public String composeFile(List<String> chunkPaths, String targetPath) {
        try {
            List<ComposeSource> sources = new ArrayList<>();
            // MinIO compose 单次最多合并32个分片，需要多次操作
            // 这里简化处理，实际项目中需要分批合并
            for (String chunkPath : chunkPaths) {
                sources.add(
                        ComposeSource.builder()
                                .bucket(minioConfig.getBucketName())
                                .object(chunkPath)
                                .build()
                );
            }

            ComposeObjectArgs args = ComposeObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(targetPath)
                    .sources(sources)
                    .build();

            minioClient.composeObject(args);
            log.debug("文件合并成功: {}", targetPath);
            return targetPath;
        } catch (Exception e) {
            throw new RuntimeException("文件合并失败", e);
        }
    }

    /**
     * 删除文件
     */
    public void removeFile(String objectPath) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectPath)
                            .build()
            );
            log.debug("文件删除成功: {}", objectPath);
        } catch (Exception e) {
            throw new RuntimeException("从MinIO删除文件失败", e);
        }
    }

    /**
     * 批量删除文件
     */
    public void removeFiles(List<String> objectPaths) {
        for (String path : objectPaths) {
            removeFile(path);
        }
    }

    /**
     * 获取文件访问URL（有效期7天）
     */
    public String getFileUrl(String objectPath) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectPath)
                            .method(Method.GET)
                            .expiry(7, TimeUnit.DAYS)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("获取文件URL失败", e);
        }
    }

    /**
     * 下载文件（获取文件流）
     */
    public InputStream downloadFile(String objectPath) {
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectPath)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("下载文件失败", e);
        }
    }

    /**
     * 获取文件信息
     */
    public StatObjectResponse getFileInfo(String objectPath) {
        try {
            return minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectPath)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("获取文件信息失败", e);
        }
    }

    /**
     * 生成新文件名
     */
    public String createNewFileName(String originalFilename) {
        String suffix = StrUtil.subAfter(originalFilename, ".", true);
        String name = UUID.randomUUID().toString().replace("-", "");
        int hash = name.hashCode();
        int d1 = hash & 0xF;
        int d2 = (hash >> 4) & 0xF;
        return StrUtil.format("blogs/{}/{}/{}.{}", d1, d2, name, suffix);
    }

    /**
     * 生成分片路径
     */
    public String createChunkPath(String fileMd5, int chunkIndex) {
        return StrUtil.format("chunks/{}/{}/{}", fileMd5.substring(0, 2), fileMd5, chunkIndex);
    }
}