# 文件上传演示系统

基于 Spring Boot 的分片文件上传系统，支持大文件上传、断点续传和文件管理。

## 技术栈

- **后端框架**: Spring Boot 3.2.5
- **数据库**: MySQL 8.0+
- **ORM框架**: MyBatis-Plus 3.5.6
- **对象存储**: MinIO 8.5.7
- **模板引擎**: Thymeleaf
- **工具库**: Hutool 5.8.28, Lombok
- **Java版本**: JDK 17

## 核心功能

- 分片上传：支持大文件分片上传
- 断点续传：支持上传中断后继续上传
- 文件管理：文件信息的增删改查
- MD5校验：确保文件完整性
- Web Worker：前端使用 Web Worker 进行 MD5 计算，不阻塞主线程

## 项目结构

```
file-upload-demo/
├── src/main/java/chy/cs/fileupload/
│   ├── config/          # 配置类
│   │   └── MinioConfig.java
│   ├── controller/      # 控制器
│   │   ├── ChunkUploadController.java
│   │   ├── FileController.java
│   │   └── PageController.java
│   ├── entity/          # 实体类
│   │   ├── ChunkInfo.java
│   │   └── FileInfo.java
│   ├── mapper/          # 数据访问层
│   │   ├── FileChunkMapper.java
│   │   └── FileInfoMapper.java
│   ├── service/         # 服务层
│   │   ├── ChunkUploadService.java
│   │   ├── FileService.java
│   │   └── impl/
│   ├── util/            # 工具类
│   │   └── MinioUtil.java
│   └── FileUploadApplication.java
├── src/main/resources/
│   ├── static/
│   │   └── md5-worker.js
│   ├── templates/
│   │   └── index.html
│   └── application.yml
├── tool.py              # 测试文件生成工具
└── pom.xml
```

## 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- MinIO Server

## 快速开始

### 1. 配置数据库

在 `application.yml` 中配置数据库连接：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/file_upload_db
    username: root
    password: root
```

### 2. 配置 MinIO

在 `application.yml` 中配置 MinIO 连接：

```yaml
minio:
  endpoint: http://localhost:9000
  access-key: admin
  secret-key: 'P@ssw0rd'
  bucket-name: blog-images
```

### 3. 启动 MinIO

使用 Docker 启动 MinIO：

```bash
docker run -d \
  -p 9000:9000 \
  -p 9001:9001 \
  --name minio \
  -e "MINIO_ROOT_USER=admin" \
  -e "MINIO_ROOT_PASSWORD=P@ssw0rd" \
  minio/minio server /data --console-address ":9001"
```

### 4. 运行项目

```bash
mvn clean package
mvn spring-boot:run
```

### 5. 访问应用

打开浏览器访问：`http://localhost:8080`

## 测试文件生成

项目提供了测试文件生成工具 `tool.py`，可以生成指定大小的测试文件：

```bash
python tool.py
```

默认生成 80MB 的测试文件 `80MB_test.txt`。

## API 接口

### 文件上传

- `POST /api/file/chunk` - 上传文件分片
- `POST /api/file/merge` - 合并文件分片
- `GET /api/file/check/{md5}` - 检查文件是否存在

### 文件管理

- `GET /api/files` - 获取文件列表
- `DELETE /api/file/{id}` - 删除文件

## 配置说明

### 文件上传限制

在 `application.yml` 中配置文件上传大小限制：

```yaml
spring:
  servlet:
    multipart:
      max-file-size: 500MB
      max-request-size: 500MB
```

## 注意事项

1. 确保 MinIO 服务已启动并正确配置
2. 确保 MySQL 数据库已创建并可连接
3. 首次运行会自动创建数据库表
4. 建议在生产环境中修改默认的数据库密码和 MinIO 凭证

## 许可证

MIT License