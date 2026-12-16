package com.hssystem.dto.bgan;

import com.hssystem.validation.bgan.GetDeviceLocationGroup;
import com.hssystem.validation.bgan.SaveDeviceLocationGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.Date;

@ApiModel(value="DeviceLocationDTO对象", description="")
@Data
public class DeviceLocationDTO {

    @ApiModelProperty(value = "时间（单位：秒）")
    @Min(value = 1,message = "时间最小不得小于1", groups = { GetDeviceLocationGroup.class })
    @Max(value = 2147483647,message = "时间最大不得小于2147483647", groups = { GetDeviceLocationGroup.class })
    Integer time;

    @ApiModelProperty(value = "海拔")
    @NotNull(message = "海拔不得为空",groups = { SaveDeviceLocationGroup.class })
    private Double altitude;

    @ApiModelProperty(value = "经度")
    @NotNull(message = "经度不得为空",groups = { SaveDeviceLocationGroup.class })
    private Double longitude;

    @ApiModelProperty(value = "纬度")
    @NotNull(message = "纬度不得为空",groups = { SaveDeviceLocationGroup.class })
    private Double latitude;

}
