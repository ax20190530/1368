package com.hssystem.model.sysUser;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.text.SimpleDateFormat;
import java.util.Date;

@Data
@Slf4j
public class GPSData {

    private int mHead;
    private short mCommandLen;
    private short mCommandNum;
    private short mCommandType;
    private short mYear;
    private int mMonth;
    private int mDay;
    private int mHour;
    private int mMin;
    private int mSec;
    private float mLongitude;
    private float mLatitude;
    private float mAltitude;
    private Date satelliteTime;

    public static GPSData fromHexString(byte[] data) {
        try {
            // 创建一个 ByteBuffer 来帮助解析字节数组
            ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
            GPSData gpsData = new GPSData();

            // 解析各个字段
            gpsData.setMHead(buffer.getInt());                // 4 字节
            gpsData.setMCommandLen(buffer.getShort());        // 2 字节
            gpsData.setMCommandNum(buffer.getShort());        // 2 字节
            gpsData.setMCommandType(buffer.getShort());       // 2 字节

            gpsData.setMYear(buffer.getShort());              // 2 字节
            gpsData.setMMonth(buffer.get());                  // 1 字节
            gpsData.setMDay(buffer.get());                    // 1 字节
            gpsData.setMHour(buffer.get());                   // 1 字节
            gpsData.setMMin(buffer.get());                    // 1 字节
            gpsData.setMSec(buffer.get());                    // 1 字节

            gpsData.setMLongitude(buffer.getFloat());         // 4 字节
            gpsData.setMLatitude(buffer.getFloat());          // 4 字节
            gpsData.setMAltitude(buffer.getFloat());          // 4 字节

            String strTime = gpsData.getMYear() + "-" + gpsData.getMMonth() + "-" + gpsData.getMDay() +" "+ gpsData.getMHour() + ":" + gpsData.getMMin() + ":" + gpsData.getMSec();

            gpsData.setSatelliteTime(stringToDate(strTime));  // yyyy-MM-dd HH:mm:ss
            return gpsData;
        }catch (Exception e){
            log.error("GPSDATA FROMHEXSTRING EXCEPTION",e);
            return null;
        }
    }

    // 辅助方法：将十六进制字符串转换为字节数组
    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4) + Character.digit(s.charAt(i + 1), 16));
        }
        return data;
    }

    public static Date stringToDate(String str){
        try {
            if (str == null)return null;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return sdf.parse(str);
        }catch (Exception e){
            log.error("GPSDATA STRINGTODATE EXCEPTION",e);
            return null;
        }
    }

}
