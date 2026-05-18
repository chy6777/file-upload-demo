package chy.cs.fileupload.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import chy.cs.fileupload.entity.FileInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FileInfoMapper extends BaseMapper<FileInfo> {
}