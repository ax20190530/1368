package com.hssystem.vo.bgan;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.hssystem.common.enums.SpotBeamTypeEnum;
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
 * @since 2024-05-16
 */
@ApiModel(value="BearTypeVO对象", description="")
@Data
public class BearTypeVO {

    private Long id;

    private Integer bearId;

    private String bearName;

    private String scope;

    private Integer beamType;

    public Integer getBeamType() {
        return SpotBeamTypeEnum.getType(this.scope);
    }

    private String beamLabel;

    public String getBeamLabel() {
        return SpotBeamTypeEnum.getLabel(this.scope);
    }
}
