package com.campus.goods.service;

import com.aliyun.oss.OSS;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.goods.config.OssConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OssService {

    private final OSS ossClient;
    private final OssConfig ossConfig;

    private static final long MAX_SIZE = 100 * 1024 * 1024L; // 100MB
    private static final String[] ALLOWED_TYPES = {"image/jpeg", "image/png", "image/gif", "image/webp"};

    public String upload(MultipartFile file) {
        // 校验文件
        if (file.isEmpty()) {
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAIL);
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BusinessException(ResultCode.FILE_SIZE_EXCEEDED);
        }
        String contentType = file.getContentType();
        boolean typeOk = false;
        for (String type : ALLOWED_TYPES) {
            if (type.equals(contentType)) { typeOk = true; break; }
        }
        if (!typeOk) throw new BusinessException(ResultCode.FILE_TYPE_NOT_SUPPORT);

        // 生成唯一文件名
        String originalName = file.getOriginalFilename();
        String suffix = originalName != null && originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf(".")) : ".jpg";
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String objectName = "goods/images/" + date + "/" + UUID.randomUUID() + suffix;

        try {
            ossClient.putObject(ossConfig.getBucketName(), objectName, file.getInputStream());
            String url = ossConfig.getUrlPrefix() + objectName;
            log.debug("OSS上传成功: {}", url);
            return url;
        } catch (IOException e) {
            log.error("OSS上传失败", e);
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAIL);
        }
    }

    public void delete(String url) {
        if (url == null || !url.startsWith(ossConfig.getUrlPrefix())) return;
        String objectName = url.replace(ossConfig.getUrlPrefix(), "");
        try {
            ossClient.deleteObject(ossConfig.getBucketName(), objectName);
        } catch (Exception e) {
            log.warn("OSS删除失败: {}", e.getMessage());
        }
    }
}
