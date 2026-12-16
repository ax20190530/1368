package com.hssystem.common.minio.service;

import com.hssystem.common.minio.dto.MinioDTO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStreamReader;
import java.util.List;

public interface MinioService {

    String getFile(String bucket,String filePath);

    String upload(MultipartFile file,String filePath);

    Boolean delete(String fileUrl);

    void download(HttpServletResponse res, MinioDTO dto);

    byte[] getFileByte(String fileUrl);

    void downloadFile(String fileUrl);

    boolean uploadFile(String filePath, String minioFilePath);

    void downloadFile(List<String> fileUrlList, String downloadUrl);
}
