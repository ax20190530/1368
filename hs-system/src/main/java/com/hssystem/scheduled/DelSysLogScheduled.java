package com.hssystem.scheduled;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hssystem.mapper.sysUser.OperatorLogMapper;
import com.hssystem.mapper.sysUser.SysLogMapper;
import com.hssystem.model.sysUser.OperatorLog;
import com.hssystem.model.sysUser.SysLog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.nio.file.Path;
import java.util.Date;
import java.util.Objects;

import static com.hssystem.common.constant.LoggerConstants.SYS_USER;
import static com.hssystem.common.constant.SqlConstants.*;
import static com.hssystem.utils.CommonUtils.*;
import static com.hssystem.utils.SqlExportUtil.exportDataAndDelete;


@Slf4j
public class DelSysLogScheduled implements Runnable {

    static Logger logger = LoggerFactory.getLogger(SYS_USER);

    private SysLogMapper sysLogMapper = null;
    private OperatorLogMapper operatorLogMapper = null;
    private Integer sysLogSaveTime = null;
    private String location = null;

    public DelSysLogScheduled(SysLogMapper sysLogMapper, OperatorLogMapper operatorLogMapper, Integer sysLogSaveTime) {
        this.sysLogMapper = sysLogMapper;
        this.operatorLogMapper = operatorLogMapper;
        this.sysLogSaveTime = sysLogSaveTime;
        this.location = getFileLocation();
    }


    @Override
    public void run() {

        Date date = DateUtils.addDays(new Date(), -sysLogSaveTime);
        try {
            LambdaQueryWrapper<SysLog> sysLogWrapper = new LambdaQueryWrapper<>();
            sysLogWrapper.lt(SysLog::getCreateTime, date);
            sysLogWrapper.orderByAsc(SysLog::getId);
            sysLogWrapper.last(LIMIT_.concat(String.valueOf(SQL_DATA_PAGE_SIZE)));

            Path exportDir = buildExportDirPath(this.location);
            if (Objects.nonNull(this.location) && Objects.nonNull(exportDir)) {
                //保留sql文件
                long total = sysLogMapper.selectCount(sysLogWrapper);
                if (total > 0) {
                    Path filePath = buildSqlFileName(exportDir, SYS_LOG_TABLE_NAME);
                    if (Objects.nonNull(filePath)) {
                        // 写入 SQL 文件
                        BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile()));
                        exportDataAndDelete(writer, SysLog::getCreateTime, date, SysLog::getId, sysLogMapper, SYS_LOG_TABLE_NAME, true);
                        writer.close();
                        logger.info("已导出 sys_log SQL 文件：" + filePath);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("del sys_log err！");
        }

        try {
            LambdaQueryWrapper<OperatorLog> operatorLogWrapper = new LambdaQueryWrapper<>();
            operatorLogWrapper.lt(OperatorLog::getCreateTime, date);
            operatorLogWrapper.orderByAsc(OperatorLog::getId);
            operatorLogWrapper.last(LIMIT_.concat(String.valueOf(SQL_DATA_PAGE_SIZE)));

            Path exportDir = buildExportDirPath(this.location);
            if (Objects.nonNull(this.location) && Objects.nonNull(exportDir)) {
                //保留sql文件
                long total = operatorLogMapper.selectCount(operatorLogWrapper);
                if (total > 0) {
                    Path filePath = buildSqlFileName(exportDir, OPERATOR_LOG_TABLE_NAME);
                    if (Objects.nonNull(filePath)) {
                        BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile()));
                        exportDataAndDelete(writer, OperatorLog::getCreateTime, date, OperatorLog::getId, operatorLogMapper, OPERATOR_LOG_TABLE_NAME, true);
                        writer.close();
                        logger.info("已导出 operator_log SQL 文件：" + filePath);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("del operator_Log err！");
        }

        logger.info("-------------系统日志定时任务执行完毕---------------");
    }
}
