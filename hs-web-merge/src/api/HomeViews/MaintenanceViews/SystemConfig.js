import request from "@/config/axios.config";

//查询通道历史版本

export function selectFPGAProcessInfoVOListApi() {
    return request({
        url: window.url + '/devOps/selectFPGAProcessInfoVOList',
        method: 'get'
    })
}


//查询通道信息
export function getCollectDataStatus() {
    return request({
        url: window.url + '/devOps/getCollectDataStatus',
        method: 'get'
    })
}

//下载通道zip模板
export function getFPGATemplate() {
    return request({
        url: window.url + '/devOps/getFPGATemplate',
        method: 'get'
    })
}


//上传通道配置
export function uploadFPGAZipFile(data) {
    return request({
        url: window.url + '/devOps/uploadFPGAZipFile',
        method: 'post',
        data,
        timeout: 60000
    })
}

//删除通道
export function delFPGAChannelConfigApi(params) {
    return request({
        url: window.url + '/devOps/delFPGAChannelConfig',
        method: 'get',
        params,
    })
}


//查询所有在和 F前向
export function getBearTypeListApi() {
    return request({
        url: window.url + '/bgan/bear_type/getList',
        method: 'get'
    })
}


//查询通道状态

export function getFPGAProcessApi() {
    return request({
        url: window.url + '/devOps/getFPGAProcess',
        method: 'get'
    })
}

//查询发射状态
export function getSendDataByBearTypeStatusApi() {
    return request({
        url: window.url + '/devOps/getSendDataByBearTypeStatus',
        method: 'get'
    })
}

//开始采集数据
export function startCollectDataApi(data) {
    return request({
        url: window.url + '/devOps/startCollectData',
        method: 'post',
        data
    })
}

//停止采集
export function stopCollectDataApi(data) {
    return request({
        url: window.url + '/devOps/stopCollectData',
        method: 'post',
        data
    })
}
//开始发射
export function startSendDataByBearTypeApi(data) {
    return request({
        url: window.url + '/devOps/startSendDataByBearType',
        method: 'post',
        data
    })
}

//停止发射
export function stopSendDataByBearTypeApi(data) {
    return request({
        url: window.url + '/devOps/stopSendDataByBearType',
        method: 'post',
        data
    })
}


//查询工作站情况
export function getDeviceStatusApi() {
    return request({
        url: window.url + '/monitor/getDeviceStatus',
        method: 'post'
    })
}

//查询芯片情况
export function getChipStatusApi() {
    return request({
        url: window.url + '/monitor/getChipStatus',
        method: 'post'
    })
}

//查询告警日志
export function getwarnListApi(data) {
    return request({
        url: window.url + '/sys_log/query',
        method: 'post',
        data
    })
}

//获取服务状态
export function getServiceStatusApi(data) {
    return request({
        url: window.url + '/monitor/getServiceStatus',
        method: 'post',
        data
    })
}

//获取功放
export function getSignalChainStatusApi() {
    return request({
        url: window.url + '/monitor/getSignalChainStatus',
        method: 'post'
    })
}

//获取ADDA信息
export function getADDAInfoApi() {
    return request({
        url: window.url + '/monitor/getADDAInfo',
        method: 'post'
    })
}


//获取天线
export function getFleetAntennaStatusApi() {
    return request({
        url: window.url + '/monitor/getFleetAntennaStatus',
        method: 'post'
    })
}

//重启服务
export function restartServiceApi(data) {
    return request({
        url: window.url + '/monitor/restartService',
        method: 'post',
        data
    })
}

//停止服务
export function stopServiceApi(data) {
    return request({
        url: window.url + '/monitor/stopService',
        method: 'post',
        data
    })
}

//停止服务
export function startServiceApi(data) {
    return request({
        url: window.url + '/monitor/startService',
        method: 'post',
        data
    })
}

//上载FPGA
export function loadFPGAProcessApi(data) {
    return request({
        url: window.url + '/devOps/loadFPGAProcess',
        method: 'post',
        data,
        timeout: 32000
    })
}

//启用通道
export function saveIsUseByTureApi(params) {
    return request({
        url: window.url + '/devOps/saveIsUseByTure',
        method: 'get',
        params
    })
}


//查询FEC数据文件
export function getFileListByBearTypeApi(data) {
    return request({
        url: window.url + '/devOps/getFileListByBearType',
        method: 'post',
        data
    })
}


//上传FEC数据文件
export function uploadFileForBearTypeApi(data) {
    return request({
        url: window.url + '/devOps/uploadFileForBearType',
        method: 'post',
        data
    })
}


//获取工作模式
export function getBasicConfigApi() {
    return request({
        url: window.url + '/devOps/getBasicConfig',
        method: 'get'
    })
}

//设置工作模式
export function updateBasicConfigApi(data) {
    return request({
        url: window.url + '/devOps/updateBasicConfig',
        method: 'post',
        data
    })
}

export function updateStationConfig(data) {
    return request({
        url: window.url + '/devOps/updateStationConfig',
        method: 'post',
        data
    })
}


//清空发射日志
export function clearSendDataByBearTypeLogApi(data) {
    return request({
        url: window.url + '/devOps/clearSendDataByBearTypeLog',
        method: 'post',
        data
    })
}

//删除bear
export function deleteBearTypeFileByIdApi(data) {
    return request({
        url: window.url + '/devOps/deleteBearTypeFileById',
        method: 'post',
        data
    })
}

//编辑帮助
export function saveOrUpdateHelpInfoApi(data) {
    return request({
        url: window.url + '/help_info/saveOrUpdateHelpInfo',
        method: 'post',
        data
    })
}

//删除帮助
export function deleteHelpInfoByIdApi(data) {
    return request({
        url: window.url + '/help_info/deleteHelpInfoById',
        method: 'post',
        data
    })
}

//帮助查询
export function getHelpInfoListByKeyWordApi(params) {
    return request({
        url: window.url + '/help_info/getHelpInfoListByKeyWord',
        method: 'get',
        params
    })
}

//上传帮助头像
export function exportPictureApi(data) {
    return request({
        url: window.url + '/help_info/exportPicture',
        method: 'post',
        data
    })
}

//配置便携式便携收发器
export function savaSysConfigApi(data) {
    return request({
        url: window.url + '/config/savaSysConfig',
        method: 'post',
        data
    })
}

//配置天线
export function saveAntennaInfoApi(data) {
    return request({
        url: window.url + '/config/saveAntennaInfo',
        method: 'post',
        data
    })
}

//查询便携式便携收发器
export function getSysConfigApi(params) {
    return request({
        url: window.url + '/config/getSysConfig',
        method: 'get',
        params
    })
}

//查询便携式便携收发器
export function getValueApi(params) {
    return request({
        url: window.url + '/config/getValue',
        method: 'get',
        params
    })
}

//查询训练模式
export function getTrainingModeApi(params) {
    return request({
        url: window.url + '/devOps/getTrainingMode',
        method: 'get',
        params
    })
}

//修改训练模式
export function setTrainingModeApi(params) {
    return request({
        url: window.url + '/devOps/setTrainingMode',
        method: 'get',
        params
    })
}

//查询控守模式
export function getSpotBeamControlModeApi(params) {
    return request({
        url: window.url + '/devOps/getSpotBeamControlMode',
        method: 'get',
        params
    })
}

//修改控守模式
export function setSpotBeamControlModeApi(params) {
    return request({
        url: window.url + '/devOps/setSpotBeamControlMode',
        method: 'get',
        params
    })
}

//查询训练结果
export function getSelectResultByTrainingId(params) {
    return request({
        url: window.url + '/training-mode-log/selectResultByTrainingId',
        method: 'get',
        params
    })
}
//查询训练日志
// export function selectListByTrainingIdApi(params) {
//     return request({
//         url: window.url + '/training-mode-log/selectListByTrainingId',
//         method: 'get',
//         params
//     })
// }
export function selectListByTrainingIdApi(params) {
    return request({
        url: window.url + '/training-mode-log/page',
        method: 'get',
        params
    })
}

//查询数据配置
export function getDataManageTimeConfigApi(params) {
    return request({
        url: window.url + '/config/getDataManageTimeConfig',
        method: 'get',
        params
    })
}

//修改数据配置
export function setDataManageTimeConfigApi(data) {
    return request({
        url: window.url + '/config/setDataManageTimeConfig',
        method: 'post',
        data
    })
}

//查询密钥
export function getKeyListApi(params) {
    return request({
        url: window.url + '/safety-param-config/selectList',
        method: 'get',
        params
    })
}

//编辑密钥
export function updateKeyListApi(data){
    return request({
        url: window.url + '/safety-param-config/edit',
        method: 'post',
        data
    })
}

//导入密钥
export function addKeyListApi(data) {
    return request({
        url: window.url + '/safety-param-config/exportExcel',
        method: 'post',
        data
    })
}

//删除密钥
export function delKeyListApi(params) {
    return request({
        url: window.url + '/safety-param-config/del',
        method: 'get',
        params
    })
}


//下载密钥模板
export function downloadTemplateApi(params) {
    return request({
        url: window.url + '/safety-param-config/downloadTemplate',
        method: 'get',
        params,
        responseType: 'blob'
    })
}


//查询密钥用户在线状态
export function selectUserStatusApi(params) {
    return request({
        url: window.url + '/safety-param-config/selectUserStatus',
        method: 'get',
        params
    })
}

//创建任务备份
export function exportDataTaskApi(data) {
    return request({
        url: window.url + '/backups-task/exportDataTask',
        method: 'post',
        data
    })
}

//查询任务备份列表
export function backupsTaskListApi(params){
    return request({
        url: window.url + '/backups-task/page',
        method: 'get',
        params
    })
}




//查询任务备份url
export function getBackupFileUrlApi(params){
    return request({
        url: window.url + '/backups-task/getBackupFileUrl',
        method: 'get',
        params
    })
}


//启用备份任务
export function startBackupTaskApi(params){
    return request({
        url: window.url + '/backups-task/startBackupTask',
        method: 'get',
        params
    })
}

//停止备份任务
export function callOffBackupTaskApi(params){
    return request({
        url: window.url + '/backups-task/callOffBackupTask',
        method: 'get',
        params
    })
}

//删除备份任务
export function delBackupTaskApi(params){
    return request({
        url: window.url + '/backups-task/delById',
        method: 'get',
        params
    })
}


//下载备份任务
export function downloadBackupTaskApi(params){
    return request({
        url: window.url + '/backups-task/download',
        method: 'get',
        params,
        responseType: 'blob'
    })
}

//存储用户table喜好
export function saveWebTableConfig(data){
    return request({
        url: window.url + '/config/saveWebTableConfig',
        method: 'post',
        data
    })
}

//查询用户table喜好
export function selectWebTableConfig(params){
    return request({
        url: window.url + '/config/selectWebTableConfig',
        method: 'get',
        params
    })
}

//查询所有卫星
export function getSatelliteListApi(params){
    return request({
        url: window.url + '/bgan/satellite_info/getList',
        method: 'get',
        params
    })
}
