package com.hssystem.scheduled;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hssystem.mapper.bgan.IpMapper;
import com.hssystem.mapper.bgan.SmsMapper;
import com.hssystem.mapper.bgan.SpeechMapper;
import com.hssystem.model.bgan.Ip;
import com.hssystem.model.bgan.Sms;
import com.hssystem.model.bgan.Speech;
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
public class DelMessageScheduled implements Runnable {

    Logger logger = LoggerFactory.getLogger(SYS_USER);

    private IpMapper ipMapper = null;
    private SmsMapper smsMapper = null;
    private SpeechMapper speechMapper = null;
    private Integer messageSaveTime = null;
    private String location = null;

    public DelMessageScheduled(IpMapper ipMapper, SmsMapper smsMapper, SpeechMapper speechMapper,Integer messageSaveTime) {
        this.ipMapper = ipMapper;
        this.smsMapper = smsMapper;
        this.speechMapper = speechMapper;
        this.messageSaveTime = messageSaveTime;
        this.location = getFileLocation();
    }

    @Override
    public void run() {

        Date date = getDelDate(messageSaveTime);
        if (Objects.isNull(date))return;

        try {
            LambdaQueryWrapper<Ip> ipWrapper = new LambdaQueryWrapper<>();
            ipWrapper.lt(Ip::getCreateTime, date);
            ipWrapper.orderByAsc(Ip::getId);
            ipWrapper.last(LIMIT_.concat(String.valueOf(SQL_DATA_PAGE_SIZE)));

            Path exportDir = buildExportDirPath(this.location);
            if (Objects.nonNull(this.location) && Objects.nonNull(exportDir)) {
                //保留sql文件
                long total = ipMapper.selectCount(ipWrapper);
                if (total > 0) {
                    Path filePath = buildSqlFileName(exportDir, IP_TABLE_NAME);
                    if (Objects.nonNull(filePath)) {
                        // 写入 SQL 文件
                        BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile()));
                        exportDataAndDelete(writer, Ip::getCreateTime, date, Ip::getId, ipMapper, IP_TABLE_NAME, true);
                        writer.close();
                        logger.info("已导出 ip SQL 文件：" + filePath);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("del ip err！");
        }

        try {
            LambdaQueryWrapper<Sms> smsWrapper = new LambdaQueryWrapper<>();
            smsWrapper.lt(Sms::getCreateTime, date);
            smsWrapper.orderByAsc(Sms::getId);
            smsWrapper.last(LIMIT_.concat(String.valueOf(SQL_DATA_PAGE_SIZE)));

            Path exportDir = buildExportDirPath(this.location);
            if (Objects.nonNull(this.location) && Objects.nonNull(exportDir)) {
                //保留sql文件
                long total = smsMapper.selectCount(smsWrapper);
                if (total > 0) {
                    Path filePath = buildSqlFileName(exportDir, SMS_TABLE_NAME);
                    if (Objects.nonNull(filePath)) {
                        // 写入 SQL 文件
                        BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile()));
                        exportDataAndDelete(writer, Sms::getCreateTime, date, Sms::getId, smsMapper, SMS_TABLE_NAME, true);
                        writer.close();
                        logger.info("已导出 sms SQL 文件：" + filePath);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("del task err！");
        }

        try {
            LambdaQueryWrapper<Speech> speechWrapper = new LambdaQueryWrapper<>();
            speechWrapper.lt(Speech::getCreateTime, date);
            speechWrapper.orderByAsc(Speech::getId);

            Path exportDir = buildExportDirPath(this.location);
            if (Objects.nonNull(this.location) && Objects.nonNull(exportDir)) {
                //保留sql文件
                long total = speechMapper.selectCount(speechWrapper);
                if (total > 0) {
                    Path filePath = buildSqlFileName(exportDir,SPEECH_TABLE_NAME);
                    if (Objects.nonNull(filePath)) {
                        // 写入 SQL 文件
                        BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile()));
                        exportDataAndDelete(writer, Speech::getCreateTime, date, Speech::getId, speechMapper, SPEECH_TABLE_NAME, true);
                        writer.close();
                        logger.info("已导出 speech SQL 文件：" + filePath);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("del speech err！");
        }

        logger.info("-------------任务报文数据定时清理检查完毕---------------");


    }
}
