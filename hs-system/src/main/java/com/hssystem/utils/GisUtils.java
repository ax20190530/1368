package com.hssystem.utils;

import com.hssystem.model.common.AzimuthElevation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Slf4j
public class GisUtils {

    public static AzimuthElevation calculateAZ(Double SATLONG, Double SATLAT, Double SATHEIGHT, Double ESLONG, Double ESLAT, Double ESHEIGHT) {
        try {
            double DTOR = Math.PI / 180.0;  // 角度转换为弧度
            double RTOD = 180.0 / Math.PI;  // 弧度转换为角度
            double A = 6378.388;            // 地球赤道半径，单位：千米
            double F = 1.0 / 297.0;         // 地球标准扁率
            double RSAT = SATHEIGHT + A;    // 卫星轨道半径
            double EE = 2 * F - Math.pow(F, 2); // 地球第一偏心率平方

            // 卫星在地心地固坐标系中的 X, Y, Z 坐标
            double XS = RSAT * Math.cos(DTOR * SATLAT) * Math.cos(DTOR * SATLONG);
            double YS = RSAT * Math.cos(DTOR * SATLAT) * Math.sin(DTOR * SATLONG);
            double ZS = RSAT * Math.sin(DTOR * SATLAT);

            // 地面站大地坐标
            double BETA = Math.atan((1 - EE) * Math.tan(ESLAT * DTOR));
            double RHO = A * (1 - F) / Math.sqrt(1 - (2 - F) * F * Math.pow(Math.cos(ESLAT * DTOR), 2));

            // 卫星到地面站的坐标差值
            double TXS = (XS * Math.cos(ESLONG * DTOR) + YS * Math.sin(ESLONG * DTOR) - RHO * Math.cos(BETA))
                    * Math.sin(ESLAT * DTOR) - (ZS - RHO * Math.sin(BETA)) * Math.cos(ESLAT * DTOR);
            double TYS = -XS * Math.sin(ESLONG * DTOR) + YS * Math.cos(ESLONG * DTOR);
            double TZS = (XS * Math.cos(ESLONG * DTOR) + YS * Math.sin(ESLONG * DTOR) - RHO * Math.cos(BETA))
                    * Math.cos(ESLAT * DTOR) + (ZS - RHO * Math.sin(BETA)) * Math.sin(ESLAT * DTOR) - (ESHEIGHT / 1000);

            // 距离计算
            double DIST = Math.sqrt(Math.pow(TXS, 2) + Math.pow(TYS, 2) + Math.pow(TZS, 2));

            // 方位角和仰角，修正 atan2 的参数顺序
            double AZ = 180.0 - RTOD * Math.atan2(TYS, TXS); // 使用 Math.atan2，顺序是 (y, x)
            double EL = Math.asin(TZS / DIST) * RTOD;        // 仰角计算

            AzimuthElevation azimuthElevation = new AzimuthElevation();
            azimuthElevation.setBearing(round(AZ, 3));
            azimuthElevation.setElevation(round(EL, 3));
            return azimuthElevation;
        }catch (Exception e){
            log.error("GisUtils calculateAZ Exception:{}",e);
            return null;
        }
    }

    // 将值四舍五入到指定小数位数
    public static double round(double value, int places) {
        double scale = Math.pow(10, places);
        return Math.round(value * scale) / scale;
    }

}
