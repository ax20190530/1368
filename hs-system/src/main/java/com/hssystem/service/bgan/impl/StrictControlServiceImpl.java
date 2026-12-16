package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.common.kafka.model.Producer;
import com.hssystem.common.kafka.service.ProducerService;
import com.hssystem.dto.bgan.BUserInfoSaveDTO;
import com.hssystem.dto.bgan.StrictControlDTO;
import com.hssystem.mapper.bgan.StrictControlMapper;
import com.hssystem.model.bgan.StrictControl;
import com.hssystem.service.bgan.StrictControlService;
import com.hssystem.utils.StringUtils;
import com.hssystem.vo.sysUser.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-06-07
 */
@Service
@Slf4j
public class StrictControlServiceImpl extends ServiceImpl<StrictControlMapper, StrictControl> implements StrictControlService {

    @Resource
    StrictControlMapper mapper;

    @Resource
    ProducerService producerService;



    @Override
    @Transactional
    public List<StrictControl> saveOrUpdateControl(UserVO userVO, List<StrictControl> strictControls) {
        LambdaUpdateWrapper<StrictControl> wrapper = new LambdaUpdateWrapper<>();
        for (StrictControl strictControl : strictControls) {
            if (strictControl.getId() == null) {
                strictControl.setAccount(userVO.getAccount());
                strictControl.setOwner(userVO.getUserName());
            }
            wrapper.eq(StrictControl::getControlType, strictControl.getControlType());
            wrapper.eq(StrictControl::getControlContent, strictControl.getControlContent());
            wrapper.ne(StrictControl::getStatus, -1);
            saveOrUpdate(strictControl, wrapper);
        }
        signalParseCommand();
        return strictControls;
    }

    @Override
    public IPage<StrictControl> getControlPage(StrictControlDTO strictControlDTO) {
        Page<StrictControl> page = new Page<>(strictControlDTO.getPageNum(), strictControlDTO.getPageSize());
        LambdaQueryWrapper<StrictControl> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(StrictControl::getCreateTime);
        wrapper.ne(StrictControl::getStatus, -1);
        if (strictControlDTO.getControlType().size() == 1)
            wrapper.eq(StrictControl::getControlType, strictControlDTO.getControlType().get(0));
        else if (strictControlDTO.getControlType().size() > 1)
            wrapper.in(StrictControl::getControlType, strictControlDTO.getControlType());
        if (strictControlDTO.getControlContent() != null & !strictControlDTO.getControlContent().equals(""))
            wrapper.like(StrictControl::getControlContent, strictControlDTO.getControlContent());
        if (strictControlDTO.getImportantLevel().size() == 1)
            wrapper.eq(StrictControl::getImportantLevel, strictControlDTO.getImportantLevel().get(0));
        else if (strictControlDTO.getImportantLevel().size() > 1)
            wrapper.in(StrictControl::getImportantLevel, strictControlDTO.getImportantLevel());
        if (strictControlDTO.getStartTime() != null && !strictControlDTO.getStartTime().equals("") && strictControlDTO.getEndTime() != null && !strictControlDTO.getEndTime().equals("")) {
            wrapper.ge(StrictControl::getCreateTime, strictControlDTO.getStartTime());
            wrapper.le(StrictControl::getCreateTime, strictControlDTO.getEndTime());
        }
        if (strictControlDTO.getDetails() != null & !strictControlDTO.getDetails().equals(""))
            wrapper.like(StrictControl::getDetails, strictControlDTO.getDetails());
        if (strictControlDTO.getStatus().size() == 1)
            wrapper.eq(StrictControl::getStatus, strictControlDTO.getStatus().get(0));
        else if (strictControlDTO.getStatus().size() > 1)
            wrapper.in(StrictControl::getControlType, strictControlDTO.getStatus());
        return mapper.selectPage(page, wrapper);
    }

    public List<StrictControl> getList() {
        LambdaQueryWrapper<StrictControl> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrictControl::getStatus, 1);
        return mapper.selectList(wrapper);
    }

    @Override
    public ResponseEntity<InputStreamResource> exportControl() {
        try {
            LambdaQueryWrapper<StrictControl> wrapper = new LambdaQueryWrapper<>();
            wrapper.ne(StrictControl::getStatus, -1);
            List<StrictControl> controlList = mapper.selectList(wrapper);
            ClassPathResource classPathResource = new ClassPathResource("report/strict_control_info.xlsx");
            InputStream resourceStream = classPathResource.getInputStream();
            XSSFWorkbook workbook = new XSSFWorkbook(resourceStream);
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 0; i < controlList.size(); i++) {
                StrictControl strictControl = controlList.get(i);
                Row row = sheet.getRow(i + 1);
                if (row == null) {
                    row = sheet.createRow(i + 1);
                }
                Cell typeCell = row.getCell(0);
                if (typeCell == null) {
                    typeCell = row.createCell(0);
                }
                typeCell.setCellValue(strictControl.getControlType());
                Cell contentCell = row.getCell(1);
                if (contentCell == null) {
                    contentCell = row.createCell(1);
                }
                contentCell.setCellValue(strictControl.getControlContent());
                Cell levelCell = row.getCell(2);
                if (levelCell == null) {
                    levelCell = row.createCell(2);
                }
                levelCell.setCellValue(strictControl.getImportantLevel());
                Cell ownerCell = row.getCell(3);
                if (ownerCell == null) {
                    ownerCell = row.createCell(3);
                }
                ownerCell.setCellValue(strictControl.getOwner());
                Cell accountCell = row.getCell(4);
                if (accountCell == null) {
                    accountCell = row.createCell(4);
                }
                accountCell.setCellValue(strictControl.getAccount());
                Cell detailsCell = row.getCell(5);
                if (detailsCell == null) {
                    detailsCell = row.createCell(5);
                }
                detailsCell.setCellValue(strictControl.getDetails());
                DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Date createTime = strictControl.getCreateTime();
                if (createTime != null) {
                    Cell createCell = row.getCell(6);
                    if (createCell == null) {
                        createCell = row.createCell(6);
                    }
                    createCell.setCellValue(formatter.format(createTime));
                }
                Date updateTime = strictControl.getUpdateTime();
                if (updateTime != null) {
                    Cell updateCell = row.getCell(7);
                    if (updateCell == null) {
                        updateCell = row.createCell(7);
                    }
                    updateCell.setCellValue(formatter.format(updateTime));
                }
            }

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            workbook.write(bos);
            workbook.close();

            InputStreamResource resourceOut = new InputStreamResource(new ByteArrayInputStream(bos.toByteArray()));

            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=strict_control_info.xlsx");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(bos.size())
                    .body(resourceOut);
        } catch (Exception e) {
            log.error("exportControl", e);
            return ResponseEntity.status(500).body(null);
        }
    }

    @Override
    public Integer verifyControl(String imsi,String imei,String callerNumber,String calledNumber) {
        if (StringUtils.isEmpty(imsi) && StringUtils.isEmpty(imei) && StringUtils.isEmpty(callerNumber) && StringUtils.isEmpty(calledNumber))return 0;
        List<StrictControl> list = getList();
        StrictControl control = list.stream()
                .filter(c -> (StringUtils.isNotNull(imsi) && c.getControlContent().equals(imsi) && c.getControlType().equals(0))
                        || (StringUtils.isNotNull(imei) && c.getControlContent().equals(imei) && c.getControlType().equals(1))
                        || (StringUtils.isNotNull(callerNumber) && c.getControlContent().equals(callerNumber) && c.getControlType().equals(2))
                        || (StringUtils.isNotNull(calledNumber) && c.getControlContent().equals(calledNumber) && c.getControlType().equals(2)))
                .max(Comparator.comparingInt(StrictControl::getImportantLevel)).orElse(null);
        if (StringUtils.isNull(control))return 0;
        return control.getImportantLevel();
    }

    @Override
    public void handleSignalParse(JSONObject jsonObject) {
        JSONObject imsiJson = jsonObject.getJSONObject("IMSI");
        JSONObject imeiJson = jsonObject.getJSONObject("IMEI");
        JSONObject callNumberJson = jsonObject.getJSONObject("CallNumber");
        List<StrictControl> controls = getList();
        int jsonSize = imsiJson.size() + imeiJson.size() + callNumberJson.size();
        if (jsonSize != controls.size()) {
            signalParseCommand();
            return;
        }
        boolean check = false;
        for (StrictControl control : controls) {
            if (control.getControlType() == 0) {
                if (!imsiJson.containsKey(control.getControlContent())) {
                    check = true;
                    break;
                }
                if (imsiJson.getInteger(control.getControlContent()) != control.getImportantLevel()) {
                    check = true;
                    break;
                }
            } else if (control.getControlType() == 1) {
                if (!imeiJson.containsKey(control.getControlContent())) {
                    check = true;
                    break;
                }
                if (imeiJson.getInteger(control.getControlContent()) != control.getImportantLevel()) {
                    check = true;
                    break;
                }
            } else if (control.getControlType() == 2) {
                if (!callNumberJson.containsKey(control.getControlContent())) {
                    check = true;
                    break;
                }
                if (callNumberJson.getInteger(control.getControlContent()) != control.getImportantLevel()) {
                    check = true;
                    break;
                }
            }
        }
        if (check) signalParseCommand();
    }

    @Override
    @Transactional
    public void batchControl(UserVO userVO,BUserInfoSaveDTO dto) {
        if (Objects.isNull(dto) || Objects.isNull(dto.getImportantLevel()) || (dto.getImsiList().size() == 0 && dto.getImeiList().size() == 0))return;
        List<StrictControl> list = new ArrayList<>();
        List<String> imsiList = dto.getImsiList();
        String userName = null;
        String account = null;
        if (Objects.nonNull(userVO)){
            userName = userVO.getUserName();
            account = userVO.getAccount();
        }
        for (String imsi : imsiList) {
            StrictControl strictControl = new StrictControl(getId(0,imsi),0, imsi, dto.getImportantLevel(), userName, account, dto.getDescription(), 1);
            list.add(strictControl);
        }
        List<String> imeiList = dto.getImeiList();
        for (String imei : imeiList) {
            StrictControl strictControl = new StrictControl(getId(1,imei),1, imei, dto.getImportantLevel(), userName, account, dto.getDescription(), 1);
            list.add(strictControl);
        }
        this.saveOrUpdateControl(userVO,list);
    }

    public Long getId(Integer type,String controlContent){
        LambdaQueryWrapper<StrictControl> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrictControl::getControlType,type);
        wrapper.eq(StrictControl::getControlContent,controlContent);
        wrapper.ne(StrictControl::getStatus, -1);
        StrictControl strictControl = mapper.selectOne(wrapper);
        if (Objects.nonNull(strictControl))return strictControl.getId();
        return null;
    }

    @Override
    public void signalParseCommand() {
        HashMap<String, Object> parseMap = new HashMap<>();
        parseMap.put("payloadType", 84);
        parseMap.put("sendTime", 0);
        parseMap.put("serialNum", 0);
        HashMap<String, Object> dataMap = new HashMap<>();
        HashMap<String, Object> imsiMap = new HashMap<>();
        dataMap.put("IMSI", imsiMap);
        HashMap<String, Object> imeiMap = new HashMap<>();
        dataMap.put("IMEI", imeiMap);
        HashMap<String, Object> callNumberMap = new HashMap<>();
        dataMap.put("CallNumber", callNumberMap);
        List<StrictControl> controls = getList();
        for (StrictControl control : controls) {
            if (control.getControlType() == 0) imsiMap.put(control.getControlContent(), control.getImportantLevel());
            if (control.getControlType() == 1) imeiMap.put(control.getControlContent(), control.getImportantLevel());
            if (control.getControlType() == 2) callNumberMap.put(control.getControlContent(), control.getImportantLevel());
        }
        parseMap.put("data", dataMap);
        Producer producer = new Producer();
        producer.setTopic("Command");
        producer.setKey("SignalParseCommand");
        producer.setMessage(JSON.toJSONString(parseMap));
        producerService.command(producer);
    }

    @Override
    public String importControl(MultipartFile file, UserVO vo) {
        try {
            XSSFWorkbook workbook = new XSSFWorkbook(file.getInputStream());
            LambdaUpdateWrapper<StrictControl> updateWrapper = new LambdaUpdateWrapper<>();
            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                try {
                    if (row.getRowNum() > 0) {
                        // 清空查询条件
                        updateWrapper.clear();

                        // 解析excel一行数据
                        StrictControl strictControl = new StrictControl();
                        strictControl.setControlType((int) row.getCell(0).getNumericCellValue());
                        String content = row.getCell(1).getStringCellValue();
                        if (StringUtils.isEmpty(content)) continue;
                        updateWrapper.eq(StrictControl::getControlContent, content);
                        updateWrapper.ne(StrictControl::getStatus, -1);
                        strictControl.setControlContent(content);
                        strictControl.setImportantLevel((int) row.getCell(2).getNumericCellValue());
                        strictControl.setOwner(vo.getUserName());
                        strictControl.setAccount(vo.getAccount());
                        strictControl.setDetails(row.getCell(5).getStringCellValue());
                        strictControl.setStatus(0);

                        // 插入或更新数据库
                        saveOrUpdate(strictControl, updateWrapper);
                    }
                } catch (Exception e) {
                    continue;
                }
            }

        } catch (IOException ex) {
            throw new RuntimeException("uploadFileForBearType error:" + ex.getMessage());
        }
        return "";
    }
}
