package com.hssystem.service.common;

import com.hssystem.model.common.LonLat;
import com.hssystem.model.common.SpotBeamControlResult;

import java.util.List;

public interface GisService {

    /**
     *  根据satelliteId构建STRtree空间索引
     */
    void createSTRtreeBySatelliteId(Integer satelliteId);

    /**
     * 判断点是否在多边形
     */
    List<Integer> lonLatInPolygon(Double lon,Double lat,Integer beamType);

    SpotBeamControlResult getSpotBeamControlResult(Double lon, Double lat);

    LonLat getLonLatBySpotBeamIdAndSatelliteId(Integer satelliteId,Integer spotBeamId);
}
