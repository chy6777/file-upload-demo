package chy.cs.fileupload.service.impl;


import chy.cs.fileupload.entity.FileInfo;
import chy.cs.fileupload.mapper.FileInfoMapper;
import chy.cs.fileupload.service.FileService;
import chy.cs.fileupload.util.MinioUtil;
import cn.hutool.core.io.IoUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final FileInfoMapper fileInfoMapper;
    private final MinioUtil minioUtil;

    @Override
    public FileInfo upload(MultipartFile file) {
        // 生成MinIO文件路径
        String fileName = minioUtil.createNewFileName(file.getOriginalFilename());

        // 上传到MinIO
        minioUtil.uploadFile(file, fileName);

        // 获取访问URL
        String fileUrl = minioUtil.getFileUrl(fileName);

        // 保存到数据库
        FileInfo fileInfo = new FileInfo();
        fileInfo.setOriginalName(file.getOriginalFilename());
        fileInfo.setFilePath(fileName);
        fileInfo.setFileUrl(fileUrl);
        fileInfo.setFileSize(file.getSize());
        fileInfo.setContentType(file.getContentType());

        fileInfoMapper.insert(fileInfo);

        return fileInfo;
    }

    @Override
    public void delete(Long id) {
        FileInfo fileInfo = fileInfoMapper.selectById(id);
        if (fileInfo != null) {
            // 删除MinIO中的文件
            minioUtil.removeFile(fileInfo.getFilePath());
            // 删除数据库记录（逻辑删除）
            fileInfoMapper.deleteById(id);
        }
    }

    @Override
    public Page<FileInfo> page(int current, int size) {
        LambdaQueryWrapper<FileInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(FileInfo::getCreateTime);
        return fileInfoMapper.selectPage(new Page<>(current, size), wrapper);
    }

    @Override
    public void download(Long id, HttpServletResponse response) {
        FileInfo fileInfo = fileInfoMapper.selectById(id);
        if (fileInfo == null) {
            throw new RuntimeException("文件不存在");
        }

        try (InputStream inputStream = minioUtil.downloadFile(fileInfo.getFilePath())) {
            // 设置响应头
            response.setContentType("application/octet-stream");
            response.setCharacterEncoding("UTF-8");

            // 处理中文文件名
            String encodedFileName = URLEncoder.encode(fileInfo.getOriginalName(), String.valueOf(StandardCharsets.UTF_8))
                    .replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"" + encodedFileName + "\"; filename*=UTF-8''" + encodedFileName);

            // 写入响应流
            IoUtil.copy(inputStream, response.getOutputStream());
            response.flushBuffer();
        } catch (Exception e) {
            throw new RuntimeException("文件下载失败", e);
        }
    }
}