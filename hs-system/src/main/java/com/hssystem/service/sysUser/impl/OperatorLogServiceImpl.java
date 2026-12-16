package com.hssystem.service.sysUser.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.dto.sysUser.OperatorLogDTO;
import com.hssystem.mapper.sysUser.OperatorLogMapper;
import com.hssystem.model.sysUser.OperatorLog;
import com.hssystem.service.sysUser.OperatorLogService;
import com.hssystem.service.sysUser.PermissionService;
import com.mysql.cj.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;


/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
@Service
@Slf4j
public class OperatorLogServiceImpl extends ServiceImpl<OperatorLogMapper, OperatorLog> implements OperatorLogService {

//    private final OperatorLogMapper operatorLogMapper;
//
//    public OperatorLogServiceImpl(OperatorLogMapper operatorLogMapper) {
//        this.operatorLogMapper = operatorLogMapper;
//    }

    @Resource
    OperatorLogMapper mapper;

    @Override
    public void addOperatorLog(OperatorLog operatorLog){
        if (operatorLog != null)mapper.insert(operatorLog);
    }

    @Override
    public IPage<OperatorLog> getOperatorLog(OperatorLogDTO operatorLogDTO) {
         if (operatorLogDTO == null) {
            return null;
        }
        Page<OperatorLog> page = new Page<>(operatorLogDTO.getPageNum(), operatorLogDTO.getPageSize());
        return mapper.selectPage(page, getWrapper(operatorLogDTO));
    }

    /**
     * 获取查询条件
     * @param operatorLogDTO
     * @return
     */
    private LambdaQueryWrapper<OperatorLog> getWrapper(OperatorLogDTO operatorLogDTO) {

        LambdaQueryWrapper<OperatorLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(OperatorLog::getCreateTime);
        // 时间
        if (operatorLogDTO.getStartTime() != null && operatorLogDTO.getEndTime() != null) {
            wrapper.ge(OperatorLog::getCreateTime, operatorLogDTO.getStartTime());
            wrapper.le(OperatorLog::getCreateTime, operatorLogDTO.getEndTime());
        }
        // 用户名
        wrapper.eq(!StringUtils.isNullOrEmpty(operatorLogDTO.getUserName()),OperatorLog::getUserName, operatorLogDTO.getUserName());
        // 任务ID
        wrapper.like(!StringUtils.isNullOrEmpty(operatorLogDTO.getTaskId()), OperatorLog::getTaskId, operatorLogDTO.getTaskId());
        // 模块
        wrapper.in(Objects.nonNull(operatorLogDTO.getModular()), OperatorLog::getModularId, operatorLogDTO.getModular());
        // 工作模式
        if (operatorLogDTO.getWorkingMode() != null)
            wrapper.eq(OperatorLog::getWorkingMode, operatorLogDTO.getWorkingMode());
        // 任务类型
        wrapper.in(!StringUtils.isNullOrEmpty(operatorLogDTO.getTaskType()), OperatorLog::getTaskTypeId, operatorLogDTO.getTaskType());

        // 工作模式
        wrapper.eq(operatorLogDTO.getStatus() != null, OperatorLog::getStatus, operatorLogDTO.getStatus());
        return wrapper;
    }


    @Override
    public ResponseEntity<InputStreamResource> exportControl(OperatorLogDTO operatorLogDTO) {
        try {
            IPage<OperatorLog> getOperatorLog = getOperatorLog(operatorLogDTO);
            if (getOperatorLog.getRecords().isEmpty()) {
                return ResponseEntity.ok().contentType(MediaType.parseMediaType("application/octet-stream")).body(null);
            }
            if (getOperatorLog.getCurrent() == getOperatorLog.getPages()) { // 只有一页数据

                List<OperatorLog> logs = getOperatorLog.getRecords();
                SimpleDateFormat formatterTemp = new SimpleDateFormat("yyyyMMddHHmmss");
                String FileName = formatterTemp.format(operatorLogDTO.getStartTime()) + "_"
                        + formatterTemp.format(operatorLogDTO.getEndTime()) + ".log";
               ClassPathResource classPathResource = new ClassPathResource(FileName);
                InputStream resourceStream = classPathResource.getInputStream();
                XSSFWorkbook workbook = new XSSFWorkbook(resourceStream);
                Sheet sheet = workbook.getSheetAt(0);
                for (int i = 0; i < logs.size(); i++) {
                    OperatorLog log = logs.get(i);
                    Row row = sheet.getRow(i + 1);
                    if (row == null) {
                        row = sheet.createRow(i + 1);
                    }
                    Cell typeCell = row.getCell(0);
                    if (typeCell == null) {
                        typeCell = row.createCell(0);
                    }
                    typeCell.setCellValue(log.getUserName());
                    Cell contentCell = row.getCell(1);
                    if (contentCell == null) {
                        contentCell = row.createCell(1);
                    }
                    contentCell.setCellValue(log.getModularId());
                    Cell levelCell = row.getCell(2);
                    if (levelCell == null) {
                        levelCell = row.createCell(2);
                    }
                    levelCell.setCellValue(log.getOperatorDetails());
                    Cell ownerCell = row.getCell(3);
                    if (ownerCell == null) {
                        ownerCell = row.createCell(3);
                    }

                    DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Date createTime = log.getCreateTime();
                    if (createTime != null) {
                        Cell createCell = row.getCell(6);
                        if (createCell == null) {
                            createCell = row.createCell(6);
                        }
                        createCell.setCellValue(formatter.format(createTime));
                    }
                }

                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                workbook.write(bos);
                workbook.close();

                InputStreamResource resourceOut = new InputStreamResource(new ByteArrayInputStream(bos.toByteArray()));

                // 设置响应头
                HttpHeaders headers = new HttpHeaders();
                headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=strict_control_info.xlsx");
                headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
                return ResponseEntity.ok()
                        .headers(headers)
                        .contentLength(bos.size())
                        .body(resourceOut);
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return ResponseEntity.status(500).body(null);
    }

    @Override
    public void exportLog(OperatorLogDTO operatorLogDTO, HttpServletRequest request, HttpServletResponse response) {
        // 准备下载数据
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/plain");
        String FileName = operatorLogDTO.getStartTime() + "_"
                + operatorLogDTO.getEndTime() + ".log";
        response.addHeader("Content-Disposition", "attachment;filename=" + FileName);
        BufferedOutputStream bufferedOutputStream = null;
        ServletOutputStream servletOutputStream = null;

        try {
            servletOutputStream = response.getOutputStream();
            bufferedOutputStream = new BufferedOutputStream(servletOutputStream);
            StringBuilder text = new StringBuilder();
            IPage<OperatorLog> operatorLogPage = getOperatorLog(operatorLogDTO);

            if (operatorLogPage != null && operatorLogPage.getRecords() != null && !operatorLogPage.getRecords().isEmpty()) {
                for (int pageIndex = 1; pageIndex <= operatorLogPage.getPages(); pageIndex++) {
                    operatorLogDTO.setPageNum(pageIndex);
                    operatorLogPage = getOperatorLog(operatorLogDTO);
                    if (operatorLogPage.getRecords() != null && !operatorLogPage.getRecords().isEmpty()) {
                        for (OperatorLog operatorLog : operatorLogPage.getRecords()) {
                            text.append(operatorLog.getCreateTime()).append(" | ");
                            text.append(operatorLog.getId()).append(" | ");
                            text.append(operatorLog.getAccount()).append(" | ");
                            text.append(operatorLog.getUserName()).append(" | ");
                            text.append(operatorLog.getModularId()).append(" | ");
                            text.append(operatorLog.getWorkingMode()).append(" | ");
                            text.append(operatorLog.getTaskTypeId()).append(" | ");
                            text.append(operatorLog.getTaskId()).append(" | ");
                            text.append(operatorLog.getStatus()).append(" | ");
                            text.append(operatorLog.getOperatorDetails()).append("\r\n");
                        }
                    }
                    bufferedOutputStream.write(text.toString().getBytes(StandardCharsets.UTF_8));
                    text.setLength(0);
                }
            }

            bufferedOutputStream.flush();
            bufferedOutputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (bufferedOutputStream != null) bufferedOutputStream.close();
                if (servletOutputStream != null) servletOutputStream.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
