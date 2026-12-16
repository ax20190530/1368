package com.hssystem.model.sysUser;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

@Data
@Slf4j
public class BatData {

    private int head;//包头 4字节
    private short commandLen;//包长 2字节
    private short commandNum;//包计数 2字节
    private short commandType;//包类型 2字节
    private int commandResult;//替换结果（0-失败，1-成功） 1字节
    private int fileId;//文件ID 1字节
    private int fileNameLen;//文件名长度 1字节
    private String fileName;//文件名

    public static BatData fromHexString(byte[] data) {
        try {
            // 创建一个 ByteBuffer 来帮助解析字节数组
            ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
            BatData batData = new BatData();

            // 解析各个字段
            batData.setHead(buffer.getInt());            // 4 字节
            batData.setCommandLen(buffer.getShort());    // 2 字节
            batData.setCommandNum(buffer.getShort());    // 2 字节
            batData.setCommandType(buffer.getShort());   // 2 字节

            batData.setCommandResult(buffer.get());      // 1 字节
            batData.setFileId(buffer.get());             // 1 字节
            batData.setFileNameLen(buffer.get());        // 1 字节

            byte[] fileNameBytes = new byte[Byte.toUnsignedInt((byte) batData.fileNameLen)];
            buffer.get(fileNameBytes);

            batData.setFileName(new String(fileNameBytes, StandardCharsets.UTF_8));
            return batData;
        }catch (Exception e){
            log.error("BatData FROMHEXSTRING EXCEPTION",e);
            return null;
        }
    }

}
