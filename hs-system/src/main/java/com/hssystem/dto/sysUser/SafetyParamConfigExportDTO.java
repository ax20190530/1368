package com.hssystem.dto.sysUser;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author xxxx
 * @since 2024-10-16
 */
@Data
@ApiModel(value="SafetyParamConfigExportDTO对象", description="")
public class SafetyParamConfigExportDTO {

    @ApiModelProperty(value = "AES加密的表格文件")
    @NotNull(message = "AES加密的表格文件不得为空")
    private MultipartFile file;

    @ApiModelProperty(value = "key")
    @NotBlank(message = "AES加密的key不得为空")
    @Size(min = 32,max = 32,message = "AES加密的key长度为32字节")
    private String key;

    @ApiModelProperty(value = "iv")
    @NotBlank(message = "AES加密的iv不得为空")
    @Size(min = 16,max = 16,message = "AES加密的key长度为32字节")
    private String iv;

    @ApiModelProperty(value = "保存位置")
    private String savePath;

}
