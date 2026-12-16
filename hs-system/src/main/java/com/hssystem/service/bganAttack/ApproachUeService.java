package com.hssystem.service.bganAttack;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bganAttack.ApproachUe;

/**
 * <p>
 * 抵近任务时帧收到的用户信息 服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-23
 */
public interface ApproachUeService extends IService<ApproachUe> {

    ApproachUe addOrEdit(ApproachUe approachUe);

    ApproachUe handleApproachUe(JSONObject jo);

}
