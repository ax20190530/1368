package com.hssystem.common.ws;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.OnClose;
import javax.websocket.OnError;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.ServerEndpoint;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

/**
 * 频谱分析 WebSocket 端点：连接后每秒推送一帧模拟 FFT 数据。
 * <p>
 * 协议与前端 hs-web-merge/src/components/Spectrum/spectrum-ws-worker.js 的解析逻辑对应：
 * 客户端发送 {"channelNo":0} 切换通道；服务端每帧下发
 * {"channelNo":0,"sequence":1,"timestampMs":1700000000000,
 *  "data":{"currentFFT":[[频率kHz,幅度dBm], ...]}}
 * 频率轴在连接内固定不变且严格递增，sequence 严格递增，timestampMs 不递减。
 * <p>
 * 开关：application.yml 中 hssystem.mock.enabled（由 MockMaintenanceTask 注入）
 */
@ServerEndpoint("/FFT")
@Component
@Slf4j
public class FftWebSocketEndpoint {

    /**
     * 造数开关，由 MockMaintenanceTask 按 hssystem.mock.enabled 设置
     */
    private static volatile boolean mockEnabled = false;

    /**
     * 频点数量
     */
    private static final int POINT_COUNT = 512;

    /**
     * 起始频率 1535MHz（单位 kHz）
     */
    private static final double START_FREQ_KHZ = 1535000D;

    /**
     * 起始频率 + 20MHz 带宽
     */
    private static final double STEP_FREQ_KHZ = 20000D / (POINT_COUNT - 1);

    /**
     * 固定频率轴，所有帧复用同一份数据，保证逐点相等
     */
    private static final double[] FREQUENCY_KHZ = buildFrequencyAxis();

    /**
     * 推送周期
     */
    private static final long PUSH_PERIOD_MILLIS = 1000L;

    /**
     * 模拟载波：相对位置（占全程比例）与峰值电平（dBm）
     */
    private static final double[] CARRIER_POS = {0.18D, 0.33D, 0.52D, 0.71D, 0.86D};
    private static final double[] CARRIER_LEVEL = {-62D, -58D, -55D, -66D, -70D};

    /**
     * 噪声底（dBm）与波形幅度（dB）
     */
    private static final double NOISE_FLOOR = -96.5D;
    private static final double NOISE_SWING = 1.2D;

    private static final Map<String, SessionState> STATES = new ConcurrentHashMap<>();

    private static final ScheduledExecutorService SCHEDULER = Executors.newScheduledThreadPool(2, new ThreadFactory() {
        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "fft-mock-push");
            thread.setDaemon(true);
            return thread;
        }
    });

    public static void setMockEnabled(boolean enabled) {
        mockEnabled = enabled;
    }

    @OnOpen
    public void onOpen(Session session) {
        SessionState state = new SessionState(session);
        STATES.put(session.getId(), state);
        if (!mockEnabled) {
            log.info("[FFT] 会话{}已连接，但模拟数据开关未开启（hssystem.mock.enabled=false），不推送频谱数据",
                    session.getId());
            return;
        }
        state.future = SCHEDULER.scheduleAtFixedRate(() -> pushFrame(state),
            PUSH_PERIOD_MILLIS, PUSH_PERIOD_MILLIS, TimeUnit.MILLISECONDS);
        log.info("[FFT] 会话{}已连接，开始推送模拟频谱数据", session.getId());
    }

    @OnClose
    public void onClose(Session session) {
        SessionState state = STATES.remove(session.getId());
        if (state != null) state.stop();
        log.info("[FFT] 会话{}已断开，停止推送", session.getId());
    }

    @OnError
    public void onError(Session session, Throwable e) {
        SessionState state = STATES.remove(session.getId());
        if (state != null) state.stop();
        log.warn("[FFT] 会话{}异常：{}", session.getId(), e.getMessage());
    }

    /**
     * 接收客户端通道切换指令 {"channelNo":0}
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        SessionState state = STATES.get(session.getId());
        if (state == null) return;
        try {
            JSONObject json = JSONObject.parseObject(message);
            Integer channelNo = json == null ? null : json.getInteger("channelNo");
            if (channelNo == null || (channelNo != 0 && channelNo != 1)) return;
            state.channelNo = channelNo;
        } catch (Exception e) {
            log.warn("[FFT] 通道切换消息解析失败：{}", message);
        }
    }

    /**
     * 推送一帧数据，会话不可用时停止该会话的定时任务
     */
    private void pushFrame(SessionState state) {
        Session session = state.session;
        if (session == null || !session.isOpen()) {
            state.stop();
            STATES.remove(session == null ? "" : session.getId());
            return;
        }
        try {
            long timestampMs = Math.max(state.lastTimestampMs, System.currentTimeMillis());
            state.lastTimestampMs = timestampMs;
            state.sequence++;

            JSONObject data = new JSONObject(true);
            data.put("currentFFT", buildSpectrum(state));

            JSONObject frame = new JSONObject(true);
            frame.put("channelNo", state.channelNo);
            frame.put("sequence", state.sequence);
            frame.put("timestampMs", timestampMs);
            frame.put("data", data);

            session.getBasicRemote().sendText(frame.toJSONString());
        } catch (Exception e) {
            log.warn("[FFT] 会话{}推送失败，停止推送：{}", session.getId(), e.getMessage());
            state.stop();
            STATES.remove(session.getId());
        }
    }

    /**
     * 噪声底 + 若干缓慢移动的载波，形成可见的瀑布纹理
     */
    private JSONArray buildSpectrum(SessionState state) {
        state.phase += 0.015D;
        JSONArray points = new JSONArray(POINT_COUNT);
        for (int i = 0; i < POINT_COUNT; i++) {
            double level = NOISE_FLOOR + state.random.nextGaussian() * NOISE_SWING;
            for (int c = 0; c < CARRIER_POS.length; c++) {
                // 载波中心小幅漂移，形成瀑布图上的斜纹
                double center = (CARRIER_POS[c] + 0.02D * Math.sin(state.phase + c)) * POINT_COUNT;
                double width = 4D + 2D * c;
                double offset = (i - center) / width;
                double carrierLevel = CARRIER_LEVEL[c] - 25D * offset * offset
                        - 2D * Math.sin(state.phase * 3D + c);
                if (carrierLevel > level) level = carrierLevel;
            }
            if (level < -110D) level = -110D;

            JSONArray point = new JSONArray(2);
            point.add(FREQUENCY_KHZ[i]);
            point.add(Math.round(level * 100D) / 100D);
            points.add(point);
        }
        return points;
    }

    private static double[] buildFrequencyAxis() {
        double[] axis = new double[POINT_COUNT];
        for (int i = 0; i < POINT_COUNT; i++) {
            // 保留两位小数，保证严格递增且逐点一致
            axis[i] = Math.round((START_FREQ_KHZ + i * STEP_FREQ_KHZ) * 100D) / 100D;
        }
        return axis;
    }

    /**
     * 单个连接的推送状态
     */
    private static class SessionState {
        private final Session session;
        private final Random random = new Random();
        private volatile int channelNo = 0;
        private long sequence = 0L;
        private long lastTimestampMs = 0L;
        private double phase = 0D;
        private ScheduledFuture<?> future;

        SessionState(Session session) {
            this.session = session;
        }

        void stop() {
            ScheduledFuture<?> current = future;
            if (current == null) return;
            current.cancel(false);
            future = null;
        }
    }
}
