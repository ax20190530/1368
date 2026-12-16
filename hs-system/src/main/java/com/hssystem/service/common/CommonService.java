package com.hssystem.service.common;

import com.hssystem.model.common.BatchControlChannel;
import com.hssystem.model.system.RedisInfo;

import java.util.List;

public interface CommonService{

    Long getTime();

    void removeRedis(String key);

    RedisInfo getRedisInfo();

    String clearAllRedisData();

    void batchCommandControlChannel(List<BatchControlChannel> channels);
}
