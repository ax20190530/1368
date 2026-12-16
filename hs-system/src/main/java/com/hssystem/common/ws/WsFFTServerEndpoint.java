package com.hssystem.common.ws;

import com.alibaba.fastjson.JSONObject;
import com.hssystem.common.kafka.model.FFTConfig;
import com.hssystem.common.kafka.service.ProducerService;
import com.hssystem.config.FFTDataConfig;
import com.hssystem.config.MyEndpointConfig;
import com.hssystem.dto.system.FftDataDTO;
import com.hssystem.model.sysUser.FftSetting;
import com.hssystem.service.sysUser.FftService;
import com.hssystem.service.sysUser.SysConfigService;
import com.hssystem.utils.BeanUtils;
import com.hssystem.utils.FastJsonUtil;
import com.hssystem.utils.JacksonUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.hssystem.common.constant.ConfigKeyConstants.FFT_SETTING_CONFIG;
import static com.hssystem.common.constant.FftConstants.*;

@ServerEndpoint(value = "/fft", configurator = MyEndpointConfig.class)
@Component
@Slf4j
public class WsFFTServerEndpoint {

    private final static Map<Float, Float> maxFFT = new ConcurrentSkipListMap<>();
    private final static Map<Float, Float> avgFFT = new ConcurrentSkipListMap<>();
    private final static Map<Float, Float> minFFT = new ConcurrentSkipListMap<>();
    private final static Map<Float, Float> currentFFT = new ConcurrentSkipListMap<>();


    public static FftSetting FFTSETTING;

    private static Integer tIndex = 0;

    private static Session FFT_SESSION = null;

    private static Boolean ONLINE = false;

    @Autowired
    private FftService fftService;

    @Autowired
    private SysConfigService sysConfigService;

    @Autowired
    private ProducerService producerService;

    @Autowired
    private FFTDataConfig fftDataConfig;

    private static Integer fftCenterFreq;
    private static Integer fftBandwidth;


    /**
     * 构造方法
     */
    @PostConstruct
    public void init() {
        fftBandwidth = fftDataConfig.getFftBandwidth();
        fftCenterFreq = fftDataConfig.getFftCenterFreq();
    }

    /**
     * 连接成功
     *
     * @param session
     */
    @OnOpen
    public void onOpen(Session session) {
        try {
            FFT_SESSION = session;
            FFTSETTING = new FftSetting().initFftSetting(session.getId());
            ONLINE = true;
            sendStringMessage(sendJsonToString(1, FFTSETTING, null, null), true);
            //发送启动指令
            fftStartAndStop(FFT_START);
        } catch (Exception e) {
            log.error("WsFFTServerEndpoint onOpen Exception", e);
        }
    }


    public static Boolean isOnline() {
        return ONLINE;
    }

    /**
     * 连接关闭
     */
    @OnError
    public void onError(Session session, Throwable e) {
        log.error(e.getMessage(), e);
    }

    /**
     * 接收到消息
     *
     * @param message
     */
    @OnMessage
    public void onMessage(String message) {
        try {
            FftSetting fftSetting = JSONObject.parseObject(message, FftSetting.class);
            //发送通道指令
            if (fftSetting.getChannelNo() != FFTSETTING.getChannelNo()) {
                producerService.commandFFT(new FFTConfig(fftSetting.getChannelNo()));
            }
            FFTSETTING = fftSetting;
            maxFFT.clear();
            avgFFT.clear();
            minFFT.clear();
            currentFFT.clear();
            log.info("WsFFTServerEndpoint onMessage String {}", message);
        } catch (Exception e) {
            log.error("WsFFTServerEndpoint onMessage String Exception", e);
        }
    }

    public static void sendStringMessage(String message, Boolean logSwitch) {
        try {
            if (logSwitch) log.info("sendStringMessage:{}", message);
            if (Objects.isNull(FFT_SESSION)) return;
            if (!FFT_SESSION.isOpen() || !ONLINE) return;
            FFT_SESSION.getAsyncRemote().sendText(message);
        } catch (Exception e) {
        }
    }

    public static String sendJsonToString(Integer code, Object data, String level, String msg) {
        Map<String, Object> map = new HashMap<>();
        map.put("type", code);
        map.put("data", data);
        map.put("level", level);
        map.put("msg", msg);
        return JacksonUtils.toJson(map);
    }

    @Data
    public static class SendObject {
        private Integer code;//前端根据code进行switch case
        private Object data;
        private String level;//message等级
        private String message;//message内容
    }

    public void fftStartAndStop(Integer key) {
        FftDataDTO dto = new FftDataDTO();
        dto.setFftReqNum(FFTSETTING.getChannelNo());
        dto.setFftOutput(key);
        dto.setOutputInterval(FFTSETTING.getOutputInterval());
        fftService.setting(dto);
        if (FFT_START.equals(key)) producerService.commandFFT(new FFTConfig(FFTSETTING.getChannelNo()));
    }

    /**
     * 连接关闭
     */
    @OnClose
    public void onClose() {
        log.info("连接关闭" + FFT_SESSION.getId());
        FFT_SESSION = null;
        ONLINE = false;
        //发送停止指令
        fftStartAndStop(FFT_STOP);
    }

    //    @Scheduled(fixedRate = 40)
    public static void startSending() {
        Map<String, Object> data = new HashMap<>();
        Stream<Map.Entry<Float, Float>> maxFFTStream = maxFFT.entrySet().stream();
        Stream<Map.Entry<Float, Float>> minFFTStream = minFFT.entrySet().stream();
        Stream<Map.Entry<Float, Float>> avgFFTStream = avgFFT.entrySet().stream();
        Stream<Map.Entry<Float, Float>> currentFFTStream = currentFFT.entrySet().stream();

        if (FFTSETTING.getPushMinFFT()){
            List<List<Float>> resultMinFFT = minFFTStream
                    .sorted(Map.Entry.comparingByKey())
                    .map(e -> Arrays.asList(e.getKey(), e.getValue()))
                    .collect(Collectors.toList());
            data.put("minFFT", resultMinFFT);
        }
        if (FFTSETTING.getPushMaxFFT()){
            List<List<Float>> resultMaxFFT = maxFFTStream
                    .sorted(Map.Entry.comparingByKey())
                    .map(e -> Arrays.asList(e.getKey(), e.getValue()))
                    .collect(Collectors.toList());
            data.put("maxFFT", resultMaxFFT);
        }
        if (FFTSETTING.getPushAvaFFT()){
            List<List<Float>> resultAvgFFT = avgFFTStream
                    .sorted(Map.Entry.comparingByKey())
                    .map(e -> Arrays.asList(e.getKey(), e.getValue()))
                    .collect(Collectors.toList());
            data.put("avgFFT", resultAvgFFT);
        }

        List<List<Float>> resultCurrentFFT = currentFFTStream
                .sorted(Map.Entry.comparingByKey())
                .map(e -> Arrays.asList(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
        data.put("currentFFT", resultCurrentFFT);
        if (tIndex < 5) tIndex++;
        else {
            data.put("timestamp", new Date().getTime());
            tIndex = 1;
        }
        sendStringMessage(sendJsonToString(10, data, null, null), false);
    }

    public static void handleFFT(byte[] fData) {
        int fLen = fData.length / 2;
        float[] value = new float[fLen];
        ByteBuffer byteBuffer = ByteBuffer.wrap(fData).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < fLen; i++) {
            short s = byteBuffer.getShort();
            int ns = 0;
            if (s < 0) ns = s + 65536;
            else ns = s;
            value[i] = 100.0f * (float) Math.log10((double) Math.abs(ns + 1e-6f) / fLen);
        }

        float[] filter = filter(FFTSETTING.getMinX(), FFTSETTING.getMaxX(), value);
        if (filter == null){
            return;
        }
        WsFFTServerEndpoint.compressAndUpdateFFT(filter, FFTSETTING.getCenterFreq() / 1000, FFTSETTING.getBandwidth() / 1000);
    }


    /**
     * 过滤X轴数据
     *
     * @param beginFreq 开始频点
     * @param endFreq   结束频点
     * @param fftData   FFT数据
     * @return
     */
    private static float[] filter(Integer beginFreq, Integer endFreq, float[] fftData) {
        // 按推送的FFT数据计算颗粒度
        float grainSize = (float) fftBandwidth / (fftData.length - 1);
        float minX = fftCenterFreq - (fftBandwidth / 2);
        Boolean min = false;
        int startIndex = 0;
        int endIndex = 0;
        // 计算坐标轴上的开始值以及结束值
        for (int i = 0; i < fftData.length; i++) {
            if (!min){
                if (grainSize * i + minX >= beginFreq){
                    // 记录最小值
                    startIndex = i;
                    min = true;
                }
                continue;
            }
            if (grainSize * i + minX >= endFreq || i == fftData.length - 1){
                // 记录最大值
                endIndex = i;
            }
        }
        float[] floats = Arrays.copyOfRange(fftData, startIndex, endIndex);
        return floats;
    }

    /**
     * 压缩并更新 FFT 分布图（线程安全）
     */
    public static void compressAndUpdateFFT(float[] spectrum, float centerFreq, float bandwidth) {
        int originalLength = spectrum.length;

        float startFreq = centerFreq - bandwidth / 2;
        float endFreq = centerFreq + bandwidth / 2;
        Integer granularity = FFTSETTING.getGranularity();
        // 每个新点对应一个频率
        for (int i = 0; i < granularity; i++) {
            float targetFreq = startFreq + i * (bandwidth / (granularity - 1));

            // 映射到原始频谱索引（假设 spectrum 是线性频率分布）
            float ratio = (float) i / (granularity - 1);
            float origIndex = ratio * (originalLength - 1);
            int x0 = (int) Math.floor(origIndex);
            int x1 = Math.min(x0 + 1, originalLength - 1);
            float t = origIndex - x0;

            // 线性插值
            float interpolated = (1 - t) * spectrum[x0] + t * spectrum[x1];

            // 更新 currentFFT
            currentFFT.put(targetFreq, interpolated);

            // 更新 avgFFT
            Float maxMerge = null;
            Float minMerge = null;

            if (FFTSETTING.getPushMinFFT() || FFTSETTING.getPushAvaFFT()){
                // 更新 minFFT
                minMerge = minFFT.merge(targetFreq, interpolated, Math::min);
            }
            if (FFTSETTING.getPushMaxFFT()  || FFTSETTING.getPushAvaFFT()){
                // 更新 maxFFT
                maxMerge = maxFFT.merge(targetFreq, interpolated, Math::max);
            }
            if (FFTSETTING.getPushAvaFFT()){
                float value = (maxMerge + minMerge) / 2f;
                avgFFT.put(targetFreq, value);
            }
        }
        startSending();
    }

//    @Scheduled(fixedRate = 25)
//    public void generate() {
//        float[] demoData = new float[32768];
//        for (int i = 0; i < demoData.length; i++) {
//            demoData[i] = ThreadLocalRandom.current().nextInt(-50, -29);
//        }
//        int index = ThreadLocalRandom.current().nextInt(0, 32768);
//        demoData[index] = ThreadLocalRandom.current().nextInt(50, 101);
//        compressAndUpdateFFT(demoData, 1633500000 / 1000, 8000);
//    }

}
