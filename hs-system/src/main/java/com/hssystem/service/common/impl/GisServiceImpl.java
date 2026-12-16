package com.hssystem.service.common.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.hssystem.dto.bgan.SpotBeamInfoDTO;
import com.hssystem.model.bgan.SpotBeamInfo;
import com.hssystem.model.common.LonLat;
import com.hssystem.model.common.PolygonInfo;
import com.hssystem.model.common.SpotBeamControlResult;
import com.hssystem.service.bgan.SpotBeamInfoService;
import com.hssystem.service.common.GisService;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.*;
import org.locationtech.jts.index.strtree.STRtree;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class GisServiceImpl implements GisService {

    @Resource
    SpotBeamInfoService spotBeamInfoService;

    private Integer satelliteId = 0;

    private STRtree spatialIndex = null;

    @Override
    public void createSTRtreeBySatelliteId(Integer satelliteId) {
        if (this.satelliteId.equals(satelliteId) && spatialIndex != null) return;
        SpotBeamInfoDTO dto = new SpotBeamInfoDTO();
        dto.setSatelliteId(satelliteId);
        dto.setSystemType("B");
        dto.setDay(30);
        List<SpotBeamInfo> list = spotBeamInfoService.getSpotBeamInfoBySatelliteId(dto);
        if (list.size() == 0) return;
        GeometryFactory geometryFactory = new GeometryFactory();
        STRtree spatialIndex = new STRtree();
        for (SpotBeamInfo spotBeamInfo : list) {
            JSONArray jsonArray = JSON.parseArray(spotBeamInfo.getPosition());
            Coordinate[] coordinates = new Coordinate[jsonArray.size() + 1];
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONArray pointArray = jsonArray.getJSONArray(i);
                double lat = pointArray.getDoubleValue(0);
                double lon = pointArray.getDoubleValue(1);
                if (lon < 0)lon = lon + 360L;
                coordinates[i] = new Coordinate(lon, lat);
            }
            coordinates[jsonArray.size()] = coordinates[0];
            LinearRing linearRing = geometryFactory.createLinearRing(coordinates);
            Polygon polygon = geometryFactory.createPolygon(linearRing, null);
            PolygonInfo polygonInfo = new PolygonInfo();
            polygonInfo.setSpotBeamId(spotBeamInfo.getSpotBeamId());
            polygonInfo.setBeamType(spotBeamInfo.getBeamType());
            polygonInfo.setPolygon(polygon);
            spatialIndex.insert(polygon.getEnvelopeInternal(), polygonInfo);
        }
        this.satelliteId = satelliteId;
        this.spatialIndex = spatialIndex;
    }

    @Override
    public List<Integer> lonLatInPolygon(Double lon, Double lat,Integer beamType) {
        if (this.spatialIndex == null || this.spatialIndex.isEmpty()) return new ArrayList<>();
        Coordinate coordinate = new Coordinate(lon, lat);
        GeometryFactory geometryFactory = new GeometryFactory();
        Point point = geometryFactory.createPoint(coordinate);

        List<Integer> spotBeamIds = new ArrayList<>();
        @SuppressWarnings("unchecked")
        List<PolygonInfo> infos = this.spatialIndex.query(point.getEnvelopeInternal());
        infos.sort(Comparator.comparingDouble(c -> c.getPolygon().distance(point)));
        for (PolygonInfo info: infos) {
            if (info.getPolygon().contains(point) && Objects.equals(beamType, info.getBeamType()))spotBeamIds.add(info.getSpotBeamId());
        }
        return spotBeamIds;
    }


    @Override
    public SpotBeamControlResult getSpotBeamControlResult(Double lon, Double lat) {
        SpotBeamControlResult result = new SpotBeamControlResult();
        result.setWideDots(this.getSpotBeamByLonLatNum(lon,lat,1,2));
        result.setNarrowDots(this.getSpotBeamByLonLatNum(lon,lat,2,7));
        return result;
    }

    @Override
    public LonLat getLonLatBySpotBeamIdAndSatelliteId(Integer satelliteId, Integer spotBeamId) {
        if (Objects.isNull(satelliteId) || Objects.isNull(spotBeamId))return null;
        this.createSTRtreeBySatelliteId(satelliteId);

        @SuppressWarnings("unchecked")
        List<List<PolygonInfo>> list = this.spatialIndex.itemsTree();
        PolygonInfo info = list.stream().flatMap(List::stream).filter(p -> Objects.equals(p.getSpotBeamId(),spotBeamId)).findFirst().orElse(null);
        if (Objects.isNull(info))return null;
        Coordinate coordinate = info.getPolygon().getCentroid().getCoordinate();
        LonLat lonLat = new LonLat();
        Integer x = (int) coordinate.getX();
        Integer y = (int) coordinate.getY();

        lonLat.setLongitude(x.doubleValue());
        lonLat.setLatitude(y.doubleValue());
        return lonLat;
    }

    public List<Integer> getSpotBeamByLonLatNum(Double lon, Double lat, Integer beamType, Integer idsNum){
//        判断空间索引是否存在
        if (this.spatialIndex == null || this.spatialIndex.isEmpty()) return new ArrayList<>();
//        先获取点所在的波束
        List<Integer> list = this.lonLatInPolygon(lon, lat, beamType);
//        满足所需的数量可直接返回
        if (list.size() >= idsNum)return list.subList(0,idsNum);

        list.clear();
        Coordinate coordinate = new Coordinate(lon, lat);
        GeometryFactory geometryFactory = new GeometryFactory();
        Point point = geometryFactory.createPoint(coordinate);

        double searchRange = 10;//初始化搜索范围（单位经纬度度数）

        Set<PolygonInfo> infos = new HashSet<>();
        while (infos.size() < idsNum){
            //构造扩大的Envelope
            Envelope envelope = new Envelope(lon - searchRange,lon + searchRange,lat - searchRange,lat + searchRange);

            @SuppressWarnings("unchecked")
            List<PolygonInfo> queryResult = this.spatialIndex.query(envelope);
            //过滤相同类型的波束
            queryResult = queryResult.stream().filter(q -> Objects.equals(q.getBeamType(), beamType)).collect(Collectors.toList());

            //去重（防止重复写入）
            infos.addAll(queryResult);
            searchRange +=10;
            if (searchRange > 1000)break;//防止死循环（地球都搜索完了，那就是真的少了）
        }

        List<PolygonInfo> result = new ArrayList<>(infos);
        result.sort(Comparator.comparingDouble(c -> c.getPolygon().distance(point)));
        for (int i = 0; i < infos.size(); i++) {
            list.add(result.get(i).getSpotBeamId());
        }
        return list.subList(0,idsNum);
    }
}
