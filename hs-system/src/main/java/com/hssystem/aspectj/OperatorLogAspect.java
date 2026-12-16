package com.hssystem.aspectj;

import com.alibaba.fastjson.JSONObject;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.sysUser.OperatorLog;
import com.hssystem.service.sysUser.OperatorLogService;
import com.hssystem.service.sysUser.PermissionService;
import com.hssystem.service.system.DevOpsService;
import com.hssystem.utils.StringUtils;
import com.hssystem.utils.TokenTool;
import com.hssystem.vo.sysUser.UserVO;
import com.hssystem.vo.system.BasicConfigVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.Objects;

import static com.hssystem.utils.FastJsonUtil.isJson;
import static com.hssystem.utils.FastJsonUtil.objectToFastJson;


@Aspect
@Component
@Slf4j
public class OperatorLogAspect {


    @Resource
    OperatorLogService operatorLogService;

    @Resource
    PermissionService permissionService;

    @Resource
    DevOpsService devOpsService;

    private final HttpServletRequest request;

    public OperatorLogAspect(HttpServletRequest request) {
        this.request = request;
    }

    @Pointcut("@within(com.hssystem.annotation.OperatorLogAnnotation) || @annotation(com.hssystem.annotation.OperatorLogAnnotation)")
    public void logPointCut() {

    }

    @AfterReturning(pointcut = "logPointCut()", returning = "result")
    public void OperatorLogAfterReturning(JoinPoint joinPoint, CommonResult result) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperatorLogAnnotation operatorLogAnnotation = method.getAnnotation(OperatorLogAnnotation.class);
        OperatorLog operatorLog = new OperatorLog();
        operatorLog.setOperatorDetails(operatorLogAnnotation.value());
        operatorLog.setStatus(result.getCode());
        BasicConfigVO basicConfig = devOpsService.getBasicConfig();
        operatorLog.setWorkingMode(basicConfig.getWorkingMode());
        UserVO userVO = TokenTool.getUserToken(request.getHeader("Authorization"), UserVO.class);
        if (Objects.nonNull(userVO)) {
            operatorLog.setUserName(userVO.getUserName());
            operatorLog.setAccount(userVO.getAccount());
        }
        String referer = request.getHeader("Referer");
        if (!StringUtils.isEmpty(referer)) {
            int index = referer.indexOf("/home");
            if (index != -1) operatorLog.setModularId(permissionService.queryIdByUrl(referer.substring(index)));
        }
        Object data = result.getData();

        if (isJson(data)){
            JSONObject jsonObject = objectToFastJson(data);
            String taskId = null;
            Integer taskTypeId = null;
            Integer workingMode = null;
            if (StringUtils.isNotNull(jsonObject)) {
                taskId = jsonObject.getString("taskId");
                taskTypeId = jsonObject.getInteger("taskTypeId");
                workingMode = jsonObject.getInteger("workingMode");
            }
            operatorLog.setTaskId(taskId);
            operatorLog.setTaskTypeId(taskTypeId);
            operatorLog.setWorkingMode(workingMode);
        }

        operatorLogService.addOperatorLog(operatorLog);
    }
}
