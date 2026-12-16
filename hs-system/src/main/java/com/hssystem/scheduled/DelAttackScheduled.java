package com.hssystem.scheduled;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hssystem.mapper.bganAttack.AttackRunnerMapper;
import com.hssystem.mapper.bganAttack.AttackSignalDataMapper;
import com.hssystem.mapper.bganAttack.TaskMapper;
import com.hssystem.mapper.bganAttack.TxSignalDataMapper;
import com.hssystem.model.bganAttack.AttackRunner;
import com.hssystem.model.bganAttack.AttackSignalData;
import com.hssystem.model.bganAttack.Task;
import com.hssystem.model.bganAttack.TxSignalData;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.nio.file.Path;
import java.util.Date;
import java.util.Objects;

import static com.hssystem.common.constant.LoggerConstants.SYS_USER;
import static com.hssystem.common.constant.SqlConstants.*;
import static com.hssystem.utils.CommonUtils.*;
import static com.hssystem.utils.SqlExportUtil.exportDataAndDelete;


@Slf4j
public class DelAttackScheduled implements Runnable {

    Logger logger = LoggerFactory.getLogger(SYS_USER);

    private AttackRunnerMapper attackRunnerMapper = null;
    private TaskMapper taskMapper = null;
    private TxSignalDataMapper txSignalDataMapper = null;
    private AttackSignalDataMapper attackSignalDataMapper = null;
    private Integer attackSaveTime = 0;
    private String location = null;

    public DelAttackScheduled(AttackRunnerMapper attackRunnerMapper, TaskMapper taskMapper,
                              TxSignalDataMapper txSignalDataMapper, AttackSignalDataMapper attackSignalDataMapper,
                              Integer attackSaveTime) {
        this.attackRunnerMapper = attackRunnerMapper;
        this.taskMapper = taskMapper;
        this.txSignalDataMapper = txSignalDataMapper;
        this.attackSignalDataMapper = attackSignalDataMapper;
        this.attackSaveTime = attackSaveTime;
        this.location = getFileLocation();
    }

    @Override
    public void run() {

        Date date = getDelDate(attackSaveTime);
        if (Objects.isNull(date))return;

        try {
            LambdaQueryWrapper<AttackRunner> attackRunnerWrapper = new LambdaQueryWrapper<>();
            attackRunnerWrapper.lt(AttackRunner::getCreateTime, date);
            attackRunnerWrapper.orderByAsc(AttackRunner::getId);
            attackRunnerWrapper.last(LIMIT_.concat(String.valueOf(SQL_DATA_PAGE_SIZE)));

            Path exportDir = buildExportDirPath(this.location);
            if (Objects.nonNull(this.location) && Objects.nonNull(exportDir)) {
                //保留sql文件
                long total = attackRunnerMapper.selectCount(attackRunnerWrapper);
                if (total > 0) {
                    Path filePath = buildSqlFileName(exportDir, ATTACK_RUNNER_TABLE_NAME);
                    if (Objects.nonNull(filePath)) {
                        // 写入 SQL 文件
                        BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile()));
                        exportDataAndDelete(writer, AttackRunner::getCreateTime, date, AttackRunner::getId, attackRunnerMapper, ATTACK_RUNNER_TABLE_NAME, true);
                        writer.close();
                        logger.info("已导出 attack_runner SQL 文件：" + filePath);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("del attack_runner err！");
        }

        try {
            LambdaQueryWrapper<Task> taskWrapper = new LambdaQueryWrapper<>();
            taskWrapper.lt(Task::getCreateTime, date);
            taskWrapper.orderByAsc(Task::getId);
            taskWrapper.last(LIMIT_.concat(String.valueOf(SQL_DATA_PAGE_SIZE)));

            Path exportDir = buildExportDirPath(this.location);
            if (Objects.nonNull(this.location) && Objects.nonNull(exportDir)) {
                //保留sql文件
                long total = taskMapper.selectCount(taskWrapper);
                if (total > 0) {
                    Path filePath = buildSqlFileName(exportDir, TASK_TABLE_NAME);
                    if (Objects.nonNull(filePath)) {
                        // 写入 SQL 文件
                        BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile()));
                        exportDataAndDelete(writer, Task::getCreateTime, date, Task::getId, taskMapper, TASK_TABLE_NAME, true);
                        writer.close();
                        logger.info("已导出 task SQL 文件：" + filePath);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("del task err！");
        }

        try {
            LambdaQueryWrapper<TxSignalData> txSignalDataWrapper = new LambdaQueryWrapper<>();
            txSignalDataWrapper.lt(TxSignalData::getCreateTime, date);
            txSignalDataWrapper.orderByAsc(TxSignalData::getId);

            Path exportDir = buildExportDirPath(this.location);
            if (Objects.nonNull(this.location) && Objects.nonNull(exportDir)) {
                //保留sql文件
                long total = txSignalDataMapper.selectCount(txSignalDataWrapper);
                if (total > 0) {
                    Path filePath = buildSqlFileName(exportDir, TX_SIGNAL_DATA_TABLE_NAME);
                    if (Objects.nonNull(filePath)) {
                        // 写入 SQL 文件
                        BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile()));
                        exportDataAndDelete(writer, TxSignalData::getCreateTime, date, TxSignalData::getId, txSignalDataMapper, SIGNAL_DATA_TABLE_NAME, true);
                        writer.close();
                        logger.info("已导出 tx_signal_data SQL 文件：" + filePath);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("del tx_signal_data err！");
        }

        try {
            LambdaQueryWrapper<AttackSignalData> attackSignalDataWrapper = new LambdaQueryWrapper<>();
            attackSignalDataWrapper.lt(AttackSignalData::getCreateTime, date);
            attackSignalDataWrapper.orderByAsc(AttackSignalData::getId);
            attackSignalDataWrapper.last(LIMIT_.concat(String.valueOf(SQL_DATA_PAGE_SIZE)));

            Path exportDir = buildExportDirPath(this.location);
            if (Objects.nonNull(this.location) && Objects.nonNull(exportDir)) {
                //保留sql文件
                long total = attackSignalDataMapper.selectCount(attackSignalDataWrapper);
                if (total > 0) {
                    Path filePath = buildSqlFileName(exportDir, ATTACK_SIGNAL_DATA_TABLE_NAME);
                    if (Objects.nonNull(filePath)) {
                        // 写入 SQL 文件
                        BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile()));
                        exportDataAndDelete(writer, AttackSignalData::getCreateTime, date, AttackSignalData::getId, attackSignalDataMapper, ATTACK_SIGNAL_DATA_TABLE_NAME, true);
                        writer.close();
                        logger.info("已导出 attack_signal_data SQL 文件：" + filePath);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("del attack_signal_data err！");
        }

        logger.info("-------------任务攻击数据定时清理检查完毕---------------");


    }
}
