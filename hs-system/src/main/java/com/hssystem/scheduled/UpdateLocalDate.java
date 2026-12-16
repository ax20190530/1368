package com.hssystem.scheduled;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.*;
import java.time.temporal.ChronoField;
import java.util.*;

@Slf4j
@Component
public class UpdateLocalDate {

    @Data
    public static class ReportDateVO {
        // 上报时间
        private Date reportTime;
        // 上报类型（1-D2000,2-GPS）
        private Integer type;
        // 上报时的本地时间
        private Long localTime;

        public ReportDateVO(Date reportTime, Integer type, Long localTime) {
            this.reportTime = reportTime;
            this.type = type;
            this.localTime = localTime;
        }
    }

    public static Map<Integer, ReportDateVO> reportTimeMap = new HashMap<>();

    public static void addReportTimeMap(Integer type, UpdateLocalDate.ReportDateVO reportDateVO) {
        reportTimeMap.put(type, reportDateVO);
    }

    public static ReportDateVO getReportTime(Integer type) {
        return reportTimeMap.get(type);
    }

    public static void remove(Integer key) {
        reportTimeMap.remove(key);
    }

    public static Map<Integer, ReportDateVO> getReportTimeMap() {
        Map<Integer, ReportDateVO> map = new HashMap<>();
        if (Objects.isNull(reportTimeMap) || reportTimeMap.size() == 0) {
            return map;
        }
        map.putAll(reportTimeMap);
        return map;
    }

    /**
     * 确保时间一直在更新，未更新则清除
     */
//    @Scheduled(cron = "0/5 * * * * *")
    @Scheduled(fixedDelay = 5000)
    private void checkGpsDate() {
        Map<Integer, ReportDateVO> map = getReportTimeMap();
        if (map.size() == 0) {
            return;
        }

        long nowTime = System.currentTimeMillis();

        map.forEach((k, v) -> {
            // 通过上报时的本地时间与当前时间进行判断，防止出现本地时间异常情况
            if (nowTime - 30 * 1000 > v.getLocalTime()) {
                // 上报时间超出
                UpdateLocalDate.remove(k);
            }
        });
    }

    /**
     * 接收到D2000全球解析出的时间，以及7045GPS天线给出的时间；（以7045为准，若无或者相差过大，更新系统时间）
     */
//    @Scheduled(cron = "0/10 * * * * *")
    @Scheduled(fixedDelay = 10000)
    private void checkLocalDate() {
        log.info("本地时间检测！");
        // 7045GPS上报时间
        ReportDateVO gpsReport = getReportTime(2);
        if (Objects.nonNull(gpsReport)  && gpsReport.getReportTime() != null) {
            log.info("检测是否更新GPS时间：{}",DateFormatUtils.format(gpsReport.getReportTime(), "yyyy-MM-dd HH:mm:ss"));
            updateSystemTime(gpsReport);
            return;
        }
        ReportDateVO d2000Report = getReportTime(1);
        if (Objects.nonNull(d2000Report) && d2000Report.getReportTime() != null){
            log.info("检测是否更新D2000全球时间：{}",DateFormatUtils.format(d2000Report.getReportTime(), "yyyy-MM-dd HH:mm:ss"));
            updateUtcSystemTime(d2000Report);
        }
    }

    /**
     * 更新当前时间
     */
    private void updateSystemTime(ReportDateVO gpsReport) {
        // 当前本地时间
        Calendar instance = Calendar.getInstance();
        Long time = System.currentTimeMillis();
        Date reportTime = gpsReport.getReportTime();
        Long localTime = gpsReport.getLocalTime();
        long aLong = reportTime.getTime();

        if (aLong > localTime + (60 * 1000) || aLong < localTime - (60 * 1000)) {
            instance.setTimeInMillis(aLong + (time - localTime));
            updateTime(instance);
        }
    }

    /**
     * 更新当前时间
     */
    private void updateUtcSystemTime(ReportDateVO gpsReport) {

        // 当前本地时间
        Calendar instance = Calendar.getInstance();
        Long time = System.currentTimeMillis();
        Date reportTime = gpsReport.getReportTime();
        Long localTime = gpsReport.getLocalTime();
        // 获取本地时区
        ZoneOffset offset = reportTime.toInstant().atZone(ZoneId.systemDefault()).getOffset();
        log.info("当前时区信息：{}",offset);
        long aLong = reportTime.getTime() + (offset.getTotalSeconds() * 1000L);

        if (aLong > localTime + (60 * 1000) || aLong < localTime - (60 * 1000)) {
            instance.setTimeInMillis(aLong + (time - localTime));
            updateTime(instance);
        }
    }


    private void updateTime(Calendar instance ){
        try {
            String formatTime = DateFormatUtils.format(instance.getTime(), "yyyy-MM-dd HH:mm:ss");
            String[] command = new String[3];
            command[0] = "/bin/date";
            command[1] = "-s";
            command[2] = formatTime;
            Process process = Runtime.getRuntime().exec(command);
            int code = process.waitFor();
            if (code == 0) log.info("时间更新系统时间成功:{}", JSONObject.toJSONString(command));
            else log.error("更新系统时间失败:{}", JSONObject.toJSONString(command));
        } catch (Exception e) {
            log.error("updateSystemTime Exception", e);
        }

    }

    public static void main(String[] args) {
        Date date = new Date();
        long time1 = date.getTime();
        Instant utcInstant = date.toInstant();
        // 获取本地时区
        ZoneId zoneId = ZoneId.systemDefault();

        ZonedDateTime zonedDateTime = utcInstant.atZone(zoneId);

        ZoneOffset offset = zonedDateTime.getOffset();
        int timeLenth = offset.getTotalSeconds() * 1000;

        ZoneOffset offset1 = date.toInstant().atZone(ZoneId.systemDefault()).getOffset();

        Date date2 = new Date(time1 + timeLenth);

        Instant instant = zonedDateTime.toInstant();
        long l = instant.toEpochMilli();

        LocalDateTime localDateTime = zonedDateTime.toLocalDateTime();




        LocalDateTime now = LocalDateTime.now();
        long aLong = now.getLong(ChronoField.MILLI_OF_SECOND);

        Date date1 = new Date();
        long time = date1.getTime();


        log.info("DateString:{}",date.toString());

        System.out.println();



    }

}
