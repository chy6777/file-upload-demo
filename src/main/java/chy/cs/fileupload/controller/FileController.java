package chy.cs.fileupload.controller;

import chy.cs.fileupload.entity.FileInfo;
import chy.cs.fileupload.service.FileService;
import chy.cs.fileupload.util.MinioUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/file")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;
    private final MinioUtil minioUtil;

    /**
     * 上传文件
     */
    @PostMapping("/upload")
    public FileInfo upload(@RequestParam("file") MultipartFile file) {
        return fileService.upload(file);
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        fileService.delete(id);
        return "删除成功";
    }

    /**
     * 分页查询
     */
    @GetMapping("/page")
    public Page<FileInfo> page(@RequestParam(defaultValue = "1") int current,
                               @RequestParam(defaultValue = "10") int size) {
        return fileService.page(current, size);
    }

    /**
     * 下载文件
     */
    @GetMapping("/download/{id}")
    public void download(@PathVariable Long id, HttpServletResponse response) {
        fileService.download(id, response);
    }

    /**
     * 刷新URL
     */
    @PutMapping("/refresh/{id}")
    public FileInfo refreshUrl(@PathVariable Long id) {
        FileInfo fileInfo = fileService.page(1, 100).getRecords().stream()
                .filter(f -> f.getId().equals(id)).findFirst().orElse(null);
        if (fileInfo != null) {
            fileInfo.setFileUrl(minioUtil.getFileUrl(fileInfo.getFilePath()));
        }
        return fileInfo;
    }
}
