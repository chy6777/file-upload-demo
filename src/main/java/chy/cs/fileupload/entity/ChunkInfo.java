package chy.cs.fileupload.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("file_chunk")
public class ChunkInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 文件唯一标识(MD5) */
    private String fileMd5;

    /** 分片索引 */
    private Integer chunkIndex;

    /** 分片MD5 */
    private String chunkMd5;

    /** 分片在MinIO中的路径 */
    private String chunkPath;

    /** 分片大小 */
    private Long chunkSize;

    /** 是否上传完成 */
    private Integer isUploaded;

    /** 创建时间 */
    private LocalDateTime createTime;
}

