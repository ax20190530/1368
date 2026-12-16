package com.hssystem.scheduled;

import com.hssystem.mapper.sysUser.BackupsTaskMapper;
import com.hssystem.model.sysUser.BackupsTask;
import com.hssystem.vo.SchemaTableInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.ResultContext;
import org.apache.ibatis.session.ResultHandler;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.xssf.streaming.SXSSFCell;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.util.*;

import static com.hssystem.common.constant.TaskConstants.BACKUPS_TASK_STATUS;
import static com.hssystem.common.constant.TaskConstants.TASK_STATUS_LIST;
import static com.hssystem.common.ws.WsServerEndpoint.sendJsonToString;
import static com.hssystem.common.ws.WsServerEndpoint.sendStringMessageAll;

@Slf4j
public class BackupTaskScheduled implements Runnable {

    private BackupsTask backupsTask = null;
    private BackupsTaskMapper backupsTaskMapper = null;
    private List<SchemaTableInfoVO> schemaTableInfoVOS;

    public BackupTaskScheduled(BackupsTask backupsTask, BackupsTaskMapper backupsTaskMapper, List<SchemaTableInfoVO> schemaTableInfoVOS) {
        this.backupsTask = backupsTask;
        this.backupsTaskMapper = backupsTaskMapper;
        this.schemaTableInfoVOS = schemaTableInfoVOS;
    }

    @Override
    public void run() {
        log.info("=====================执行备份任务=========================");

        try {
            exportDataTask();
            // 更新任务执行完成
            backupsTaskMapper.updateStatusById(backupsTask.getId(), 2);
        } catch (Exception e) {
            backupsTaskMapper.updateStatusById(backupsTask.getId(), 3);
        }
        sendStringMessageAll(sendJsonToString(BACKUPS_TASK_STATUS, null, null, null), true);
    }

    private void exportDataTask() {
        long starTime = new Date().getTime();
        for (SchemaTableInfoVO schemaTableInfoVO : schemaTableInfoVOS) {
            String tableName = schemaTableInfoVO.getTableName();
            String databaseAndTableName = backupsTask.getDatabaseName() + "." + tableName;

            File file = new File(backupsTask.getUrl());
            if (!file.exists()) {
                file.mkdirs();
            }
            try {
                SXSSFWorkbook workbook = new SXSSFWorkbook();
                List<Map<String, Object>> fieldMapList = selectStreamResultHandler(databaseAndTableName, backupsTask.getTaskBeginTime(), backupsTask.getTaskEndTime());
                if (fieldMapList.size() == 0) {
                    continue;
                }
                CreationHelper creationHelper = workbook.getCreationHelper();
                CellStyle cellStyle = workbook.createCellStyle();
                cellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("yyyy-MM-dd HH:mm:ss"));

                int maxRowNum = 500000;
                for (int j = 0; j < fieldMapList.size(); j = j + maxRowNum) {
                    int num = j + maxRowNum;
                    List<Map<String, Object>> subFieldMapList;
                    if (num > fieldMapList.size()) {
                        subFieldMapList = fieldMapList.subList(j, fieldMapList.size());
                    } else {
                        subFieldMapList = fieldMapList.subList(j, num);
                    }
                    log.info("创建Sheet并写入数据！");
                    SXSSFSheet sheet = workbook.createSheet();
                    int rowNum = 0;
                    SXSSFRow row;
                    row = sheet.createRow(rowNum);
                    rowNum++;

                    Map<String, Object> map = subFieldMapList.get(0);
                    int callNum = 0;
                    Set<String> filedSet = map.keySet();
                    for (String s : filedSet) {
                        SXSSFCell cell = row.createCell(callNum);
                        cell.setCellValue(s);
                        callNum++;
                    }

                    for (Map<String, Object> t : subFieldMapList) {
                        callNum = 0;
                        row = sheet.createRow(rowNum);
                        rowNum++;
                        for (String s : filedSet) {
                            SXSSFCell cell = row.createCell(callNum);
                            callNum++;

                            Object o = t.get(s);
                            if (Objects.isNull(o)) {
                                continue;
                            }
                            String name = o.getClass().getName();
                            switch (name) {
                                case "java.time.LocalDateTime":
                                    LocalDateTime date = (LocalDateTime) t.get(s);
                                    cell.setCellValue(date);
                                    cell.setCellStyle(cellStyle);
                                    break;
                                default:
                                    cell.setCellValue(o.toString());
                                    break;
                            }
                        }
                    }
                    log.info("写入sheet数据量完毕！:{}", subFieldMapList.size());
                }
                log.info("开始写入{}.xlsx！", tableName);
                try (BufferedOutputStream outputStream = new BufferedOutputStream(new FileOutputStream(backupsTask.getUrl() + File.separator + tableName + ".xlsx"))) {
                    workbook.write(outputStream);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                log.info("写入{}.xlsx完成！", tableName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        long endTime = new Date().getTime();
        log.info("任务执行完成！消耗时间：{}ms", endTime - starTime);
    }


    private List<Map<String, Object>> selectStreamResultHandler(String tableName, Date taskBeginTime, Date taskEndTime) {
        List<Map<String, Object>> fieldMapList = new ArrayList<>();

        backupsTaskMapper.selectStreamResultHandler(tableName, taskBeginTime, taskEndTime, new ResultHandler() {
            @Override
            public void handleResult(ResultContext resultContext) {
                Map<String, Object> resultObject = (Map<String, Object>) resultContext.getResultObject();
                fieldMapList.add(resultObject);
            }
        });
        log.info("读取数据表{}完毕！数据量:{}", tableName, fieldMapList.size());
        return fieldMapList;
    }


}
