package com.hssystem.model.bganAttack;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author xxxx
 * @since 2024-03-25
 */
@TableName("bgan_attack.target_info")
@ApiModel(value="TargetInfo对象", description="")
@Data
public class AttackTargetInfo implements Serializable {

    private static final long serialVersionUID=1L;

    private Long id;

    @ApiModelProperty(value = "用户名")
    private String targetName;

    @ApiModelProperty(value = "重要程度等级")
    private Integer importantLevel;

    @TableField("IMSI")
    private String imsi;

    @TableField("PTMSI")
    private String ptmsi;

    @TableField("TMSI")
    private String tmsi;

    @TableField("IMEI")
    private String imei;

    @TableField("IMEISV")
    private String imeisv;

    @ApiModelProperty(value = "终端类型 参考 ue_class")
    private String ueType;

    private String telephoneNumber;

    private String ipAddress;

    private String tbcnid;

    @ApiModelProperty(value = "用户密钥1")
    private String privateKeyKi;

    @ApiModelProperty(value = "用户密钥2")
    private String privateKeyOpc;

    @ApiModelProperty(value = "完整性保护密码")
    private String privateKeyCk;

    private String description;

}
