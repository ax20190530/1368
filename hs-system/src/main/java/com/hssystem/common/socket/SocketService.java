package com.hssystem.common.socket;

import com.hssystem.common.socket.impl.SocketServiceImpl;
import com.hssystem.model.sysUser.BatData;
import com.hssystem.model.sysUser.FftData;
import com.hssystem.model.sysUser.GPSData;
import com.hssystem.model.sysUser.TcpInput;
import com.hssystem.service.bgan.DeviceLocationService;
import com.hssystem.service.sysUser.FftService;
import com.hssystem.service.sysUser.SysFpgaChannelConfigService;
import com.hssystem.service.sysUser.TcpInputService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Objects;

import static com.hssystem.common.constant.LoggerConstants.SYS_OTHER;
import static com.hssystem.common.constant.SocketConstants.*;

@Service
@Slf4j
public class SocketService implements SocketServiceImpl {

    Logger logger = LoggerFactory.getLogger(SYS_OTHER);

    @Resource(name = "threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource
    private TcpInputService tcpInputService;

    @Resource
    private SysFpgaChannelConfigService sysFpgaChannelConfigService;


    @Resource
    private DeviceLocationService deviceLocationService;


    @Value("${tcp.receive.tcp-service-port}")
    private Integer tcpServicePort;

    @Resource
    private FftService fftService;

    public Socket socket = null;

    public Short commandNum = 0;

    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

    // 写入数据
    public void writeSocket(byte[] bytes) {

        if (checkSocket(socket)) {
            log.error("发送数据失败！不存在socket连接!");
            throw new RuntimeException("不存在socket连接！");
        }
        try {
            OutputStream outputStream = socket.getOutputStream();
            ByteArrayInputStream bi = new ByteArrayInputStream(bytes);
            int len;
            byte[] buf = new byte[10240];
            while ((len = bi.read(buf)) != -1) {
                outputStream.write(buf, 0, len);
            }
            this.commandNum++;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public Short getCommandNum() {
        return this.commandNum;
    }

    /**
     * byte转16进制字符串
     */
    private static String byteToString(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        String hexString;
        for (int i = 0; i < bytes.length; i++) {
            //toHexString方法用于将16进制参数转换成无符号整数值的字符串
            //与0xFF做与运算，消除byte符号位为负数带来的影响
            String hex = Integer.toHexString(0xFF & bytes[i]);
            if (hex.length() == 1) {
                sb.append("0");//当16进制为个位数时，在前面补0
            }
            sb.append(hex);//将16进制加入字符串
//            if (i < bytes.length - 1) {
//                sb.append(" ");
//            }
        }
        hexString = sb.toString();
        hexString = hexString.toUpperCase();
//        log.info("接收数据：{}，数据长度：{}", hexString, bytes.length);
        return hexString;
    }

    /**
     * 16进制字符串输出16进制Byte[]数据
     * lFreqBand.getName() : AA BB CC
     *
     * @param stringH16
     */
    public static byte[] outputBy16H(String stringH16) {
        String[] s = stringH16.split(" ");
        byte[] bytes = new byte[s.length];
        for (int k = 0; k < s.length; k++) {
            bytes[k] = (byte) Integer.parseInt(s[k], 16);
        }
        return bytes;
    }


//    private byte[] groupByte(byte[] messageByte, Integer type) {

//        Integer length = 2 + 1 + 4 + 32 + messageByte.length + 2;
//        // 数据长度Byte
//        byte[] lengthByte = ByteBuffer.allocate(4).putInt(length).array();
//        // 数据头
//        byte[] heartBytes = outputBy16H(heart);
//        // 命令字
//        byte[] typeByte = outputBy16H(type.toString());
//        // md5数据
//        byte[] md5Byte = ByteBuffer.allocate(32).array();
//        // 数据尾
//        byte[] endBytes = outputBy16H(end);
//
//        byte[] bytes = new byte[length];
//        try {
//            ByteArrayOutputStream byteArray = new ByteArrayOutputStream();
//            byteArray.write(heartBytes);
//            byteArray.write(lengthByte);
//            byteArray.write(typeByte);
//            byteArray.write(md5Byte);
//            byteArray.write(messageByte);
//            byteArray.write(endBytes);
//            bytes = byteArray.toByteArray();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return bytes;
//    }

    /**
     * 初始化
     */
    @PostConstruct
    private void init() {
        threadPoolTaskExecutor.execute(() -> {
            log.info("TCP服务端启动成功！,开始监听 -> 端口:{}", tcpServicePort);
            try (ServerSocket serverSocket = new ServerSocket(tcpServicePort)) {
                while (true) {
                    socket = serverSocket.accept();
                    log.info("监听到tcp客户端连接成功！端口号：{}", socket.getPort());
                    socket.setOOBInline(true);
                    try {
                        threadPoolTaskExecutor.execute(() -> {
                            this.read(socket);
                        });
                    } catch (Exception e) {
                        socket = null;
                    }


                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
    // AAAA0000000A0201BBBB

    /**
     * 数据读取
     */
    private void read(Socket loadSocket) {
        // 取1024为一包数据
        byte[] recvBuf = new byte[1024];

        try {
            while (true) {
                InputStream inputStream = loadSocket.getInputStream();
                int read = inputStream.read(recvBuf);
                if (read == -1) break;
                buffer.write(recvBuf, 0, read);

                byte[] data = buffer.toByteArray();

//                logger.info("read||data=======》{}",byteToString(data));

                int index = 0;

                while (index <= data.length - 4) {
                    int header = ((data[index + 3] & 0xFF) << 24) |
                            ((data[index + 2] & 0xFF) << 16) |
                            ((data[index + 1] & 0xFF) << 8) |
                            (data[index] & 0xFF);

                    if (header != HEADER) index++;
                    else {
                        if (index + FRAME_LENGTH > data.length) break;
                        else {
                            byte[] frame = Arrays.copyOfRange(data, index, index + FRAME_LENGTH);
                            handleFrame(frame);
                            index += FRAME_LENGTH;
                        }
                    }
                }

                byte[] remaining = Arrays.copyOfRange(data, index, data.length);
                buffer.reset();
                buffer.write(remaining);
            }
        } catch (Exception e) {
            log.info("TCP客户端断开连接！");
            e.printStackTrace();
        }
    }

    /**
     * 数据入库
     *
     * @param frame
     */
    private void handleFrame(byte[] frame) {
        short type = ByteBuffer.wrap(frame, 8, 2).order(ByteOrder.LITTLE_ENDIAN).getShort();
//        logger.info("handleFrame||type=======》{}frame=======》{}",type,byteToString(frame));
        if (BAT_ISSUE_RESULT_TYPE == type) {
//            this.handleTcpInput((int) type, byteToString(frame));
            sysFpgaChannelConfigService.handleFPGAProcess(BatData.fromHexString(frame));
        } else if (GPS_REPORT_TYPE == type) {
//            this.handleTcpInput((int) type, byteToString(frame));
            deviceLocationService.handleDeviceLocation(GPSData.fromHexString(frame));
        } else if (FFT_REPORT_TYPE == type) {
            fftService.handleFftData(FftData.fromHexString(frame));
        }
    }

    private void handleTcpInput(Integer type, String data) {
        TcpInput tcpInput = new TcpInput();
        tcpInput.setType(type);
        tcpInput.setInputData(data);
        tcpInputService.save(tcpInput);
    }

    /**
     * 统计在字符串中出现的次数
     *
     * @param inputString
     * @param substring
     * @return
     */
    private int countSubstrings(String inputString, String substring) {
        int index = 0;
        int count = 0;
        while ((index = inputString.indexOf(substring, index)) != -1) {
            count++;
            index += substring.length();
        }
        return count;
    }


    /**
     * 检测socket是否断开 true-断开
     *
     * @param socket
     * @return
     */
    private boolean checkSocket(Socket socket) {
        try {
            if (Objects.nonNull(socket)) {
                socket.sendUrgentData(0X01);
                return false;
            }
            return true;
        } catch (Exception e) {
            return true;
        }
    }
}
