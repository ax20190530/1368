package com.hssystem.service.bgan;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.bgan.TargetPositionDTO;
import com.hssystem.dto.bgan.TargetPositionQueryDTO;
import com.hssystem.model.bgan.TargetPosition;
import com.hssystem.vo.bgan.PositionVO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-01-29
 */
public interface TargetPositionService extends IService<TargetPosition> {

    TargetPosition handleStrXml(String xmlString);

    List<PositionVO> getPositionList(TargetPositionDTO targetPositionDTO);

    List<TargetPosition> getPositionListByImsis(TargetPositionQueryDTO queryDTO);
}
