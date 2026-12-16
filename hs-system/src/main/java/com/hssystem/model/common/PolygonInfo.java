package com.hssystem.model.common;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.locationtech.jts.geom.Polygon;

@ApiModel(value="PolygonInfo", description="GIS多边形信息")
@Data
public class PolygonInfo {

    private Integer spotBeamId;

    private Integer beamType;

    private Polygon polygon;

}
