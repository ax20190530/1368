package com.hssystem.utils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hssystem.model.bgan.Ip;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static com.hssystem.common.constant.LoggerConstants.SYS_USER;
import static com.hssystem.common.constant.SqlConstants.LIMIT_;
import static com.hssystem.common.constant.SqlConstants.SQL_DATA_PAGE_SIZE;
import static com.hssystem.utils.ConvertUtils.camelToSnake;
import static org.apache.xmlbeans.impl.util.HexBin.bytesToString;

@Slf4j
public class SqlExportUtil {

    static Logger logger = LoggerFactory.getLogger(SYS_USER);

    // 缓存字段列表，提高反射性能
    private static final Map<Class<?>, List<Field>> FIELD_CACHE = new ConcurrentHashMap<>();
    // 缓存主键字段（默认找名为 "id" 的字段）
    private static final Map<Class<?>, Field> ID_FIELD_CACHE = new ConcurrentHashMap<>();

    /**
     * 导出数据并删除
     *
     * @param writer
     * @param createTimeGetter
     * @param date
     * @param idGetter
     * @param mapper
     * @param tableName
     * @param isDelete
     * @param <T>
     */
    public static <T> void exportDataAndDelete(BufferedWriter writer,
                                               SFunction<T, Date> createTimeGetter,
                                               Date date,
                                               SFunction<T, Long> idGetter,
                                               BaseMapper<T> mapper,
                                               String tableName,
                                               Boolean isDelete) {
        List<Long> allDeleteIds = new ArrayList<>();
        try {

            long lastId = 0L;

            while (true) {
                Long sTime = new Date().getTime();

                LambdaQueryWrapper<T> wrapper = new LambdaQueryWrapper<>();
                wrapper.lt(createTimeGetter, date);
                wrapper.orderByAsc(idGetter);
                wrapper.gt(idGetter, lastId);
                wrapper.last(LIMIT_.concat(String.valueOf(SQL_DATA_PAGE_SIZE)));

                List<T> records = mapper.selectList(wrapper);
                if (records.isEmpty()) break;

                // 写入INSERT语句
                writeBatchInsert(writer, tableName, records);
                writer.flush();

                // 记录待删除ID
                List<Long> deleteIds = getDeleteIds(records);
                allDeleteIds.addAll(deleteIds);

                // 刷新缓冲区

                if (isDelete && !allDeleteIds.isEmpty()) {
                    batchDelete(mapper, allDeleteIds);
                }

                lastId = deleteIds.get(deleteIds.size() - 1); // 推进 lastId

                logger.info("耗时：{}", new Date().getTime() - sTime);
            }

            logger.info("{}数据导出完毕，共导出 {} 条", tableName, allDeleteIds.size());

        } catch (
                Exception e) {
            logger.error("{}导出和删除过程中出现错误", tableName, e);
        }

    }

    /**
     * 批量写入INSERT语句
     */
    private static <T> void writeBatchInsert(BufferedWriter writer, String tableName, List<T> records) throws IOException {
        if (records == null || records.isEmpty()) return;

        List<String> columns = getColumns(records.get(0));
        if (columns.isEmpty()) return;

        writer.write("INSERT INTO " + tableName + " (" + String.join(", ", columns) + ") VALUES\n");

        for (int i = 0; i < records.size(); i++) {
            T entity = records.get(i);
            List<String> values = getValues(entity);

            writer.write("(" + String.join(", ", values) + ")");
            if (i != records.size() - 1) {
                writer.write(",\n");
            } else {
                writer.write(";\n");
            }
        }
    }

    /**
     * 获取字段名列表
     */
    private static <T> List<String> getColumns(T entity) {
        return getAllFields(entity.getClass()).stream()
                .map(field -> camelToSnake(field.getName()))
                .collect(Collectors.toList());
    }

    /**
     * 获取字段值列表
     */
    private static <T> List<String> getValues(T entity) {
        List<String> values = new ArrayList<>();
        for (Field field : getAllFields(entity.getClass())) {
            field.setAccessible(true);
            try {
                Object val = field.get(entity);
                if (val == null) {
                    values.add("NULL");
                } else {
                    values.add(formatValue(val));
                }
            } catch (IllegalAccessException e) {
                logger.error("无法访问字段值", e);
                values.add("NULL");
            }
        }
        return values;
    }

    /**
     * 获取需要删除的ID列表
     */
    private static <T> List<Long> getDeleteIds(List<T> records) {
        List<Long> ids = new ArrayList<>();
        for (T entity : records) {
            try {
                Field idField = getIdField(entity.getClass());
                if (idField != null) {
                    idField.setAccessible(true);
                    Object id = idField.get(entity);
                    if (id != null) {
                        ids.add((Long) id);
                    }
                }
            } catch (IllegalAccessException e) {
                logger.error("无法访问ID字段", e);
            }
        }
        return ids;
    }

    /**
     * 格式化字段值
     */
    private static String formatValue(Object val) {
        if (val instanceof String) {
            return "'" + ((String) val).replace("'", "''") + "'";
        } else if (val instanceof Date) {
            return "'" + new SimpleDateFormat(getBestDateFormat(val)).format((Date) val) + "'";
        } else if (val instanceof LocalDateTime) {
            return "'" + ((LocalDateTime) val).format(DateTimeFormatter.ofPattern(getBestDateFormat(val))) + "'";
        } else if (val instanceof Boolean) {
            return (Boolean) val ? "1" : "0";
        } else if (val instanceof byte[]) {
            return "0x" + bytesToString((byte[]) val);
        } else {
            return val.toString();
        }
    }

    /**
     * 获取最佳时间格式
     */
    private static String getBestDateFormat(Object dateObj) {
        if (dateObj instanceof Date) {
            long millis = ((Date) dateObj).getTime();
            int ms = (int) (millis % 1000);
            return ms == 0 ? "yyyy-MM-dd HH:mm:ss" : "yyyy-MM-dd HH:mm:ss.SSS";
        }
        if (dateObj instanceof LocalDateTime) {
            int nano = ((LocalDateTime) dateObj).getNano();
            if (nano == 0) {
                return "yyyy-MM-dd HH:mm:ss";
            } else if (nano % 1_000_000 == 0) {
                return "yyyy-MM-dd HH:mm:ss.SSS";
            } else if (nano % 1_000 == 0) {
                return "yyyy-MM-dd HH:mm:ss.SSSSSS";
            } else {
                return "yyyy-MM-dd HH:mm:ss.SSSSSSSSS";
            }
        }
        return "yyyy-MM-dd HH:mm:ss";
    }

    /**
     * 获取类的全部有效字段（带缓存）
     */
    private static List<Field> getAllFields(Class<?> clazz) {
        return FIELD_CACHE.computeIfAbsent(clazz, clz -> {
            List<Field> fields = new ArrayList<>();
            for (Field field : clz.getDeclaredFields()) {
                if (!"serialVersionUID".equals(field.getName()) && !java.lang.reflect.Modifier.isTransient(field.getModifiers())) {
                    fields.add(field);
                }
            }
            return fields;
        });
    }

    /**
     * 获取ID字段（默认找id字段）（带缓存）
     */
    private static Field getIdField(Class<?> clazz) {
        return ID_FIELD_CACHE.computeIfAbsent(clazz, clz -> {
            try {
                return clz.getDeclaredField("id");
            } catch (NoSuchFieldException e) {
                logger.error("未找到ID字段", e);
                return null;
            }
        });
    }

    /**
     * 批量删除
     */
    private static <T> void batchDelete(BaseMapper<T> mapper, List<Long> ids) {
        int batchSize = 500;
        for (int i = 0; i < ids.size(); i += batchSize) {
            List<Long> batch = ids.subList(i, Math.min(i + batchSize, ids.size()));
            mapper.deleteBatchIds(batch);
        }
    }
}