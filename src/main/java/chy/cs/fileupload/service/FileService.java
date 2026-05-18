package chy.cs.fileupload.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import chy.cs.fileupload.entity.FileInfo;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    FileInfo upload(MultipartFile file);

    void delete(Long id);

    Page<FileInfo> page(int current, int size);

    void download(Long id, HttpServletResponse response);
}