import {
    getKafkaRunnerStatus,
    getRunner, getRunnerVO,
    getTaskStatusListApi, getVoByTaskIdApi,
} from "@/api/HomeViews/ControlViews/ControlViews1";
import {ElMessage} from "element-plus";
import {getSysConfigApi} from "@/api/HomeViews/MaintenanceViews/SystemConfig";
import {stringToJson} from "@/utils/commonUtil";

export default {
    //数据
    state: {
        pageView: '',
        workingMode: '',
        taskId: '',
        taskTypeId: '',
        taskDetails: '',
        channelTaskDetails: '',
        attackChannelList: [],
        attackList: [],
        runnerData: '',
        runnerContent: {},
        runnerConfig: '',
        kafkaRunnerData: '',
        attackStatus: '',
        taskStatusList: [],//0x200(评估列表)
        txSignalData: '',//0x201
        attackSignalData: '',//0xB4
        stepData: '',//0xB9
        adsorbData: [],//0xBA
        queryTaskPage: 0,//0x207
        deviceConfig: {},
        modeDialogData: {
            satelliteId: '',
            satelliteName: '',
        },
        ueClassOptions: [],
        jsonValToLabel: [{
            taskTypeId: "任务类型",
            taskTypeLabel: "行动模式",
            name: "任务名称",
            txPower: "发射功率",
            imsi: "IMSI",
            tBCnid: "tBCnid",
            lDownFreq: "前向频率",
            duration: "攻击时长",
            spotBeamId: "波束号"
        }, {
            name: "任务名称",
            taskTypeId: "任务类型",
            imsi: "IMSI",
            txPower: "发射功率",
            callerNumber: "终端号码",
            calledNumber: "对端号码",
            smsContent: "短信",
            spotBeamId: "波束号"
        }, {
            satelliteId: '卫星ID',
            sLongitude: '设备经度',
            sLatitude: '设备纬度',
            mLongitude: "伪装经度",
            mLatitude: "伪装纬度",
            spotBeamId: "波束号",
            name: "任务名称",
            taskTypeId: '任务类型',
            txPower: "发射功率",
            imsi: "IMSI",
            imei: "IMEI",
            ueClass: "终端类型",
            iaiVersion: "IAI版本",
            callerNumber: "终端号码",
            calledNumber: "对端号码",
            smsContent: "短信"
        }]
    },
    //可以包含异步操作
    getters: {},
    //唯一可以修改state数据的场所
    mutations: {
        setPageView(state, data) {
            state.pageView = data
        },
        setWorkingMode(state, data) {
            state.workingMode = data
        },
        setTaskId(state, data) {
            state.taskId = data || ''
            if (data) sessionStorage.setItem(process.env.VUE_APP_TASK_TABLE_ROW_ID, data)
            else sessionStorage.removeItem(process.env.VUE_APP_TASK_TABLE_ROW_ID)
        },
        setTaskTypeId(state, data) {
            state.taskTypeId = data
        },
        setKafkaRunnerData(state, data) {
            state.kafkaRunnerData = data
        },
        setRunnerData(state, data) {
            state.runnerData = data
        },
        setRunnerContent(state, data) {
            state.runnerContent = data || {}
        },
        setRunnerConfig(state, data) {
            state.runnerConfig = data
        },
        setAttackChannelList(state, data) {
            state.attackChannelList = data || []
        },
        setAttackList(state, data) {
            state.attackList = data || []
        },
        setTaskDetails(state, data) {
            state.taskDetails = data
        },
        setTaskMessage(state, data) {
            if (data?.taskId && state.taskDetails?.taskId === data?.taskId) state.taskDetails = data
            state.channelTaskDetails = data
        },
        setAttackStatus(state, data) {
            state.attackStatus = data
        },
        setTaskStatusList(state, data) {
            state.taskStatusList = data || []
        },
        setTxSignalData(state, data) {
            state.txSignalData = data || ''
        },
        setAttackSignalData(state, data) {
            state.attackSignalData = data || ''
        },
        setStepData(state, data) {
            state.stepData = data || ''
        },
        setAdsorbData(state, data) {
            state.adsorbData = data || []
        },
        setQueryTaskPage(state) {
            state.queryTaskPage += 1
        },
        setDeviceConfig(state, data) {
            state.deviceConfig = data || {}
        },
        setModeDialogData(state, data) {
            state.modeDialogData.satelliteId = data?.satelliteId || ''
            state.modeDialogData.satelliteName = data?.satelliteName || ''
        },
        setUeClassOptions(state, data) {
            state.ueClassOptions = data;
        },
    },
    //对state数据进行计算
    actions: {
        getTaskId({commit}) {
            return new Promise((resolve) => {
                const taskId = sessionStorage.getItem(process.env.VUE_APP_TASK_TABLE_ROW_ID) || ''
                commit("setTaskId", taskId)
                resolve(taskId)
            })
        },
        getTaskTypeId({state}) {
            return new Promise((resolve) => {
                resolve(state.taskTypeId)
            })
        },
        getKafkaRunnerData({commit}) {
            return new Promise((resolve) => {
                getKafkaRunnerStatus().then((res) => {
                    const data = res?.data
                    commit('setKafkaRunnerData', data)
                    resolve(data)
                }).catch(() => {
                    commit('setKafkaRunnerData', null)
                    resolve()
                })
            })
        },
        getTaskStatusList({commit}, checkRec) {
            return new Promise((resolve) => {
                let obj = {
                    checkRec: checkRec || false
                }
                getTaskStatusListApi(obj).then((res) => {
                    const data = res?.data
                    commit('setTaskStatusList', data)
                    resolve(data)
                }).catch(() => {
                    commit('setTaskStatusList', [])
                    resolve([])
                })
            })
        },
        getTaskDetails({commit}, taskId) {
            return new Promise((resolve) => {
                if (!taskId) {
                    commit('setTaskId', '')
                    commit('setTaskDetails', '')
                    resolve('')
                    return
                }
                let obj = {
                    taskId: taskId
                }
                getVoByTaskIdApi(obj).then((res) => {
                    const data = res.data || ''
                    if (data) {
                        commit('setTaskDetails', data)
                        resolve(data)
                    } else {
                        commit('setTaskId', '')
                        commit('setTaskDetails', '')
                        commit('setPageView', 'main')
                        resolve('')
                    }
                }).catch((e) => {
                    commit('setTaskId', '')
                    commit('setTaskDetails', '')
                    commit('setPageView', 'main')
                    resolve('')
                    console.log(e)
                })
            })
        },
        getRunnerData({commit}) {
            return new Promise((resolve, reject) => {
                getRunnerVO().then((res) => {
                    const data = res?.data || ''
                    commit('setRunnerData', data)
                    resolve(data)
                }).catch((e) => {
                    ElMessage.error("获取Ⅰ型行动模式异常")
                    console.log(e)
                    reject('')
                })
            })
        },
        getRunnerConfig({commit}, obj) {
            return new Promise((resolve) => {
                getSysConfigApi(obj).then((res) => {
                    const data = res?.data || {}
                    let {configValue} = data
                    if (configValue) configValue = stringToJson(configValue) || {}
                    else configValue = {}
                    commit('setRunnerConfig', data)
                    commit('setRunnerContent', configValue)
                    resolve(configValue)
                }).catch((e) => {
                    ElMessage.error("获取行动模式服务异常")
                    console.log(e)
                    resolve('')
                })
            })
        }
    },
    //模块化管理store（仓库）
    modules: {}
}