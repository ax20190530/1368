package com.hssystem.service.sysUser;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.sysUser.OperatorLogDTO;
import com.hssystem.model.sysUser.OperatorLog;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
public interface OperatorLogService extends IService<OperatorLog> {
    /**
     * 添加操作日志
     * @param operatorLog
     */
    void addOperatorLog(OperatorLog operatorLog);

    /**
     * 查询操作日志
     * @param operatorLogDTO 操作日志查询信息
     * @return 操作日志集合
     */
    IPage<OperatorLog> getOperatorLog(OperatorLogDTO operatorLogDTO);


    /**
     * 导出日志
     * @return 文件输入流
     */
    ResponseEntity<InputStreamResource> exportControl(OperatorLogDTO operatorLogDTO);

    /**
     * 导出操作日志
     * @param operatorLogDTO 操作日志查询信息
     * @param request 请求对象
     * @param response 响应对象
     */
    void exportLog(OperatorLogDTO operatorLogDTO, HttpServletRequest request, HttpServletResponse response);
}
