package com.hssystem.service.sysUser.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.common.exception.BusinessException;
import com.hssystem.common.kafka.model.SimulateUserParam;
import com.hssystem.common.kafka.model.SimulateUserParamResp;
import com.hssystem.common.kafka.service.ProducerService;
import com.hssystem.dto.bganAttack.AdsorptionUserDTO;
import com.hssystem.dto.sysUser.SafetyParamConfigExportDTO;
import com.hssystem.dto.sysUser.SafetyParamConfigQueryDTO;
import com.hssystem.mapper.sysUser.SafetyParamConfigMapper;
import com.hssystem.model.bgan.SignalData;
import com.hssystem.model.sysUser.SafetyParamConfig;
import com.hssystem.service.bgan.SignalDataService;
import com.hssystem.service.bganAttack.AdsorbUserService;
import com.hssystem.service.bganAttack.TaskService;
import com.hssystem.service.sysUser.SafetyParamConfigService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.utils.AES256Utils;
import com.hssystem.utils.BeanUtils;
import com.hssystem.utils.StringUtils;
import com.hssystem.utils.TokenTool;
import com.hssystem.vo.sysUser.ImsiStatusVO;
import com.hssystem.vo.sysUser.SafetyParamConfigVO;
import com.hssystem.vo.sysUser.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.lang.reflect.Field;
import java.rmi.ServerException;
import java.util.*;
import java.util.stream.Collectors;

import static com.hssystem.common.constant.LoggerConstants.SYS_USER;
import static com.hssystem.utils.AES256Utils.encryptToBase64;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-10-16
 */
@Service
@DS(DataSourceConstants.SYS_USER)
@Slf4j
public class SafetyParamConfigServiceImpl extends ServiceImpl<SafetyParamConfigMapper, SafetyParamConfig> implements SafetyParamConfigService {

    Logger logger = LoggerFactory.getLogger(SYS_USER);

    @Resource
    private SafetyParamConfigMapper mapper;

    @Resource
    private SignalDataService signalDataService;

    @Resource
    private TaskService taskService;

    @Resource
    private ProducerService producerService;

    @Resource
    private AdsorbUserService adsorbUserService;

    @Value("${aes.key}")
    public String AES_KEY;

    @Value("${aes.iv}")
    public String AES_IV;

//    public String AES_KEY = "0123456789abcdef0123456789abcdef";
//
//    public String AES_IV = "abcdef1234567890";


    @Override
    public List<SafetyParamConfig> selectList(SafetyParamConfigQueryDTO queryDTO) {
        LambdaQueryWrapper<SafetyParamConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotEmpty(queryDTO.getImsi()), SafetyParamConfig::getImsi, queryDTO.getImsi());
        wrapper.like(StringUtils.isNotEmpty(queryDTO.getPhoneNumber()), SafetyParamConfig::getPhoneNumber, queryDTO.getPhoneNumber());
        wrapper.like(StringUtils.isNotEmpty(queryDTO.getDetails()), SafetyParamConfig::getDetails, queryDTO.getDetails());
        wrapper.orderByDesc(SafetyParamConfig::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    public List<SafetyParamConfigVO> selectImsiAndDetails() {
        return baseMapper.selectImsiAndDetails();
    }

    @Override
    public List<AdsorptionUserDTO> getAdsorptionUser() {
        LambdaQueryWrapper<SafetyParamConfig> wrapper = new LambdaQueryWrapper<>();
        List<SafetyParamConfig> list = mapper.selectList(wrapper);
        return list.stream().map(s -> new AdsorptionUserDTO(s.getImsi(), s.getKiAes(), s.getOpcAes())).collect(Collectors.toList());
    }

    public IPage<SafetyParamConfig> page(SafetyParamConfigQueryDTO queryDTO) {
        LambdaQueryWrapper<SafetyParamConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.isNotEmpty(queryDTO.getImsi()), SafetyParamConfig::getImsi, queryDTO.getImsi());
        wrapper.eq(StringUtils.isNotEmpty(queryDTO.getPhoneNumber()), SafetyParamConfig::getPhoneNumber, queryDTO.getPhoneNumber());
        wrapper.like(StringUtils.isNotEmpty(queryDTO.getDetails()), SafetyParamConfig::getDetails, queryDTO.getDetails());
        wrapper.orderByDesc(SafetyParamConfig::getCreateTime);
        return baseMapper.selectPage(new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize()), wrapper);
    }

    @Override
    public void saveEncryptedFile(SafetyParamConfigExportDTO dto) {
        try {
            byte[] fileBytes = dto.getFile().getBytes();
            byte[] encrypted = AES256Utils.encrypt(fileBytes, dto.getKey(), dto.getIv());
            if (Objects.isNull(encrypted)) return;
            File file = new File(dto.getSavePath());
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(encrypted);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * 导入excel数据
     *
     * @param dto
     * @param token
     */
    public void exportExcel(SafetyParamConfigExportDTO dto, String token) {
        try {
            if (StringUtils.isEmpty(token)) throw new BusinessException("请登录！");
            MultipartFile multipartFile = dto.getFile();
            if (Objects.nonNull(dto.getKey()) && !dto.getKey().isEmpty() && Objects.nonNull(dto.getIv()) && !dto.getIv().isEmpty()){
                byte[] fileBytes = dto.getFile().getBytes();
                //解密获取Excel数据
                byte[] decrypted = AES256Utils.decrypt(fileBytes, dto.getKey(), dto.getIv());
                if (Objects.isNull(decrypted)) return;
                if (Objects.nonNull(dto.getSavePath())) {
                    File file = new File(dto.getSavePath());
                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        fos.write(decrypted);
                    }
                }
                multipartFile = new MockMultipartFile("decrypted_.xlsx", decrypted);
            }

            UserVO userVO = TokenTool.getUserToken(token, UserVO.class);
            List<SafetyParamConfig> listByExcel = getListByExcel(multipartFile, userVO);
            // 移除老数据
            List<String> imsiList = listByExcel.stream().map(SafetyParamConfig::getImsi).collect(Collectors.toList());
            LambdaQueryWrapper<SafetyParamConfig> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(SafetyParamConfig::getImsi, imsiList);
            this.remove(wrapper);
            this.saveBatch(listByExcel);
            multipartFile = null; //一般情况下JVM会自动回收，但是文件特别大时就要赋值null，让GC可以回收
        } catch (Exception e) {
            throw new BusinessException("导入excel数据失败，请检查文件与Key、IV是否正确！");
        }
    }

    private List<SafetyParamConfig> getListByExcel(MultipartFile file, UserVO userVO) {
        List<SafetyParamConfig> safetyParamConfigs = new ArrayList<>();
        Set<String> imsiSet = new HashSet<>();
        try {
            XSSFWorkbook workbook = new XSSFWorkbook(file.getInputStream());
            XSSFSheet sheet = workbook.getSheetAt(0);
            if (Objects.isNull(sheet)) {
                throw new ServerException("获取sheet表单失败！");
            }
            int rowNum = sheet.getLastRowNum() + 1;
            if (rowNum < 1) {
                throw new ServerException("获取数据失败！");
            }
            // 表头Map, key - 列，string - 字段值
            Map<Integer, String> map = new HashMap<>();
            for (int i = 0; i < rowNum; i++) {
                XSSFRow row = sheet.getRow(i);
                SafetyParamConfig safetyParamConfig = null;
                if (i != 0) {
                    safetyParamConfig = new SafetyParamConfig();
                }

                for (int j = 0; j < row.getLastCellNum(); j++) {
                    XSSFCell cell = row.getCell(j);
                    String stringCellValue = Objects.nonNull(cell) ? cell.toString() : null;
                    if (i == 0) {
                        // 获取表头
                        map.put(j, stringCellValue);
                        continue;
                    }
                    Field declaredField = safetyParamConfig.getClass().getDeclaredField(map.get(j));
                    declaredField.setAccessible(true);
                    String type = declaredField.getType().getName();
                    switch (type) {
                        case "long":
                        case "java.lang.Integer":
                            declaredField.set(safetyParamConfig, Integer.parseInt(stringCellValue));
                            break;
                        case "java.lang.String":
                            declaredField.set(safetyParamConfig, stringCellValue);
                            break;
                        case "java.lang.Double":
                            declaredField.set(safetyParamConfig, Double.parseDouble(stringCellValue));
                            break;
                        case "java.util.Date":
                            declaredField.set(safetyParamConfig, DateUtils.parseDate(stringCellValue, "yyyy-MM-dd HH:mm:ss"));
                    }
                }
                if (Objects.isNull(safetyParamConfig) || imsiSet.contains(safetyParamConfig.getImsi())) {
                    continue;
                }
                safetyParamConfig.setUserId(userVO.getUserId());
                safetyParamConfig.setUserName(userVO.getUserName());
                String kiAes = safetyParamConfig.getKiAes();
                if (Objects.nonNull(kiAes)) safetyParamConfig.setKiAes(encryptToBase64(kiAes, AES_KEY, AES_IV));
                String opcAes = safetyParamConfig.getOpcAes();
                if (Objects.nonNull(opcAes)) safetyParamConfig.setOpcAes(encryptToBase64(opcAes, AES_KEY, AES_IV));
                safetyParamConfigs.add(safetyParamConfig);
                imsiSet.add(safetyParamConfig.getImsi());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return safetyParamConfigs;
    }

    /**
     * 逻辑删除
     *
     * @param id
     */
    @Override
    public void del(Integer id) {
        baseMapper.deleteById(id);
    }

    /**
     * 下载导入模板
     *
     * @param response
     */
    public void downloadTemplate(HttpServletResponse response) {
        InputStream inputStream = null;
        try {
            inputStream = getClass().getClassLoader().getResourceAsStream("static/template/safetyParamConfig.xlsx");
            response.reset();
            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            response.setHeader("Content-disposition", "attachment;filename=safetyParamConfig.xlsx");

            OutputStream os = response.getOutputStream();
            int len;
            byte[] buf = new byte[1024];
            while ((len = inputStream.read(buf)) != -1) {
                os.write(buf, 0, len);
            }
            os.close();
            inputStream.close();
        } catch (Exception e) {
            log.error("文档生成异常！{}", e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (Objects.nonNull(inputStream)) {
                    inputStream.close();
                }
            } catch (Exception e) {
                log.error("关闭数据流报错：{}", e.getMessage());
                e.printStackTrace();
            }
        }
    }


    @Override
    public SafetyParamConfig getByImsi(String imsi) {
        if (StringUtils.isEmpty(imsi)) return null;
        LambdaQueryWrapper<SafetyParamConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SafetyParamConfig::getImsi, imsi);
        return mapper.selectOne(wrapper);
    }

    @Override
    public void handleSafetyParam(SimulateUserParam simulateUserParam) {
        logger.info("请求模式Ⅱ的用户参数{}",simulateUserParam);
        if (Objects.isNull(simulateUserParam))return;
        SafetyParamConfig config = getByImsi(simulateUserParam.getImsi());
        SimulateUserParamResp simulateUserParamResp = new SimulateUserParamResp();
        if (Objects.nonNull(config)){
            simulateUserParamResp = BeanUtils.copBean(config, SimulateUserParamResp.class);
            simulateUserParamResp.setImsiKeyKi(config.getKiAes());
            simulateUserParamResp.setImsiKeyOpc(config.getOpcAes());
        } else {
            logger.info("请求模式Ⅱ的用户参数不存在");
            simulateUserParamResp.setImsi(simulateUserParam.getImsi());
            simulateUserParamResp.setImsiKeyKi("");
            simulateUserParamResp.setImsiKeyOpc("");
            simulateUserParamResp.setAllowRegister(false);
            simulateUserParamResp.setAllowCall(false);
            simulateUserParamResp.setAllowSMS(false);
            simulateUserParamResp.setAllowIp(false);
        }
        adsorbUserService.handleAdsorbUserList(simulateUserParamResp);
        producerService.commandSafetyParam(simulateUserParamResp);
    }

    public List<ImsiStatusVO> selectUserStatus() {
        List<ImsiStatusVO> imsiList = null;
        try {
            imsiList = baseMapper.imsiList();
            List<SignalData> targetList = signalDataService.getTargetList();
            if (Objects.isNull(targetList)) return imsiList;
            Set<String> SignalImsiSet = targetList.stream().filter(item -> StringUtils.isNotEmpty(item.getImsi())).map(SignalData::getImsi).collect(Collectors.toSet());

            imsiList.forEach(item -> {
                if (SignalImsiSet.contains(item.getImsi())) {
                    Set<String> tList = taskService.getWorkingMode3TaskImsi();
                    if (!tList.contains(item.getImsi())) item.setStatus(1);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
        return imsiList;
    }


}
