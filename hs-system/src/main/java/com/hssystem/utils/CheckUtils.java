package com.hssystem.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Slf4j
public class CheckUtils {

    /**
     * 验证时间是否超时
     * @param sTime
     * @param eTime
     * @param outNum
     * @return
     */
    public static Boolean checkTimeOut(Date sTime,Date eTime,Long outNum){
        try {
            if (Objects.isNull(sTime) || Objects.isNull(eTime) || Objects.isNull(outNum))return false;
            return (eTime.getTime() - sTime.getTime()) > outNum;
        }catch (Exception e){
            log.error("CheckUtils checkTimeOut Exception",e);
            return true;
        }
    }

    public static Boolean checkMultipartFile(MultipartFile file) {
        try {
            return file.isEmpty() || file.getSize() == 0;
        } catch (Exception e) {
            log.error("CheckUtils checkMultipartFile Exception",e);
            return true;
        }

    }

    public static Boolean checkSuffix(String fileName) {
        if (fileName == null || fileName.equals(""))return true;
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1);
        List<String> suffixList = Arrays.asList("xml");
        if (!suffixList.contains(extension.toLowerCase())) return true;
        return false;
    }

    public static Boolean checkIntegerList(List<Integer> list1,List<Integer> list2){
        if (list1 == null || list2 == null)return false;
        if (list1.size() != list2.size())return false;
        list1 = new ArrayList<>(list1);
        list2 = new ArrayList<>(list2);
        Collections.sort(list1);
        Collections.sort(list2);
        return list1.equals(list2);
    }
}
