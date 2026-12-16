package com.hssystem.service.common.impl;
import com.hssystem.common.kafka.model.ControlChannel;
import com.hssystem.common.kafka.service.ProducerService;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.model.common.BatchControlChannel;
import com.hssystem.model.system.RedisInfo;
import com.hssystem.service.common.CommonService;
import lombok.extern.slf4j.Slf4j;
import org.apache.velocity.runtime.directive.Foreach;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import static com.hssystem.common.constant.CommonConstants.*;
import static com.hssystem.common.constant.RedisConstants.*;

@Service
@Slf4j
public class CommonServiceImpl implements CommonService {

    @Resource
    RedisCache redisCache;

    @Resource
    ProducerService producerService;

    @Override
    public Long getTime() {
        // return new Date().getTime();
        return System.currentTimeMillis();
    }

    @Override
    public void removeRedis(String key) {
        Collection<String> keys = redisCache.keys(key.concat(REDIS_COLON).concat(REDIS_ASTERISK));
        redisCache.deleteObject(keys);
    }

    @Override
    public RedisInfo getRedisInfo() {
        return null;
    }

    @Override
    public String clearAllRedisData() {
        if (redisCache.deleteAll())return CLEAR_ALL_REDIS_DATA_SUCCESS;
        else return CLEAR_ALL_REDIS_DATA_FAIL;
    }

    @Override
    public void batchCommandControlChannel(List<BatchControlChannel> channels) {
        for (BatchControlChannel channel: channels) {
            ControlChannel controlChannel = new ControlChannel();
            if (channel.getBearType() == 13) controlChannel = this.getFwdWideChannel();
            if (channel.getBearType() == 15) controlChannel = this.getFwdNarrowChannel();
            if (channel.getBearType() == 0) controlChannel = this.getRetWideChannel();
            if (channel.getBearType() == 1) controlChannel = this.getRetNarrowChannel();
            Integer startChannelNo = channel.getStartChannelNo();
            Integer channelNum = channel.getChannelNum();

            for (int i = 0; i < channelNum; i++) {
                controlChannel.setChannalNo(i + startChannelNo);
                controlChannel.setFrequency(channel.getFrequency());
                producerService.commandControlChannel(controlChannel);
                try {
                    Thread.sleep(100);
                }catch (InterruptedException e){
                    e.printStackTrace();
                }
            }
        }
    }

    public ControlChannel getFwdWideChannel(){
        ControlChannel controlChannel = this.getChannel();
        controlChannel.setBearType(13);
        return controlChannel;
    }
    public ControlChannel getFwdNarrowChannel(){
        ControlChannel controlChannel = this.getChannel();
        controlChannel.setBearType(15);
        return controlChannel;
    }
    public ControlChannel getRetWideChannel(){
        ControlChannel controlChannel = this.getChannel();
        controlChannel.setBearType(0);
        return controlChannel;
    }
    public ControlChannel getRetNarrowChannel(){
        ControlChannel controlChannel = this.getChannel();
        controlChannel.setBearType(1);
        return controlChannel;
    }

    public ControlChannel getChannel(){
        ControlChannel controlChannel = new ControlChannel();
        controlChannel.setDaopu(0);
        controlChannel.setGain(10);
        controlChannel.setADChannalNo(0);
        controlChannel.setBeamId(0);
        controlChannel.setPriority(3);
        return controlChannel;
    }
}
