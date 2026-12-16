import request from "@/config/axios.config";

export function saveOrEditTask(data) {
  return request({
    url: window.url + "/bgan_attack/task/saveOrEditTask",
    method: "POST",
    data,
  });
}
export function getChannelNoApi() {
  return request({
    url: window.url + "/bgan_attack/attack_channel/getChannelNo",
    method: "GET",
  });
}

export function executeTask(data) {
  return request({
    url: window.url + "/bgan_attack/task/executeTask",
    method: "POST",
    data,
  });
}

export function cancelTask(data) {
  return request({
    url: window.url + "/bgan_attack/task/cancelTask",
    method: "POST",
    data,
  });
}

export function suspendTask(data) {
  return request({
    url: window.url + "/bgan_attack/task/suspendTask",
    method: "POST",
    data,
  });
}

export function restTask(data) {
    return request({
        url: window.url + '/bgan_attack/task/restTask',
        method: 'POST',
        data
    })
}


export function deleteTask(data) {
  return request({
    url: window.url + "/bgan_attack/task/deleteTask",
    method: "POST",
    data,
  });
}

export function copyTask(data) {
  return request({
    url: window.url + "/bgan_attack/task/copyTask",
    method: "POST",
    data,
  });
}

export function pageListAttack(data) {
  return request({
    url: window.url + "/bgan_attack/task/pageList",
    method: "POST",
    data,
  });
}

/**
 * 获取行动状态
 * @returns {Promise<axios.AxiosResponse<any>> | *}
 */
export function getTaskStatusListApi(params) {
  return request({
    url: window.url + "/bgan_attack/task/getTaskStatusList",
    method: "GET",
    params,
  });
}

export function getVoByTaskIdApi(params) {
  return request({
    url: window.url + "/bgan_attack/task/getVoByTaskId",
    method: "GET",
    params,
  });
}

export function getListByTaskIds(data) {
  return request({
    url: window.url + "/bgan_attack/task/getListByTaskIds",
    method: "POST",
    data,
  });
}

export function getTxSignalListByTaskId(params) {
  return request({
    url: window.url + "/bgan_attack/signal_data/getByTaskId",
    method: "GET",
    params,
  });
}

export function getSignalByImsiApi(params) {
  return request({
    url: window.url + "/bgan/signal_data/getSignalByImsi",
    method: "GET",
    params,
  });
}

export function getAttackSignalDataByTaskId(params) {
  return request({
    url: window.url + "/bgan_attack/attack_signal_data/getByTaskId",
    method: "GET",
    params,
  });
}

//获取载荷类型参照表
export function getBearTypeList() {
  return request({
    url: window.url + "/bgan/bear_type/getList",
    method: "GET",
  });
}

//获取UeClass参照表
export function getUeClassList() {
  return request({
    url: window.url + "/bgan/ue_class/getList",
    method: "GET",
  });
}
//查询taskList参照表
export function getTaskTypeList() {
  return request({
    url: window.url + "/bgan_attack/task_type/getList",
    method: "GET",
  });
}

export function getImsiList() {
  return request({
    url: window.url + "/safety-param-config/selectList",
    method: "GET",
  });
}

export function getFileJson(url) {
  return request({
    url: url,
    method: "GET",
  });
}

export function getRunnerVO() {
  return request({
    url: window.url + "/bgan_attack/attack_runner/getVO",
    method: "GET",
  });
}

export function getKafkaRunnerStatus() {
  return request({
    url: window.url + "/bgan_attack/attack_runner/getKafkaRunnerStatus",
    method: "GET",
  });
}

export function getSystemListApi() {
  return request({
    url: window.url + "/bgan_attack/signal_data/getList",
    method: "GET",
  });
}

export function saveRunner(data) {
  return request({
    url: window.url + "/bgan_attack/attack_runner/saveRunner",
    method: "POST",
    data,
  });
}

export function updateRunner(data) {
  return request({
    url: window.url + "/bgan_attack/attack_runner/updateRunner",
    method: "POST",
    data,
  });
}

export function getStepData(params) {
  return request({
    url: window.url + "/bgan_attack/task_process_eval/getByTaskId",
    method: "GET",
    params,
  });
}

export function getTaskStatisticalInfo(params) {
  return request({
    url: window.url + "/bgan_attack/task/getTaskStatisticalInfo",
    method: "GET",
    params,
  });
}

//记录训练模式数据
export function trainingModeLogSave(data) {
  return request({
    url: window.url + "/training-mode-log/save",
    method: "POST",
    data,
  });
}

//记录训练模式数据
export function getAdsorbListApi() {
  return request({
    url: window.url + "/adsorb_user/getAdsorbUserList",
    method: "GET",
  });
}

//导出评估报告
export function exportEvaluateReportApi(params) {
  return request({
    url: window.url + "/bgan_attack/task/exportEvaluateReport",
    method: "GET",
    params,
    responseType: "blob",
  });
}

/**
 * 获取通道内行动列表
 * @returns {Promise<axios.AxiosResponse<any>> | *}
 */
export function getAttackChannelApi() {
  return request({
    url: window.url + "/bgan_attack/attack_channel/getVoList",
    method: "GET",
  });
}

/**
 * 获取通道内行动列表
 * @returns {Promise<axios.AxiosResponse<any>> | *}
 */
export function updateAttackChannelApi(data) {
  return request({
    url: window.url + "/bgan_attack/attack_channel/updateByChannelNo",
    method: "POST",
    data,
  });
}
