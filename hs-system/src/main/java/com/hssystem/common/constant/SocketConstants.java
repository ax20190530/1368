package com.hssystem.common.constant;

import java.io.ByteArrayOutputStream;

/**
 * 通用常量信息
 *
 */
public class SocketConstants {

    public static final Integer FRAME_LENGTH = 1024;//一包长度
    public static final Integer HEADER = 0x1BD1ED21;//头部标识
    public static final Integer BAT_ISSUE_TYPE = 0x01;//BAT文件替换下发
    public static final Integer FFT_ISSUE_TYPE = 0x05;//FFT数据上报命令下发
    public static final Integer BAT_ISSUE_RESULT_TYPE = 0x11;//BAT文件替换反馈结果
    public static final Integer BAT_ISSUE_RESULT_WS_TYPE = 0x1111;//BAT文件替换反馈结果
    public static final Integer BAT_ISSUE_RESULT_ERROR = 0;//BAT文件替换反馈结果成功
    public static final Integer BAT_ISSUE_RESULT_SUCCESS = 1;//BAT文件替换反馈结果失败
    public static final Integer GPS_REPORT_TYPE = 0x12;//GPS上报指令
    public static final Integer FFT_REPORT_TYPE = 0x15;//FFT数据上报

}
