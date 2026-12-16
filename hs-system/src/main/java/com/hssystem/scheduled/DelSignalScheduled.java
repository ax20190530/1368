package com.hssystem.scheduled;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hssystem.mapper.bgan.SignalDataMapper;
import com.hssystem.model.bgan.SignalData;
import lombok.extern.slf4j.Slf4j;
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
public class DelSignalScheduled implements Runnable {

    Logger logger = LoggerFactory.getLogger(SYS_USER);

    private SignalDataMapper signalDataMapper = null;
    private Integer signalSaveTime = null;
    private String location = null;

    public DelSignalScheduled(SignalDataMapper signalDataMapper, Integer signalSaveTime) {
        this.signalDataMapper = signalDataMapper;
        this.signalSaveTime = signalSaveTime;
        this.location = getFileLocation();
    }

    @Override
    public void run() {

        Date date = getDelDate(signalSaveTime);
        if (Objects.isNull(date))return;

        try {
            LambdaQueryWrapper<SignalData> signalDataWrapper = new LambdaQueryWrapper<>();
            signalDataWrapper.lt(SignalData::getCreateTime, date);
            signalDataWrapper.orderByAsc(SignalData::getId);
            signalDataWrapper.last(LIMIT_.concat(String.valueOf(SQL_DATA_PAGE_SIZE)));

            Path exportDir = buildExportDirPath(this.location);
            if (Objects.nonNull(this.location) && Objects.nonNull(exportDir)) {
                //保留sql文件
                long total = signalDataMapper.selectCount(signalDataWrapper);
                if (total > 0) {
                    Path filePath = buildSqlFileName(exportDir, SIGNAL_DATA_TABLE_NAME);
                    if (Objects.nonNull(filePath)) {
                        // 写入 SQL 文件
                        BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile()));
                        exportDataAndDelete(writer, SignalData::getCreateTime, date, SignalData::getId, signalDataMapper, SIGNAL_DATA_TABLE_NAME, true);
                        writer.close();
                        logger.info("已导出 signal_data SQL 文件：" + filePath);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("del signal_data err！");
        }

        logger.info("-------------任务信令数据定时清理检查完毕---------------");


    }
}
