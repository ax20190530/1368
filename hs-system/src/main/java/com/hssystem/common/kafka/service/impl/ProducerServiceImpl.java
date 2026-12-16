package com.hssystem.common.kafka.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hssystem.common.enums.PayloadType;
import com.hssystem.common.kafka.model.*;
import com.hssystem.common.kafka.service.ProducerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Random;

import static com.hssystem.common.constant.KafkaConstants.*;
import static com.hssystem.utils.FastJsonUtil.fastJsonToString;

@Service
@Slf4j
public class ProducerServiceImpl implements ProducerService {

    @Resource
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public Boolean sendMessageByTop(String top,String message) {
        try {
            kafkaTemplate.send(top, message);
            return true;
        } catch (Exception e) {
            log.error("发送消息到Kafka失败！主题：{}", top);
            return false;
        }
    }

    @Override
    public Boolean command(Producer producer) {
        try {
            if (producer.getTopic() == null || producer.getKey() == null || producer.getMessage() == null)return false;
            log.info(producer.toString());
            kafkaTemplate.send(producer.getTopic(),producer.getKey(), producer.getMessage());
            return true;
        }catch (Exception e){
            log.error("Kafka Command Exception", e);
            return false;
        }
    }

    @Override
    public Boolean commandControlChannel(ControlChannel controlChannel) {
        RecordStructure structure = new RecordStructure();
        structure.setPayloadType(COMMAND_CONTROL_CHANNEL);
        structure.setSendTime(DEFAULT_LONG_VALUE);
        structure.setSerialNum(DEFAULT_INTEGER_VALUE);
        structure.setData(controlChannel);
        Producer producer = new Producer();
        producer.setTopic(TOPIC_COMMAND);
        producer.setKey(FPGA_COMMAND_KEY);
        producer.setMessage(fastJsonToString(structure));
        return command(producer);
    }

    @Override
    public Boolean commandControlSpotBeam(ControlSpotBeam controlSpotBeam) {
        RecordStructure structure = new RecordStructure();
        structure.setPayloadType(COMMAND_CONTROL_SPOTBEAM);
        structure.setSendTime(DEFAULT_LONG_VALUE);
        structure.setSerialNum(DEFAULT_INTEGER_VALUE);
        structure.setData(controlSpotBeam);
        Producer producer = new Producer();
        producer.setTopic(TOPIC_COMMAND);
        producer.setKey(FPGA_COMMAND_KEY);
        producer.setMessage(fastJsonToString(structure));
        return command(producer);
    }

    @Override
    public Boolean commandAttackMode(AttackMode attackMode) {
        RecordStructure structure = new RecordStructure();
        structure.setPayloadType(COMMAND_ATTACK_MODE);
        structure.setSendTime(DEFAULT_LONG_VALUE);
        structure.setSerialNum(DEFAULT_INTEGER_VALUE);
        structure.setData(attackMode);
        Producer producer = new Producer();
        producer.setTopic(TOPIC_COMMAND);
        producer.setKey(ATTACK_KEY);
        producer.setMessage(fastJsonToString(structure));
        return command(producer);
    }

    @Override
    public Boolean commandStation(StationConfig stationConfig) {
        RecordStructure structure = new RecordStructure();
        structure.setPayloadType(STATION_CONFIG);
        structure.setSendTime(DEFAULT_LONG_VALUE);
        structure.setSerialNum(DEFAULT_INTEGER_VALUE);
        structure.setData(stationConfig);
        Producer producer = new Producer();
        producer.setTopic(TOPIC_COMMAND);
        producer.setKey(FPGA_COMMAND_KEY);
        producer.setMessage(fastJsonToString(structure));
        return command(producer);
    }

    @Override
    public Boolean commandSafetyParam(SimulateUserParamResp resp) {
        RecordStructure structure = new RecordStructure();
        structure.setPayloadType(ATTACK_2_USER_PARAM_RESP);
        structure.setSendTime(DEFAULT_LONG_VALUE);
        structure.setSerialNum(DEFAULT_INTEGER_VALUE);
        structure.setData(resp);
        Producer producer = new Producer();
        producer.setTopic(TOPIC_COMMAND);
        producer.setKey(ATTACK_KEY);
        producer.setMessage(fastJsonToString(structure));
        return command(producer);
    }

    @Override
    public Boolean commandFFT(FFTConfig fftConfig) {
        RecordStructure structure = new RecordStructure();
        structure.setPayloadType(FFT_CHANNEL_SELECT);
        structure.setSendTime(DEFAULT_LONG_VALUE);
        structure.setSerialNum(DEFAULT_INTEGER_VALUE);
        structure.setData(fftConfig);
        Producer producer = new Producer();
        producer.setTopic(TOPIC_COMMAND);
        producer.setKey(FPGA_COMMAND_KEY);
        producer.setMessage(fastJsonToString(structure));
        return command(producer);
    }

    @Override
    public Boolean commandTask(SendTask task) {
        RecordStructure structure = new RecordStructure();
        structure.setPayloadType(COMMAND_TASK);
        structure.setSendTime(DEFAULT_LONG_VALUE);
        structure.setSerialNum(DEFAULT_INTEGER_VALUE);
        structure.setData(task);
        Producer producer = new Producer();
        producer.setTopic(TOPIC_COMMAND);
        producer.setKey(ATTACK_KEY);
        producer.setMessage(fastJsonToString(structure));
        return command(producer);
    }

    @Override
    public Boolean commandFPGADaTa(FPGADataSaveInfo fpgaDataSaveInfo) {
        RecordStructure structure = new RecordStructure();
        structure.setPayloadType(PayloadType.PAYLOAD_TYPE_FPGA_DATA_SAVE.getType());
        structure.setSendTime(System.currentTimeMillis());
        structure.setSerialNum(new Random().nextInt(1000));
        structure.setData(fpgaDataSaveInfo);
        Producer producer = new Producer();
        producer.setTopic(TOPIC_COMMAND);
        producer.setKey(FPGA_COMMAND_KEY);
        try {
            ObjectMapper mapper = new ObjectMapper();
            producer.setMessage(mapper.writeValueAsString(structure));
//            log.info(producer.getTopic() + " | " + producer.getKey() + " | " + producer.getMessage());
        }catch (Exception e){
            e.printStackTrace();
        }
        return command(producer);
    }

    @Override
    public Boolean commandBearTypeData(BearTypeDataSendInfo bearTypeDataSendInfo) {
        RecordStructure structure = new RecordStructure();
        structure.setPayloadType(PayloadType.PAYLOAD_TYPE_SEND_BEAR_TYPE_DATA.getType());
        structure.setSendTime(System.currentTimeMillis());
        structure.setSerialNum(new Random().nextInt(1000));
        structure.setData(bearTypeDataSendInfo);
        Producer producer = new Producer();
        producer.setTopic(TOPIC_COMMAND);
        producer.setKey(ATTACK_KEY);
        producer.setMessage(fastJsonToString(structure));
//        log.info(producer.getTopic() + " | " + producer.getKey() + " | " + producer.getMessage());
        return command(producer);
    }

    @Override
    public boolean publishCommand(String topic, String key, PayloadType payloadType,  Object payload) {
        RecordStructure structure = new RecordStructure();
        structure.setPayloadType(payloadType.getType());
        structure.setSendTime(System.currentTimeMillis());
        structure.setSerialNum(new Random().nextInt(1000));
        structure.setData(payload);
        Producer producer = new Producer();
        producer.setTopic(topic);
        producer.setKey(key);
        producer.setMessage(fastJsonToString(structure));
//        log.info(producer.getTopic() + " | " + producer.getKey() + " | " + producer.getMessage());
        return command(producer);
    }


}
