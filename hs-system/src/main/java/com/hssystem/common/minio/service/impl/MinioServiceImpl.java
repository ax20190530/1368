package com.hssystem.common.minio.service.impl;

import com.hssystem.common.minio.dto.MinioDTO;
import com.hssystem.common.minio.service.MinioService;
import com.hssystem.utils.MD5Utils;
import com.mysql.cj.util.StringUtils;
import io.minio.*;
import io.minio.errors.MinioException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.FastByteArrayOutputStream;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class MinioServiceImpl implements MinioService {

    @Value("${spring.minio.bucket}")
    private String bucket;

    @Resource
    private MinioClient minioClient;

    @Override
    public String getFile(String bucket, String filePath) {
        return null;
    }

    @Override
    public String upload(MultipartFile file, String filePath) {
        try {
            String fileName = getFileName(file.getOriginalFilename(), filePath);
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(fileName)
                    .contentType(file.getContentType())
                    .stream(file.getInputStream(), file.getSize(), ObjectWriteArgs.MIN_MULTIPART_SIZE).build());
            // 返回可访问的图片链接
            return "/" + bucket + "/" + fileName;
        } catch (Exception e) {
            log.error("Minio Upload Exception", e);
            return null;
        }
    }

    @Override
    public Boolean delete(String fileUrl) {
        try {
            if (StringUtils.isNullOrEmpty(fileUrl))return false;
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucket)
                    .object(fileUrl).build());
            return true;
        } catch (Exception e) {
            log.error("Minio Delete Exception", e);
            return false;
        }
    }

    @Override
    public void download(HttpServletResponse res, MinioDTO dto) {
        try {
            GetObjectResponse response = minioClient.getObject(GetObjectArgs.builder()
                    .bucket(dto.getBucket())
                    .object(dto.getFileUrl()).build());
            byte[] buf = new byte[1024];
            int len;
            try (FastByteArrayOutputStream os = new FastByteArrayOutputStream()) {
                while ((len = response.read(buf)) != -1) {
                    os.write(buf, 0, len);
                }
                os.flush();
                byte[] bytes = os.toByteArray();
                res.setCharacterEncoding("utf-8");
                // 设置强制下载不打开
                // res.setContentType("application/force-download");
                res.addHeader("Content-Disposition", "attachment;fileName=" + dto.getFileUrl());
                try (ServletOutputStream stream = res.getOutputStream()) {
                    stream.write(bytes);
                    stream.flush();
                }
            }
        } catch (Exception e) {
            log.error("Minio Download Exception", e);
        }
    }

    public byte[] getFileByte(String fileUrl) {
        String bucketName = Arrays.asList(fileUrl.split("/")).get(1);
        String objectName = fileUrl.replace("/" + bucketName, "");
        FastByteArrayOutputStream os = null;
        try {
            GetObjectResponse response = minioClient.getObject(GetObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName).build());
            byte[] buf = new byte[1024];
            int len;
            os = new FastByteArrayOutputStream();
            while ((len = response.read(buf)) != -1) {
                os.write(buf, 0, len);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        assert os != null;
        return os.toByteArray();
    }

    public void downloadFile(String fileUrl) {
        String bucketName = Arrays.asList(fileUrl.split("/")).get(1);
        String objectName = fileUrl.replace("/" + bucketName, "");
        FastByteArrayOutputStream os = null;
        try {
            minioClient.downloadObject(DownloadObjectArgs.builder().bucket(bucketName).object(objectName).filename("d:/test/13p.bit").build());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 文件下载
     *
     * @param fileUrlList 文件路径集合
     * @param downloadUrl 下载本地文件地址
     */
    public void downloadFile(List<String> fileUrlList, String downloadUrl) {
        fileUrlList.forEach(fileUrl -> {

            try {
                String bucketName = Arrays.asList(fileUrl.split("/")).get(1);
                String objectName = fileUrl.replace("/" + bucketName, "");
                String fileName = fileUrl.replace("/" + bucketName + "/", "").replace("/", "_");
                String url = downloadUrl + fileName;
                GetObjectResponse response = minioClient.getObject(GetObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectName).build());
                byte[] buf = new byte[1024];
                int len;

                try (BufferedOutputStream os = new BufferedOutputStream(new FileOutputStream(url))) {
                    while ((len = response.read(buf)) != -1) {
                        os.write(buf, 0, len);
                    }
                    os.flush();
                }
            } catch (Exception e) {
                log.error("Minio获取文件异常！, fileUrl:{}", fileUrl, e);
            }
        });
    }

    private String getFileName(String fileName, String filePath) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        // 设置存储对象名称
        String dir = sdf.format(new Date());
        int idx = fileName.lastIndexOf(".");
        if (idx >= 0) {
            String ext = fileName.substring(idx + 1);
            String name = System.currentTimeMillis() + fileName.substring(0, idx);
            fileName = MD5Utils.md5(name) + "." + ext;
        }
        if (filePath == null || filePath.equals("")) return dir + "/" + fileName;
        else return dir + "/" + filePath + "/" + fileName;

    }

    /**
     * @param filePath
     * @param minioFilePath
     * @return
     */
    @Override
    public boolean uploadFile(String filePath, String minioFilePath) {
        if (StringUtils.isNullOrEmpty(filePath) || StringUtils.isNullOrEmpty(minioFilePath)) {
            log.warn("no need upload file, param is empty");
            return false;
        }

        try {
            int bucketNameStart = minioFilePath.indexOf("/") + 1;
            int bucketNameEnd = minioFilePath.indexOf("/", bucketNameStart);
            String bucketName = minioFilePath.substring(bucketNameStart, bucketNameEnd);
            String objectName = minioFilePath.substring(bucketNameEnd);

            // upload file to server
            FileInputStream stream = new FileInputStream(filePath);
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(stream, new File(filePath).length(), -1).build());

            log.debug("uploading file success {}", minioFilePath);
            return true;
        } catch (MinioException e) {
            log.error(String.format("failed to upload file {}  | error: {}", filePath, e.getMessage()));
        } catch (InvalidKeyException | NoSuchAlgorithmException | IOException e) {
            log.error(String.format("failed upload file {} | error: {}", filePath, e.getMessage()));
        }
        return false;
    }

}
