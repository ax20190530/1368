package com.hssystem.model.sysUser;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

@Data
@Slf4j
public class CommandBatData {

    private Integer head = 0x1BD1ED21;//包头 4字节
    private Short commandLen = 1024;//包长 2字节
    private Short commandNum = 0;//包计数 2字节
    private Short commandType = 0x01;//包类型 2字节
    private int fileId;//文件ID 1字节
    private int fileNameLen;//文件名长度 1字节
    private String fileName;//文件名
    private byte[] fileNameBytes;//文件名 1013字节

    public CommandBatData(Short commandNum,Integer fileId,String fileName){
        this.commandNum = commandNum;
        this.fileId = fileId;
        this.fileName = fileName;
        this.fileNameBytes = fileName.getBytes(StandardCharsets.UTF_8);
        this.fileNameLen = this.fileNameBytes.length;
    }


    public byte[] toByteArray(){
        try {

            ByteBuffer buffer = ByteBuffer.allocate(this.commandLen).order(ByteOrder.LITTLE_ENDIAN);

            buffer.putInt(this.head);
            buffer.putShort(this.commandLen);
            buffer.putShort(this.commandNum);
            buffer.putShort(this.commandType);
            buffer.put((byte) this.fileId);
            buffer.put((byte) this.fileNameLen);
            buffer.put(this.fileNameBytes);

            //剩余部分补零
            buffer.put(new byte[this.commandLen - buffer.position()]);

            return buffer.array();
        }catch (Exception e){
            return null;
        }
    }
}
