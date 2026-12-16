package com.hssystem.scheduled;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ScheduledFuture;

@Slf4j
public class ScheduledManage {

    public static Map<String, List<ScheduledFuture<?>>> scheduledFutureMap = new HashMap<>();


    public static void setScheduled(String key, List<ScheduledFuture<?>> scheduledFutureList) {
        scheduledFutureMap.put(key, scheduledFutureList);

    }

    public static void cancelScheduled(String key) {
        List<ScheduledFuture<?>> scheduledFutures = scheduledFutureMap.get(key);
        if (Objects.isNull(scheduledFutures)) {
            return;
        }
        for (ScheduledFuture<?> scheduledFuture : scheduledFutures) {
            try {
                scheduledFuture.cancel(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        scheduledFutureMap.remove(key);
    }


}
