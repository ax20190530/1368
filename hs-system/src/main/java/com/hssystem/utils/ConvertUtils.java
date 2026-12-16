package com.hssystem.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
public class ConvertUtils {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        // 设置时区
        objectMapper.setTimeZone(TimeZone.getDefault());
        // 设置日期格式
        objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        // 忽略未知属性
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        // 忽略空bean转json的错误
        objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        // 序列化时忽略null值
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        // 支持Java8时间类型
        objectMapper.registerModule(new JavaTimeModule());
        // 禁用日期转时间戳
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
    }

    public static String camelToSnake(String camelCaseString){
        if (camelCaseString == null || camelCaseString.isEmpty())return camelCaseString;
        String regex = "([a-z])([A-Z]+)";
        String replacement = "$1_$2";
        return camelCaseString.replaceAll(regex,replacement).toLowerCase();
    }

    public static <T> T jsonStrToClass(String jsonStr,Class<T> clazz){
        try {
            if (com.hssystem.utils.StringUtils.isNull(jsonStr))return null;
            JSONObject jsonObject = FastJsonUtil.stringToFastJson(jsonStr);
            if (com.hssystem.utils.StringUtils.isNull(jsonObject))return null;
            return objectMapper.readValue(jsonStr, clazz);
        }catch (Exception e){
            log.error("ConvertUtils jsonStrToClass Exception",e);
            return null;
        }
    }

    public static String IntegerToString(Integer num){
        try {
            if (Objects.isNull(num))return null;
            return String.valueOf(num);
        }catch (Exception e){
            log.error("ConvertUtils StringToIntegerList Exception",e);
            return null;
        }
    }

    public static Integer StringToInteger(String str){
        try {
            if (str == null || str.isEmpty())return null;
            return Integer.parseInt(str);
        }catch (Exception e){
            log.error("ConvertUtils StringToIntegerList Exception",e);
            return null;
        }
    }

    public static List<Integer> StringToIntegerList(String str){
        try {
            if (str == null)return new ArrayList<>();
            return JSON.parseArray(str,Integer.class);
        }catch (Exception e){
            log.error("ConvertUtils StringToIntegerList Exception",e);
            return new ArrayList<>();
        }
    }

    public static String IntegerListToString(List<Integer> list){
        try {
           return JSON.toJSONString(list);
        }catch (Exception e){
            log.error("ConvertUtils IntegerListToString Exception",e);
            return null;
        }
    }

    public static String LongToString(Long num){
        try {
            if (Objects.isNull(num))return null;
            return String.valueOf(num);
        }catch (Exception e){
            log.error("ConvertUtils LongToString Exception",e);
            return null;
        }
    }

    public static Long StringToLong(String str){
        try {
            if (str == null || str.isEmpty())return null;
            return Long.parseLong(str);
        }catch (Exception e){
            log.error("ConvertUtils StringToLong Exception",e);
            return null;
        }
    }

    public static List<Long> StringToLongList(String str){
        try {
            if (str == null)return new ArrayList<>();
            return JSON.parseArray(str,Long.class);
        }catch (Exception e){
            log.error("ConvertUtils StringToLongList Exception",e);
            return new ArrayList<>();
        }
    }

    public static String LongListToString(List<Long> list){
        try {
            return JSON.toJSONString(list);
        }catch (Exception e){
            log.error("ConvertUtils LongListToString Exception",e);
            return null;
        }
    }

    public static Date StringToDate(String str){
        try {
            if (str == null)return null;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
            return sdf.parse(str);
        }catch (Exception e){
            log.error("ConvertUtils StringToDate Exception",e);
            return null;
        }
    }

    public static String DateToString(Date date){
        try {
            if (date == null)return null;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
            return sdf.format(date);
        }catch (Exception e){
            log.error("ConvertUtils DateToString Exception",e);
            return null;
        }
    }

    public static LocalDateTime StringToLocalDateTime(String str){
        try {
            if (com.hssystem.utils.StringUtils.isNull(str))return null;
            DateTimeFormatter sdf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS");
            return LocalDateTime.parse(str,sdf);
        }catch (Exception e){
            log.error("ConvertUtils StringToLocalDateTime Exception",e);
            return LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        }
    }

    public static String LocalDateTimeToString(LocalDateTime localDateTime){
        try {
            if (localDateTime == null)return null;
            DateTimeFormatter sdf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS");
            return localDateTime.format(sdf);
        }catch (Exception e){
            log.error("ConvertUtils LocalDateTimeToString Exception",e);
            return null;
        }
    }

    public static Date StringToGpsDate(String str){
        try {
            if (str == null)return null;
            DateFormat format = new SimpleDateFormat("yyyyMMddHHmmss");
            return format.parse(str);
        }catch (Exception e){
            log.error("ConvertUtils StringToDate Exception",e);
            return null;
        }
    }

    public static Double locationToLongitude(String location){
        try {
            if (location == null || location.isEmpty())return null;
            Double value = Double.parseDouble(location.substring(0,location.length() - 1));
            if(location.endsWith("E"))return value;
            else if (location.endsWith("W"))return -value;
            return null;
        }catch (Exception e){
            log.error("ConvertUtils StrToLongitude Exception",e);
            return null;
        }
    }

    public static File multipartFileToFile(MultipartFile multipartFile){
        String originalFilename = multipartFile.getOriginalFilename();
        assert originalFilename != null;
        File file = new File(originalFilename);
        OutputStream out = null;
        try {
            out = new FileOutputStream(file);
            byte[] ss = multipartFile.getBytes();
            for (int i = 0; i < ss.length; i++) {
                out.write(ss[i]);
            }
        }catch (Exception e){
            log.error("ConvertUtils multipartFileToFile Exception",e);
        }finally {
            if (out != null){
                try {
                    out.close();
                } catch (Exception e){
                    e.printStackTrace();
                }
            }
        }
        return file;
    }

    public static Integer hexToInteger(String hex){
        try {
            if (com.hssystem.utils.StringUtils.isEmpty(hex))return null;
            return Integer.parseInt(hex,16);
        }catch (Exception e){
            log.error("ConvertUtils hexToInteger Exception",e);
            return null;
        }
    }

    public static String multipartFileToString(MultipartFile file){
        if (CheckUtils.checkMultipartFile(file))return null;
        BufferedReader reader = null;
        StringBuffer buffer = new StringBuffer();
        try {
            reader = new BufferedReader(new InputStreamReader(file.getInputStream()));
            String line = reader.readLine();
            while (StringUtils.hasLength(line)){
                buffer.append(line);
                buffer.append("\n");
                line = reader.readLine();
            }
        }catch (Exception e){
            log.error("ConvertUtils multipartFileToString Exception",e);
            return null;
        }
        finally {
            if (reader != null){
                try {
                    reader.close();
                }catch (Exception e){
                    return null;
                }
            }
        }
        return buffer.toString();
    }

}
