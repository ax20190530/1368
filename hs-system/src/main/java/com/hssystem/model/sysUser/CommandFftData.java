package com.hssystem.model.sysUser;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

@Data
@Slf4j
public class CommandFftData {

    private Integer head = 0x1BD1ED21;//包头 4字节
    private Short commandLen = 1024;//包长 2字节
    private Short commandNum = 0;//包计数 2字节
    private Short commandType = 0x05;//包类型 2字节
    private int fftReqNum;//FFT请求编号 1字节
    private int fftOutput;//FFT输出(0-关闭FFT输出 1-打开FFT输出) 1字节
    private Integer outputInterval;//FFT输出时间间隔(毫秒) 4字节

    public CommandFftData(Short commandNum,Integer fftReqNum, Integer fftOutput, Integer outputInterval){
        this.commandNum = commandNum;
        this.fftReqNum = fftReqNum;
        this.fftOutput = fftOutput;
        this.outputInterval = outputInterval;
    }


    public byte[] toByteArray(){
        try {

            ByteBuffer buffer = ByteBuffer.allocate(this.commandLen).order(ByteOrder.LITTLE_ENDIAN);

            buffer.putInt(this.head);
            buffer.putShort(this.commandLen);
            buffer.putShort(this.commandNum);
            buffer.putShort(this.commandType);
            buffer.put((byte) this.fftReqNum);
            buffer.put((byte) this.fftOutput);
            buffer.putInt(this.outputInterval);

            //剩余部分补零
            buffer.put(new byte[this.commandLen - buffer.position()]);

            return buffer.array();
        }catch (Exception e){
            return null;
        }
    }
}
