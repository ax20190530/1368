package com.hssystem.common.enums;

import java.util.Objects;

public enum RegisterStatusEnum {
    REGISTER(2,1,"注册开始"),
    REGISTER_ACK(3,1,"注册开始"),
    REGISTER_COMPLETE(15,1,"注册开始"),
    UE_POSITION_REQUEST(28,2,"位置上报"),
    UE_POSITION_RESPONSE(29,2,"位置上报"),
    REG_MODE_UPDATE(30,3,"认证开始"),
    LOCATION_UPDATING_REQUEST(51,4,"认证"),
    MMH_AUTHENTICATION_REQUEST(53,4,"认证"),
    MMH_AUTHENTICATION_RESPONSE(54,4,"认证"),
    ATTACH_REQUEST(104,4,"认证"),
    GMMH_AUTHENTICATION_AND_CIPHERING_REQUEST(112,4,"认证"),
    AUTHENTICATION_AND_CIPHERING_RESPONSE(113,4,"认证"),
//    SECURITY_MODE_COMMAND(23,6,"安全模式"),
//    SECURITY_MODE_COMPLETE(24,6,"安全模式"),
    MMH_IDENTITY_REQUEST(56,7,"CS身份识别"),
    MMH_IDENTITY_RESPONSE(57,7,"CS身份识别"),
    MMH_LOCATION_UPDATING_ACCEPT(49,8,"注册完成"),
    GMMH_ATTACH_ACCEPT(105,8,"注册完成"),
    GMMH_ATTACH_COMPLETE(106,8,"注册完成"),
    CM_SERVICE_REQUEST(64,9,"服务请求"),
    SERVICE_REQUEST(124,9,"服务请求"),
    SMS_SIGNAL_RP_DATA(163,10,"SMS发送"),
    SMS_SIGNAL_CP_ACK(161,11,"SMS发送完成"),
    SMS_SIGNAL_RP_ACK(164,11,"SMS发送完成"),
    MMH_CALL_PROCEEDING(72,12,"呼叫请求"),
    MMH_SETUP(82,12,"呼叫请求"),
    REGM_HANDOVER(13,13,"切换"),
    REGM_HANDOVER_ACK(14,13,"切换"),
    ESTABLISH(7,14,"建链"),
    ESTABLISH_ACK(8,14,"建链"),
//    ROUTING_AREA_UPDATE_REQUEST(118,14,"建链"),
//    ROUTING_AREA_UPDATE_ACCEPT(119,14,"建链"),
//    ROUTING_AREA_UPDATE_COMPLETE(120,14,"建链"),
    ALERTING(70,15,"振铃"),
    CONNECT(73,16,"连接"),
    CONNECT_ACK(74,16,"连接"),
    DISCONNECT(85,17,"断开"),
    RELEASE(9,17,"断开"),
    RELEASE_COMPLETE(87,17,"断开"),
    SYSTEM_INFORMATION(31,18,"待机"),
    INITIAL_DIRECT_TRANSFER(20,18,"待机"),
    GMMH_ACTIVATE_PDP_CONTEXT_REQUEST(127,19,"PDP激活请求"),
    GMMH_ACTIVATE_PDP_CONTEXT_ACCEPT(128,20,"PDP激活成功"),
    ACTIVATE_SECONDARY_PDP_CONTEXT_ACCEPT(131,20,"PDP激活成功"),
    DEACTIVATE_PDP_CONTEXT_REQUEST(140,21,"PDP去激活"),
    DEACTIVATE_PDP_CONTEXT_ACCEPT (141,21,"PDP去激活"),
    REGISTERREJ(4,22,"异常"),
    DEREGISTERCOMMON(5,22,"异常"),
    ESTABLISH_REJ(16,22,"异常"),
    SECURITY_MODE_FAILURE(25,22,"异常"),
    DEREGISTER(32,22,"异常"),
    ATTACH_REJECT(107,22,"异常"),
    SMS_SIGNAL_RP_ERROR(165,22,"异常"),
    SMS_SIGNAL_CP_ERROR(162,22,"异常"),
    ACTIVATE_PDP_CONTEXT_REJECT(129,22,"异常"),
    AUTHENTICATION_AND_CIPHERING_REJECT(115,22,"异常"),
    AUTHENTICATION_AND_CIPHERING_FAILURE(114,22,"异常"),
    AUTHENTICATION_REJECT(52,22,"异常"),
    LOCATION_UPDATING_REJECT(50,22,"异常"),
    AUTHENTICATION_FAILURE(55,22,"异常"),
    INTERFERENCE(254,23,"干扰"),
    TASKSTOP(255,24,"任务结束"),
    SPYON(256,25,"侦察"),
    PAGING_TYPE_2(19,26,"寻呼");

    private final Integer key;
    private final Integer type;
    private final String value;

    RegisterStatusEnum(Integer key, Integer type, String value) {
        this.key = key;
        this.type = type;
        this.value = value;
    }

    public Integer getKey() { return key; }
    public Integer getType() { return type; }
    public String getValue() { return value;}

    public static String getValue(int key) {
        RegisterStatusEnum attackStatus = getAttackStatus(key);
        if (Objects.isNull(attackStatus))return null;
        return attackStatus.getValue();
    }

    public static RegisterStatusEnum getAttackStatus(int key) {
        for (RegisterStatusEnum s : RegisterStatusEnum.values()) {
            if (s.getKey() == key)return s;
        }
        return null;
    }
}
