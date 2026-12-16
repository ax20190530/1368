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
@ApiModel(value="SimCardInfo对象", description="")
@Data
public class SimCardInfo implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "imsi号")
    @TableId
    private String imsi;

    @ApiModelProperty(value = "APN地址   一般是域名")
    private String apnAddr;

    @ApiModelProperty(value = "是否需要apn账号登录")
    private String needLogin;

    @ApiModelProperty(value = "apn用户名")
    private String apnAccount;

    @ApiModelProperty(value = "apn密码")
    private String apnPassword;

    @ApiModelProperty(value = "bgan用户ID")
    private Integer bUserId;

    @ApiModelProperty(value = "卫星编号")
    private Integer satelliteId;

    @ApiModelProperty(value = "波束号")
    private Integer spotBeamId;

    private Date updateTime;
}
