package com.hssystem.service.sysUser.impl;

import com.hssystem.common.socket.SocketService;
import com.hssystem.common.ws.WsFFTServerEndpoint;
import com.hssystem.dto.system.FftDataDTO;
import com.hssystem.model.sysUser.CommandFftData;
import com.hssystem.model.sysUser.FftData;
import com.hssystem.service.sysUser.FftService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import java.io.ByteArrayOutputStream;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-08-30
 */
@Slf4j
@Service
public class FftServiceImpl implements FftService {


    @Resource
    private SocketService socketService;

    private int serialNum = -1;//FFT序列号(用于判断是否为一组FFT数据)

    public Boolean IS_START = false;//是否开始

    public int SIGN_START = 0;//开始包
    public int SIGN_END = 2;//结束包

    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

    @Override
    public void setting(FftDataDTO dto) {
        CommandFftData commandFftData = new CommandFftData(socketService.getCommandNum(), dto.getFftReqNum(), dto.getFftOutput(), dto.getOutputInterval());
        socketService.writeSocket(commandFftData.toByteArray());
    }

    @Override
    public void handleFftData(FftData fftData) {
        try {
            if (SIGN_START == fftData.getDataSignPosition()) {
                IS_START = true;
                serialNum = fftData.getFftSerialNum();
            }
            if (!IS_START || fftData.getFftSerialNum() != serialNum) return;
            buffer.write(fftData.getFData(), 0, fftData.getFData().length);
            if (SIGN_END == fftData.getDataSignPosition()) {
                byte[] fData = buffer.toByteArray();
                if (fData.length >= fftData.getAllDataLen()) {
                    WsFFTServerEndpoint.handleFFT(fData);
                    IS_START = false;
                    buffer.reset();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
