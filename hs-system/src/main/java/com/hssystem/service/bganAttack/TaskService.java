package com.hssystem.service.bganAttack;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.bganAttack.PageTaskDTO;
import com.hssystem.dto.bganAttack.SaveOrEditTaskDTO;
import com.hssystem.model.bganAttack.Task;
import com.hssystem.model.bganAttack.TaskScheduledFuture;
import com.hssystem.vo.bganAttack.TaskStatisticalInfoVO;
import com.hssystem.vo.bganAttack.TaskStatusVO;
import com.hssystem.vo.bganAttack.TaskVO;
import com.hssystem.vo.sysUser.UserVO;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ScheduledFuture;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-03-25
 */
public interface TaskService extends IService<Task> {

    void satelliteIssueTask(SaveOrEditTaskDTO task);

    void saveTaskVO(SaveOrEditTaskDTO task);

    TaskVO saveOrEditTask(UserVO userVO, SaveOrEditTaskDTO dto);

    TaskVO executeTask(SaveOrEditTaskDTO dto);

    void changeStatus(String taskId, Integer status);

    TaskVO cancelTask(SaveOrEditTaskDTO dto);

    /**
     * 根据攻击模式终止所有Task
     * @param workingMode
     */
    void suspendAllTask(Integer workingMode);

    TaskVO copyTask(UserVO userVO,SaveOrEditTaskDTO dto);

    TaskVO restTask(SaveOrEditTaskDTO dto);

    TaskVO suspendTask(SaveOrEditTaskDTO dto);

    TaskVO deleteTask(SaveOrEditTaskDTO dto);

    IPage<TaskVO> pageList(PageTaskDTO dto);

    void getTaskExecute(Integer workingMode);

    /**
     * 侦察行动专用缓存
     */
    void getRecTaskExecute();

    void deleteTaskExecute();

    void deleteRecTaskExecute();

    void handleTask(JSONObject jo);

    TaskVO getVoByTaskId(String taskId);

    List<TaskVO> getVoListByTaskIds(List<String> taskIds);

    List<Task> getListByTaskIds(List<String> taskIds);

    TaskStatisticalInfoVO getTaskStatisticalInfo(String taskId);

    List<TaskStatusVO> getTaskStatusList(Boolean checkRec);

    List<TaskScheduledFuture> getAllScheduledFuture();
    void endTask(Task task);

    /**
     * 取消所有计时器
     */
    void cancelAllTimeoutHandle();

    /**
     * 验证行动状态是否同步
     */
    void verifyTaskStatusI();
    void verifyTaskStatusII();

    /**
     * 行动下发队列，作用是根据模式启停判断下发
     */
    void commandInstructTaskList();

    void exportEvaluateReport(String taskId, HttpServletResponse response);

    List<String> selectTaskIdByWeaponTaskIdList(Integer weaponTaskId);

    Set<String> getWorkingMode3TaskImsi();

}
