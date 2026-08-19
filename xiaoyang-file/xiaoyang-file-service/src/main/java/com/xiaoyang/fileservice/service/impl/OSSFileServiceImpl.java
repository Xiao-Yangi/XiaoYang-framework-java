package com.xiaoyang.fileservice.service.impl;

import com.aliyun.oss.OSSClient;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import com.aliyun.oss.model.PutObjectResult;
import com.xiaoyang.commondomain.domain.ResultCode;
import com.xiaoyang.commondomain.exception.ServiceException;
import com.xiaoyang.fileservice.config.OSSProperties;
import com.xiaoyang.fileservice.domain.dto.FileDTO;
import com.xiaoyang.fileservice.domain.dto.SignDTO;
import com.xiaoyang.fileservice.service.IFileService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;
import java.util.UUID;

@Slf4j
@Service
@ConditionalOnProperty(value = "storage.type", havingValue = "oss")
public class OSSFileServiceImpl implements IFileService {

    @Autowired
    private OSSProperties ossProperties;

    @Autowired
    private OSSClient ossClient;

    /**
     * 上传文件
     *
     * @param file
     * @return
     */
    @Override
    public FileDTO upload(MultipartFile file) {
        try {
            InputStream inputStream = file.getInputStream();
            //获取原始的文件名
            String originalFilename = file.getOriginalFilename();
            String extName = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
            //在oss中存储名字就是UUID + 文件的后缀名
            String objectName = ossProperties.getPathPrefix() + UUID.randomUUID() + "." + extName;
            ObjectMetadata objectMetadata = new ObjectMetadata();

            // 创建PutObjectRequest对象。
            PutObjectRequest putObjectRequest = new PutObjectRequest(ossProperties.getBucketName(), objectName, inputStream, objectMetadata);

            // 创建PutObject请求。
            PutObjectResult putObjectResult = ossClient.putObject(putObjectRequest);
            if (putObjectResult == null || StringUtils.isBlank(putObjectResult.getRequestId())) {
                log.error("上传oss异常putObjectResult未正常返回: {}", putObjectRequest);
                throw new ServiceException(ResultCode.OSS_UPLOAD_FAILED);
            }

            FileDTO sysFileDTO = new FileDTO();
            sysFileDTO.setUrl(ossProperties.getBaseUrl() + objectName);
            sysFileDTO.setKey(objectName);
            sysFileDTO.setName(new File(objectName).getName());
            return sysFileDTO;
        } catch (Exception e) {
            log.error("上传oss异常", e);
            throw new ServiceException(ResultCode.OSS_UPLOAD_FAILED);
        }
    }

    /**
     * 前端直传
     *
     * @return
     */
    @Override
    public SignDTO getSign() {
        return null;
    }
}
