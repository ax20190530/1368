package com.hssystem.service.bgan;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.bgan.BUserInfoSaveDTO;
import com.hssystem.dto.bgan.StrictControlDTO;
import com.hssystem.model.bgan.StrictControl;
import com.hssystem.vo.sysUser.UserVO;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-06-07
 */
public interface StrictControlService extends IService<StrictControl> {

    List<StrictControl> saveOrUpdateControl(UserVO userVO,List<StrictControl> strictControls);

    IPage<StrictControl> getControlPage(StrictControlDTO strictControlDTO);

    ResponseEntity<InputStreamResource> exportControl();

    Integer verifyControl(String imsi,String imei,String callerNumber,String calledNumber);

    void handleSignalParse(JSONObject jsonObject);

    void batchControl(UserVO userVO,BUserInfoSaveDTO dto);

    void signalParseCommand();

    /**
     * 导入文件
     * @param file  导入文件
     * @param vo 用户信息
     * @return 插入结果
     */
    String importControl(MultipartFile file, UserVO vo);

}
