package com.hssystem.common.enums;

import java.util.Objects;

public enum SignalTypeEnum {

    TYPE_1(1,"寻呼类型1","PagingType1"),
    TYPE_2(2,"注册","Register"),
    TYPE_3(3,"注册确认","RegisterAck"),
    TYPE_4(4,"注册拒绝","RegisterRej"),
    TYPE_5(5,"注销公告","DeregisterCommon"),
    TYPE_6(6,"空","empty-al-sig"),
    TYPE_7(7,"建链","establish"),
    TYPE_8(8,"建链确认","establish-ack"),
    TYPE_9(9,"建链释放","release"),
    TYPE_10(10,"释放确认","release-ack"),
    TYPE_11(11,"连接修改","modify"),
    TYPE_12(12,"连接修改确认","modify-ack"),
    TYPE_13(13,"切换","handover"),
    TYPE_14(14,"切换确认","handover-ack"),
    TYPE_15(15,"注册完成","register-complete"),
    TYPE_16(16,"建链拒绝","establish-rej"),
    TYPE_17(17,"链接释放拒绝","release-rej"),
    TYPE_18(18,"链接修改拒绝","modify-rej"),
    TYPE_19(19,"寻呼类型2","paging-type-2"),
    TYPE_20(20,"初始直接传送","initial-direct-transfer"),
    TYPE_21(21,"上行链路直接传送","uplink-direct-transfer"),
    TYPE_22(22,"下行链路直接传送","downlink-direct-transfer"),
    TYPE_23(23,"安全模式指令","security-mode-command"),
    TYPE_24(24,"安全模式完成","security-mode-complete"),
    TYPE_25(25,"安全模式失败","security-mode-failure"),
    TYPE_26(26,"信令连接释放请求","signalling-connection-release-req"),
    TYPE_27(27,"信令连接释放","signalling-connection-release"),
    TYPE_28(28,"UE位置请求","ue-position-request"),
    TYPE_29(29,"UE位置响应","ue-position-response"),
    TYPE_30(30,"注册模式更新","reg-mode-update"),
    TYPE_31(31,"系统信息","system-information"),
    TYPE_32(32,"注销","deregister"),
    TYPE_33(33,"注销确认","deregister-ack"),
    TYPE_34(34,"切换请求","handover-request"),
    TYPE_48(48,"MM: IMSI分离指示","IMSI detach indication"),
    TYPE_49(49,"MM:位置更新接受","Location updating accept"),
    TYPE_50(50,"MM:位置更新拒绝","Location updating reject"),
    TYPE_51(51,"MM:位置更新请求","Location updating request"),
    TYPE_52(52,"MM:鉴权拒绝","Authentication reject"),
    TYPE_53(53,"MM:鉴权请求","Authentication request"),
    TYPE_54(54,"MM:鉴权响应","Authentication response"),
    TYPE_55(55,"MM:鉴权失败","Authentication failure"),
    TYPE_56(56,"MM:身份识别请求","Identity request"),
    TYPE_57(57,"MM:身份识别响应","Identity response"),
    TYPE_58(58,"MM:TMSI再分配命令","TMSI reallocation command"),
    TYPE_59(59,"MM:TMSI再分配完成","TMSI reallocation complete"),
    TYPE_60(60,"MM:CM服务接受","CM service accept"),
    TYPE_61(61,"MM:CM服务提示","CM service prompt"),
    TYPE_62(62,"MM:CM服务拒绝","CM service reject"),
    TYPE_63(63,"MM:CM服务取消","CM service abort"),
    TYPE_64(64,"MM:CM服务请求","CM service request"),
    TYPE_65(65,"MM: CM重建链请求","CM re-establishment request"),
    TYPE_66(66,"MM:取消","Abort"),
    TYPE_67(67,"MM: MM信息","MM information"),
    TYPE_68(68,"MM:MM状态","MM status"),
    TYPE_69(69,"MM: MM空","MM null"),
    TYPE_70(70,"CC:提醒","Alerting"),
    TYPE_71(71,"CC:呼叫确认","Call confirmed"),
    TYPE_72(72,"CC:呼叫处理","Call proceeding"),
    TYPE_73(73,"CC:连接","Connect"),
    TYPE_74(74,"CC:连接确认","Connect acknowledge"),
    TYPE_75(75,"CC:紧急呼叫设置","Emergency setup"),
    TYPE_76(76,"CC:过程","Progress"),
    TYPE_77(77,"CC: CC建链","CCEstablishment"),
    TYPE_78(78,"CC: CC建链确认","CCEstablishment confirmed"),
    TYPE_79(79,"CC:开始CC","Start CC"),
    TYPE_80(80,"CC:呼叫设置","Setup"),
    TYPE_81(81,"CC:修改","Modify"),
    TYPE_82(82,"CC:修改完成","Modify complete"),
    TYPE_83(83,"CC:修改拒绝","Modify reject"),
    TYPE_84(84,"CC:用户信息","User information"),
    TYPE_85(85,"CC:断开","Disconnect"),
    TYPE_86(86,"CC:释放","Release"),
    TYPE_87(87,"CC:释放完成","Release complete"),
    TYPE_88(88,"CC:设备","Facility"),
    TYPE_89(89,"CC:保持","Hold"),
    TYPE_90(90,"CC:保持确认","Hold acknowledge"),
    TYPE_91(91,"CC:保持拒绝","Hold reject"),
    TYPE_92(92,"CC:取回","Retrieve"),
    TYPE_93(93,"CC:取回确认","Retrieve acknowledge"),
    TYPE_94(94,"CC:取回拒绝","Retrieve reject"),
    TYPE_95(95,"CC:拥塞控制","Congestion control"),
    TYPE_96(96,"CC:通知","Notify"),
    TYPE_97(97,"CC:开始DTMF","Start DTMF"),
    TYPE_98(98,"CC:开始DTMF确认","Start DTMF acknowledge"),
    TYPE_99(99,"CC:开始DTMF拒绝","Start DTMF reject"),
    TYPE_100(100,"CC:状态","Status"),
    TYPE_101(101,"CC:状态询问","Status enquiry"),
    TYPE_102(102,"CC:停止DTMF","Stop DTMF"),
    TYPE_103(103,"CC:停止DTMF确认","Stop DTMF acknowledge"),
    TYPE_104(104,"GMM:附着请求","Attach request"),
    TYPE_105(105,"GMM:附着接受","Attach accept"),
    TYPE_106(106,"GMM:附着完成","Attach complete"),
    TYPE_107(107,"GMM:附着拒绝","Attach reject"),
    TYPE_108(108,"GMM:分离请求","Detach request"),
    TYPE_109(109,"GMM:分离接受","Detach accept"),
    TYPE_110(110,"GMM:PTMSI再分配命令","PTMSI reallocation command"),
    TYPE_111(111,"GMM:PTMSI再分配完成","PTMSI reallocation complete"),
    TYPE_112(112,"GMM:鉴权和加密请求","Authentication and ciphering request"),
    TYPE_113(113,"GMM:鉴权和加密响应","Authentication and ciphering response"),
    TYPE_114(114,"GMM:鉴权和加密失败","Authentication and ciphering failure"),
    TYPE_115(115,"GMM:鉴权和加密拒绝","Authentication and ciphering reject"),
    TYPE_116(116,"GMM:身份识别请求","Identity request"),
    TYPE_117(117,"GMM:身份识别响应","Identity response"),
    TYPE_118(118,"GMM:路由更新请求","Routing area update request"),
    TYPE_119(119,"GMM:路由更新接受","Routing area update accept"),
    TYPE_120(120,"GMM:路由更新完成","Routing area update complete"),
    TYPE_121(121,"GMM:路由更新拒绝","Routing area update reject"),
    TYPE_122(122,"GMM: GMM状态","GMM status"),
    TYPE_123(123,"GMM: GMM信息","GMM information"),
    TYPE_124(124,"GMM:服务请求","Service request"),
    TYPE_125(125,"GMM:服务接受","Service accept"),
    TYPE_126(126,"GMM:服务拒绝","Service reject"),
    TYPE_127(127,"GSM:激活PDPC请求","Activate PDP context request"),
    TYPE_128(128,"GSM:激活PDPC接受","Activate PDP context accept"),
    TYPE_129(129,"GSM:激活PDPC拒绝","Activate PDP context reject"),
    TYPE_130(130,"GSM:激活次PDPC请求","Activate Secondary PDP context request"),
    TYPE_131(131,"GSM:激活次PDPC接受","Activate Secondary PDP context accept"),
    TYPE_132(132,"GSM:激活次PDPC拒绝","Activate Secondary PDP context reject"),
    TYPE_133(133,"GSM: 请求PDPC激活","Request PDP context activation"),
    TYPE_134(134,"GSM: 请求PDPC激活拒绝","Request PDP context activation reject"),
    TYPE_135(135,"GSM:更新PDPC请求","Modify PDP context request(Network to MS direction)"),
    TYPE_136(136,"GSM:更新PDPC请求","Modify PDP context request(MS to network direction)"),
    TYPE_137(137,"GSM: 修改PDPC接受","Modify PDP context accept (MS to network direction)"),
    TYPE_138(138,"GSM: 修改PDPC接受","Modify PDP context accept (Network to MS direction)"),
    TYPE_139(139,"GSM: 修改PDPC拒绝","Modify PDP context reject"),
    TYPE_140(140,"GSM:去激活PDPC请求","Deactivate PDP context request"),
    TYPE_141(141,"GSM:去激活PDPC接受","Deactivate PDP context accept"),
    TYPE_142(142,"GSM:请求次PDPC激活","Request Secondary PDP context activation"),
    TYPE_143(143,"GSM:请求次PDPC激活拒绝","Request Secondary PDP context activation reject"),
    TYPE_144(144,"GSM:通知","Notification"),
    TYPE_145(145,"GSM: SM状态","SM status"),
    TYPE_146(146,"GSM:激活MBMSC请求","Activate MBMS context request"),
    TYPE_147(147,"GSM:激活MBMSC接受","Activate MBMS context accept"),
    TYPE_148(148,"GSM:激活MBMSC拒绝","Activate MBMS context reject"),
    TYPE_149(149,"GSM:请求MBMSC激活","Request MBMS context activation "),
    TYPE_150(150,"GSM:请求MBMSC激活拒绝","Request MBMS context activation reject"),
    TYPE_151(151,"寻呼响应","RrmPagingResponse"),
    TYPE_161(161,"SMS:CP确认","SMSSignalCPAck "),
    TYPE_162(162,"SMS:CP错误","smsSignalCPError"),
    TYPE_163(163,"SMS:短消息数据","smsSignalRPData"),
    TYPE_164(164,"SMS:RP确认","smsSignalRPAck"),
    TYPE_165(165,"SMS:RP错误","smsSignalRPError"),
    TYPE_166(166,"SMS:RPSMMA","smsSignalRPSMMA"),
    TYPE_167(167,"SMS:RP保留","smsSignalRPReserved"),
    TYPE_177(177,"BCnPDU确认","singleReadyReceive"),
    TYPE_193(193,"userDataNotSignal","业务数据"),
    TYPE_254(254,"干扰","interference"),
    TYPE_255(255,"结束","end");

    private Integer key;
    private String label;
    private String value;

    SignalTypeEnum(Integer key, String label, String value) {
        this.key = key;
        this.label = label;
        this.value = value;
    }

    public Integer getKey() { return key; }
    public String getLabel() { return label;}
    public String getValue() { return value;}

    public static SignalTypeEnum get(Integer key){
        for (SignalTypeEnum t : SignalTypeEnum.values()) {
            if (t.getKey().equals(key))return t;
        }
        return null;
    }

    public static String getLabel(Integer key) {
        SignalTypeEnum typeEnum = get(key);
        if (Objects.isNull(typeEnum))return null;
        return typeEnum.getLabel();
    }

    public static String getValue(Integer key) {
        SignalTypeEnum typeEnum = get(key);
        if (Objects.isNull(typeEnum))return null;
        return typeEnum.getValue();
    }

}
