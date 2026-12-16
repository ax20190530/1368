package com.hssystem.model.sysUser;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

@Data
@Slf4j
public class FftData {

    private int head = 0x1BD1ED21;//包头 4字节
    private short commandLen = 1024;//包长 2字节
    private short commandNum = 0;//包计数 2字节
    private short commandType = 0x15;//包类型 2字节
    private int fftReqNum;//FFT请求编号 1字节
    private int reserve;//保留 1字节
    private int fftSerialNum;//FFT序列号 4字节
    private int allDataLen;//数据长度 4字节
    private int nowDataLen;//数据长度 4字节
    private int dataSignPosition;//数据标志位(0-数据开始1-中间数据2-数据结束) 1字节
    private byte[] fData;//FFT数据

    public static FftData fromHexString(byte[] data) {
        try {
            // 创建一个 ByteBuffer 来帮助解析字节数组
            ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
            FftData fftData = new FftData();

            // 解析各个字段
            fftData.setHead(buffer.getInt());            // 4 字节
            fftData.setCommandLen(buffer.getShort());    // 2 字节
            fftData.setCommandNum(buffer.getShort());    // 2 字节
            fftData.setCommandType(buffer.getShort());   // 2 字节
            fftData.setFftReqNum(buffer.get());          // 1 字节
            fftData.setReserve(buffer.get());            // 1 字节
            fftData.setFftSerialNum(buffer.getInt());    // 4 字节
            fftData.setAllDataLen(buffer.getInt());      // 4 字节
            fftData.setNowDataLen(buffer.getInt());      // 4 字节
            fftData.setDataSignPosition(buffer.get());   // 1 字节

            byte[] fData = new byte[fftData.nowDataLen];
            buffer.get(fData);

            fftData.setFData(fData);
            return fftData;
        }catch (Exception e){
            log.error("FftData FROMHEXSTRING EXCEPTION",e);
            return null;
        }
    }

}
