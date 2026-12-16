package com.hssystem.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.SerializationUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.hssystem.common.constant.SqlConstants.*;
import static com.hssystem.utils.ConvertUtils.camelToSnake;

@Slf4j
public class CommonUtils {

    /**
     * 根据时间生成ID(毫秒级别)
     *
     * @param date
     * @return
     */
    public static String generationTimeId(Date date) {
        try {
            if (date == null) return null;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
            return sdf.format(date);
        } catch (Exception e) {
            log.error("CommonUtils generationTimeId Exception", e);
            return null;
        }
    }

    /**
     * 根据时间生成ID(毫秒级别) + 3位随机字符串
     *
     * @param date
     * @return
     */
    public static String generationTimeIdCS(Date date) {
        try {
            if (Objects.isNull(date)) return null;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
            return sdf.format(date).concat(RandomStringUtils.randomAlphabetic(3));
        } catch (Exception e) {
            log.error("CommonUtils generationTimeId Exception", e);
            return null;
        }
    }

    /**
     * 生成短信发送时间
     *
     * @return
     */
    public static String generationSmsSendTime() {
        try {
            Date nowDate = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("yyMMddHHmmss");
            String format = sdf.format(nowDate);
            //获取时区偏移
            Calendar calendar = Calendar.getInstance();
            Integer timezoneOffset = calendar.get(Calendar.ZONE_OFFSET) / (60 * 60 * 1000);
            String timezoneFormat = String.format("%02d", timezoneOffset);
            return format.concat(timezoneFormat);
        } catch (Exception e) {
            log.error("CommonUtils generationTimeId Exception", e);
            return null;
        }
    }

    /**
     * 深拷贝列表
     *
     * @param list
     * @param <T>
     * @return
     */
    public static <T extends Serializable> List<T> deepCopyList(List<T> list) {
        try {
            return (List<T>) SerializationUtils.clone((Serializable) list);
        } catch (Exception e) {
            log.error("CommonUtils deepCopyList Exception", e);
            return null;
        }
    }

    /**
     * 将对象T列表拷贝到对象R列表
     *
     * @param sourceList
     * @param targetClass
     * @param <T>
     * @param <R>
     * @return
     */
    public static <T, R> List<R> copyList(List<T> sourceList, Class<R> targetClass) {
        return sourceList.stream().map(source -> {
            try {
                R target = targetClass.getDeclaredConstructor().newInstance();
                BeanUtils.copyProperties(source, target);
                return target;
            } catch (Exception e) {
                log.error("CommonUtils copyList Exception", e);
                return null;
            }
        }).collect(Collectors.toList());
    }


    /**
     * 对象合并（属性以新的对象为主，新的不存在时候以旧的为主）
     *
     * @param oldObj
     * @param newObj
     * @param <T>
     * @return
     */
    public static <T> T mergeObjects(T oldObj, T newObj) {
        try {
            Class<?> clazz = oldObj.getClass();
            T result = (T) clazz.newInstance();
            for (Field field : clazz.getDeclaredFields()) {
                field.setAccessible(true);
                if (Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers())) continue;
                Object oldValue = field.get(oldObj);
                Object newValue = field.get(newObj);
                // 如果新对象的属性为 null，使用旧对象的属性值
                field.set(result, newValue != null ? newValue : oldValue);
            }
            return result;
        } catch (Exception e) {
            log.error("CommonUtils mergeObjects Exception", e);
            return null;
        }
    }

    /**
     * 通用构建 insert sql
     */
    public static <T> String buildInsertSqlGeneric(String tableName, T entity) {
        StringBuilder sql = new StringBuilder("INSERT INTO ");
        if (TX_SIGNAL_DATA_TABLE_NAME.equals(tableName))tableName = SIGNAL_DATA_TABLE_NAME;
        sql.append(tableName).append(" (");

        List<String> columns = new ArrayList<>();
        List<String> values = new ArrayList<>();

        Field[] fields = entity.getClass().getDeclaredFields();
        for (Field field : fields) {
            if (!field.getName().equals("serialVersionUID")){
                field.setAccessible(true);
                try {
                    Object val = field.get(entity);
                    if (val == null) continue;

                    columns.add(camelToSnake(field.getName()));
                    values.add(formatValue(val));

                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
        }

        sql.append(String.join(", ", columns)).append(") VALUES (");
        sql.append(String.join(", ", values)).append(")");
        return sql.toString();
    }

    public static Path buildExportDirPath(String location){
        try {
            String currentDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            Path exportDir = Paths.get(location,currentDate);
            if (!Files.exists(exportDir)){
                Files.createDirectories(exportDir);
                log.warn("文件路径不存在，生成文件");
            }
            return exportDir;
        }catch (Exception e){
            log.error("CommonUtils getExportDirPath Exception", e);
            return null;
        }
    }

    public static Path buildSqlFileName(Path exportDir,String tableName){
        try {
            if (Objects.isNull(exportDir) || StringUtils.isEmpty(tableName))return null;
            // 获取当前时间（时分秒）
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmss"));
            // 生成 SQL 文件路径
           return exportDir.resolve(tableName + "_" + timestamp + ".sql");
        }catch (Exception e){
            log.error("CommonUtils getSqlFileName Exception", e);
            return null;
        }
    }

    public static Boolean isWindows(){
        String os = System.getProperty("os.name").toLowerCase();
        return os.contains("win");
    }

    public static Boolean isLinux(){
        String os = System.getProperty("os.name").toLowerCase();
        return os.contains("nux") || os.contains("nix");
    }

    private static String getBestDateFormat(Object dateObj) {
        if (dateObj instanceof Date) {
            long millis = ((Date) dateObj).getTime();
            int ms = (int) (millis % 1000);
            if (ms == 0) {
                return "yyyy-MM-dd HH:mm:ss";
            } else {
                return "yyyy-MM-dd HH:mm:ss.SSS";
            }
        }

        if (dateObj instanceof LocalDateTime) {
            int nano = ((LocalDateTime) dateObj).getNano(); // 纳秒：0~999_999_999
            if (nano == 0) {
                return "yyyy-MM-dd HH:mm:ss";
            } else if (nano % 1_000_000 == 0) {
                return "yyyy-MM-dd HH:mm:ss.SSS"; // 毫秒级
            } else if (nano % 1_000 == 0) {
                return "yyyy-MM-dd HH:mm:ss.SSSSSS"; // 微秒级
            } else {
                return "yyyy-MM-dd HH:mm:ss.SSSSSSSSS"; // 纳秒级
            }
        }

        return "yyyy-MM-dd HH:mm:ss"; // 默认
    }

    private static String formatValue(Object val) {
        if (val instanceof String) {
            return "'" + ((String) val).replace("'", "''") + "'";
        } else if (val instanceof Date) {
            String pattern = getBestDateFormat(val);
            SimpleDateFormat sdf = new SimpleDateFormat(pattern);
            return "'" + sdf.format((Date) val) + "'";
        } else if (val instanceof LocalDateTime) {
            String pattern = getBestDateFormat(val);
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern(pattern);
            return "'" + dtf.format((LocalDateTime) val) + "'";
        } else if (val instanceof Boolean) {
            return ((Boolean) val) ? "1" : "0";
        } else {
            return val.toString();
        }
    }

    public static String getFileLocation(){
        if (isWindows())return WINDOWS_FILE_LOCATION;
        if (isLinux())return LINUX_FILE_LOCATION;
        return null;
    }

    /**
     * 根据传入数值（天）获取几天前23：59：59.999
     * eg: day = 1 now = 2025-08-22 return 2025-08-21 23：59：59.999
     * @param day
     * @return
     */
    public static Date getDelDate(Integer day){
        if (Objects.isNull(day) || day < 1)return null;
        Date now = new Date();
        Date todayStart = DateUtils.truncate(now, Calendar.DAY_OF_MONTH);
        todayStart = DateUtils.addMilliseconds(todayStart, -1);
        return DateUtils.addDays(todayStart, -day + 1);
    }

}
