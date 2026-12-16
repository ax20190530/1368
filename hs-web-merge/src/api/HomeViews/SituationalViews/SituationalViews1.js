import request from "@/config/axios.config";

//获取卫星位置
export function getSatelliteList() {
  return request({
    url: window.url + "/bgan/satellite/getSatelliteList",
    method: "get",
  });
}

//获取卫星位置
export function getListByLocationApi(params) {
  return request({
    url: window.url + "/bgan/satellite/getListByLocation",
    method: "get",
    params,
  });
}

//获取设备位置
export function getDeviceLocation(params) {
  return request({
    url: window.url + "/bgan/device_location/get",
    method: "get",
    params,
  });
}

//更新设备位置卫星ID
export function updateDeviceLocation(data) {
  return request({
    url: window.url + "/bgan/device_location/updateDeviceLocation",
    method: "post",
    data,
  });
}
//获取目标位置

export function getSpotBeamInfoApi(params) {
  return request({
    url: window.url + "/bgan/spot_beam_info/getSpotBeamInfoBySatelliteId",
    method: "get",
    params,
  });
}

//根据宽点波束列表获取所有窄点波束地图数据
export function getAllSpotBeamMapByList(data) {
  return request({
    url: window.url + "/bgan/spot_beam_map/getAllSpotBeamMapByList",
    method: "post",
    data,
  });
}

//根据卫星ID获取前向频率
export function getLBandFreqList(params) {
  return request({
    url: window.url + "/bgan/regional_lband_freq/getLbandFreqListById",
    method: "get",
    params,
  });
}

//根据卫星ID与波束列表获取返向频率
export function getAllRegionalFreqByList(data) {
  return request({
    url: window.url + "/bgan/regional_register_freq/getAllRegionalFreqByList",
    method: "post",
    data,
  });
}

export function getSpotBeamConfApi() {
  return request({
    url: window.url + "/bgan/spot_beam_conf/getSpotBeamConf",
    method: "get",
  });
}

export function saveLocationApi(data) {
  return request({
    url: window.url + "/bgan/device_location/saveLocation",
    method: "post",
    data,
  });
}

export function saveOrUpdateSpotBeamConf(data) {
  return request({
    url: window.url + "/bgan/spot_beam_conf/saveOrUpdateSpotBeamConf",
    method: "post",
    data,
  });
}
//查询目标数据（旧）
export function getTargetList() {
  return request({
    url: window.url + "/bgan/signal_data/getTargetList",
    method: "get",
  });
}

//查询目标数据（新）
export function selectTargetLocalList() {
  return request({
    url: window.url + "/bgan/signal_data/selectTargetLocalList",
    method: "get",
  });
}

export function getTargetByImsi(params) {
  return request({
    url: window.url + "/bgan/signal_data/getTargetByImsi",
    method: "get",
    params,
  });
}

export function getMessageList() {
  return request({
    url: window.url + "/bgan/message_view/getMessageList",
    method: "get",
  });
}

export function getPositionList(params) {
  return request({
    url: window.url + "/bgan/user_position/getPositionList",
    method: "get",
    params,
  });
}

//查询用户数量信息echart
export function getSpotBeamUserCountApi(params) {
  return request({
    url: window.url + "/bgan/signal_data/getSpotBeamUserCount",
    method: "get",
    params,
  });
}

//查询目标用户
export function getTargetManagerApi(data) {
  return request({
    url: window.url + "/b-user-info/page",
    method: "post",
    data,
  });
}

//添加目标用户
export function createTargetManagerApi(data) {
  return request({
    url: window.url + "/b-user-info/edit",
    method: "post",
    data,
  });
}

//删除目标用户
export function delTargetManagerApi(params) {
  return request({
    url: window.url + "/b-user-info/del",
    method: "get",
    params,
  });
}

//查询imsi列表
export function getIMSITargetApi(params) {
  return request({
    url: window.url + "/b-user-info/selectImsiGroupImsi",
    method: "get",
    params,
  });
}

//查询imei列表
export function getIMEITargetApi(params) {
  return request({
    url: window.url + "/b-user-info/selectDeviceGroupDevice",
    method: "get",
    params,
  });
}

//获取目标详情
export function getTargetInfoByUserIdApi(params) {
  return request({
    url: window.url + "/bgan/signal_data/getTargetInfoByUserId",
    method: "get",
    params,
  });
}

//查询目标足迹
export function getPositionListByImsisApi(data) {
  return request({
    url: window.url + "/bgan/user_position/getPositionListByImsis",
    method: "post",
    data,
  });
}

// 获取窄点波束前、反向频点信息
export function getNarrowFreqInfoMap() {
  return request({
    url: window.url + "/bgan/spot_beam_info/getNarrowFreqInfoMap",
    method: "get",
  });
}
