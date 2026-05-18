package chy.cs.fileupload.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import chy.cs.fileupload.entity.ChunkInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface FileChunkMapper extends BaseMapper<ChunkInfo> {

    /** 根据文件MD5查询已上传的分片索引 */
    @Select("SELECT chunk_index FROM file_chunk WHERE file_md5 = #{fileMd5} AND is_uploaded = 1")
    List<Integer> findUploadedChunks(@Param("fileMd5") String fileMd5);

    /** 根据文件MD5和分片索引查询分片 */
    @Select("SELECT * FROM file_chunk WHERE file_md5 = #{fileMd5} AND chunk_index = #{chunkIndex}")
    ChunkInfo findByMd5AndIndex(@Param("fileMd5") String fileMd5, @Param("chunkIndex") Integer chunkIndex);
}