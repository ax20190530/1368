package com.hssystem.model.bgan;

import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 
 * </p>
 *
 * @author xxxx
 * @since 2024-11-06
 */
@ApiModel(value="BDeviceInfo对象", description="")
@Data
public class BDeviceInfo implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "imei号")
    @TableId
    private String imei;

    @ApiModelProperty(value = "imeisv号")
    private String imeisv;

    @ApiModelProperty(value = "终端类型 ,(参考bgan库ue_class表)")
    private Integer ueClass;

    @ApiModelProperty(value = "BGAN终端加密标志“1”：密终端； “0”：明终端")
    private String cipherFlag;

    @ApiModelProperty(value = "bgan用户ID")
    private Integer bUserId;

    @ApiModelProperty(value = "卫星编号")
    private Integer satelliteId;

    @ApiModelProperty(value = "波束号")
    private Integer spotBeamId;

    @ApiModelProperty(value = "版本号")
    private String iaiVersion;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
}
