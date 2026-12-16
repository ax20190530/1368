package com.hssystem.service.sysUser;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hssystem.common.kafka.model.SimulateUserParam;
import com.hssystem.dto.bganAttack.AdsorptionUserDTO;
import com.hssystem.dto.sysUser.SafetyParamConfigExportDTO;
import com.hssystem.dto.sysUser.SafetyParamConfigQueryDTO;
import com.hssystem.model.sysUser.SafetyParamConfig;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.vo.sysUser.ImsiStatusVO;
import com.hssystem.vo.sysUser.SafetyParamConfigVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-10-16
 */
public interface SafetyParamConfigService extends IService<SafetyParamConfig> {

    List<SafetyParamConfig> selectList(SafetyParamConfigQueryDTO queryDTO);

    List<SafetyParamConfigVO> selectImsiAndDetails();

    List<AdsorptionUserDTO> getAdsorptionUser();

    IPage<SafetyParamConfig> page(SafetyParamConfigQueryDTO queryDTO);

    void saveEncryptedFile(SafetyParamConfigExportDTO dto);

    void exportExcel(SafetyParamConfigExportDTO dto, String token);

    void del(Integer id);

    void downloadTemplate(HttpServletResponse response);

    SafetyParamConfig getByImsi(String imsi);

    void handleSafetyParam(SimulateUserParam simulateUserParam);

    List<ImsiStatusVO> selectUserStatus();

}
