package com.hssystem.model.bganAttack;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 
 * </p>
 *
 * @author xxxx
 * @since 2024-11-02
 */
@ApiModel(value="AdsorbUser对象", description="")
@Data
public class AdsorbUser implements Serializable {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String imsi;

    @TableField(exist = false)
    @JsonProperty("bUserName")
    private String bUserName;

    @TableField(exist = false)
    @JsonProperty("imei")
    private String imei;

    @TableField(exist = false)
    @JsonProperty("time")
    private String time;

    private String runnerId;

    private Integer status;

    private Integer ueClass;

    @ApiModelProperty(value = "经度 最长32位，由1位符号位、3位整数位、小数点、若干位小数位构成，位于西经时符号采用“-”，东经时为空。")
    private Double longitude;

    @ApiModelProperty(value = "纬度 最长32位，由1位符号位、3位整数位、小数点、若干位小数位构成，位于南纬时符号采用“-”，北纬时为空。")
    private Double latitude;

    private Integer reportStatus;

    private Integer spotBeamId;

    private Integer importantLevel;

    private Date updateTime;


    private Date createTime;

    public AdsorbUser(){

    }

    public AdsorbUser(Integer status,String imsi,Integer importantLevel){
        this.status = status;
        this.imsi = imsi;
        this.importantLevel = importantLevel;
    }

}
