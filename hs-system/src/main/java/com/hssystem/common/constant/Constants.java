package com.hssystem.common.constant;

/**
 * 通用常量信息
 *
 */
public class Constants {
    /**
     * UTF-8 字符集
     */
    public static final String UTF8 = "UTF-8";

    /**
     * 通用成功标识
     */
    public static final int SUCCESS = 200;

    /**
     * 通用失败标识
     */
    public static final int FAIL = 500;

    /**
     * 文件路径字符
     */
    public static final String DIVISION = "\\";

    /**
     * 自动去除表前缀
     */
    public static String AUTO_REOMVE_PRE = "true";

    /**
     * 当前记录起始索引
     */
    public static String PAGE_NUM = "pageNum";

    /**
     * 每页显示记录数
     */
    public static String PAGE_SIZE = "pageSize";

    /**
     * 排序列
     */
    public static String ORDER_BY_COLUMN = "orderByColumn";

    /**
     * 排序的方向 "desc" 或者 "asc".
     */
    public static String IS_ASC = "isAsc";
    /**
     * 查询开始时间
     */
    public static final String BEGIN_TIME = "beginTime";
    /**
     * 查询结束时间
     */
    public static final String END_TIME = "endTime";
    /**
     * 算术验证码
     */
    public static final String CAPTCHA_MATH = "math";
    /**
     * 字符验证码
     */
    public static final String CAPTCHA_CHAR = "char";
    /**
     * 删除标志 正常
     */
    public static final String DELFLAG_NORMAL = "0";
    /**
     * 删除标志 已删除
     */
    public static final String DELFLAG_DELETED = "2";

    public static final Integer REGISTER_USER = 0;

    public static final Integer EDIT_USER = 1;

    public static final Integer REGISTER_ROLE = 1;

    public static final String OPERATOR_SUCCESS = "操作成功";

    public static final String OPERATOR_FAILED = "操作失败";

    public static final String OPERATOR_ERROR = "操作错误";

}
