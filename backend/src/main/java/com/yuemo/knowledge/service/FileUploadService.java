package com.yuemo.knowledge.service;

import com.yuemo.knowledge.config.MinioConfig;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileUploadService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    /**
     * 上传图片文件
     *
     * @param file 上传的文件
     * @return 文件的访问 URL
     */
    public String uploadImage(MultipartFile file) {
        try {
            log.info("开始处理上传请求，文件名：{}, 大小：{}, 类型：{}", 
                file.getOriginalFilename(), file.getSize(), file.getContentType());
            
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                throw new IllegalArgumentException("文件名为空");
            }

            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new IllegalArgumentException("不支持的文件类型：" + contentType);
            }

            String fileExtension = getFileExtension(originalFilename);
            String objectName = generateObjectName(fileExtension, "images");

            log.info("准备上传到 MinIO: bucket={}, object={}, size={}", 
                minioConfig.getBucketName(), objectName, file.getSize());

            InputStream inputStream = file.getInputStream();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(contentType)
                    .build());

            inputStream.close();
            log.info("文件已上传到 MinIO");

            String fileUrl = getFileUrl(objectName);
            log.info("获取到文件 URL: {}", fileUrl);

            return fileUrl;

        } catch (IllegalArgumentException e) {
            log.error("参数验证失败", e);
            throw e;
        } catch (Exception e) {
            log.error("图片上传失败：{}", e.getMessage(), e);
            throw new RuntimeException("图片上传失败：" + e.getMessage(), e);
        }
    }

    /**
     * 上传视频文件
     *
     * @param file 上传的文件
     * @return 文件的访问 URL
     */
    public String uploadVideo(MultipartFile file) {
        try {
            log.info("开始处理上传请求，文件名：{}, 大小：{}, 类型：{}", 
                file.getOriginalFilename(), file.getSize(), file.getContentType());
            
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                throw new IllegalArgumentException("文件名为空");
            }

            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("video/")) {
                throw new IllegalArgumentException("不支持的文件类型：" + contentType);
            }

            String fileExtension = getFileExtension(originalFilename);
            String objectName = generateObjectName(fileExtension, "videos");

            log.info("准备上传到 MinIO: bucket={}, object={}, size={}", 
                minioConfig.getBucketName(), objectName, file.getSize());

            InputStream inputStream = file.getInputStream();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(contentType)
                    .build());

            inputStream.close();
            log.info("文件已上传到 MinIO");

            String fileUrl = getFileUrl(objectName);
            log.info("获取到文件 URL: {}", fileUrl);

            return fileUrl;

        } catch (IllegalArgumentException e) {
            log.error("参数验证失败", e);
            throw e;
        } catch (Exception e) {
            log.error("视频上传失败：{}", e.getMessage(), e);
            throw new RuntimeException("视频上传失败：" + e.getMessage(), e);
        }
    }

    /**
     * 获取文件访问 URL
     */
    private String getFileUrl(String objectName) throws Exception {
        String url = minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .method(Method.GET)
                        .bucket(minioConfig.getBucketName())
                        .object(objectName)
                        .build()
        );
        return URLDecoder.decode(url, StandardCharsets.UTF_8);
    }

    /**
     * 生成对象名称（使用 UUID 避免冲突）
     */
    private String generateObjectName(String extension, String folder) {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return folder + "/" + uuid + extension;
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot == -1) {
            return "";
        }
        return filename.substring(lastDot).toLowerCase();
    }

    /**
     * 确保 bucket 存在
     */
    public void ensureBucketExists() {
        try {
            boolean exists = minioClient.bucketExists(
                    io.minio.BucketExistsArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .build()
            );
            if (!exists) {
                minioClient.makeBucket(
                        io.minio.MakeBucketArgs.builder()
                                .bucket(minioConfig.getBucketName())
                                .build()
                );
                log.info("创建 bucket: {}", minioConfig.getBucketName());
            }
        } catch (Exception e) {
            log.error("检查或创建 bucket 失败", e);
            throw new RuntimeException("检查或创建 bucket 失败：" + e.getMessage(), e);
        }
    }
}
