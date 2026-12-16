<template />
<script setup>
import { onMounted, reactive } from "vue";
import { isString, stringToJson } from "@/utils/commonUtil";
import { ElMessage } from "element-plus";
import { throttle } from '@/utils/commonUtil'
import { ElNotification } from 'element-plus'
import { useStore } from "vuex";
import ATTACK_TYPE from "/public/json/ATTACK_TYPE.json";

const store = useStore();

const wsService = reactive({
  connecting: false,
  channel: null
})

// let sysConfig = computed(() => store.state.sysConfig)
let newData = [];

function goSubmitSingalData() {
  store.commit('setSignalData', newData)
  store.commit('setTargetData', newData)
  newData = [];
}

let sysData = [];

function goSubmitSystemData() {
  store.commit('setSystemData', sysData)
  sysData = [];
}

const initWebsocket = async () => {

  if (wsService.connecting) return
  // const webSocket = new WebSocket(process.env.VUE_APP_WS_SERVICE_API);
  const webSocket = new WebSocket(`ws://${store.state.sysConfig.socketIp || window.location.hostname}:${store.state.sysConfig.socketPort || '8080'}/wsBgan/other`);
  wsService.channel = webSocket
  webSocket.binaryType = "arraybuffer"

  webSocket.onopen = () => {
    wsService.connecting = true
    console.log("Websocket connected")
  }

  let sbFn = throttle(goSubmitSingalData.bind(), 500);

  let sysFn = throttle(goSubmitSystemData.bind(), 500);

  webSocket.onmessage = (e) => {
    let res = e.data
    if (isString(res)) {
      res = stringToJson(res)
      if (!res) return;
      const { code, data, level, msg } = res
      if (level && msg) ElMessage({ message: msg, type: level })
      // console.log(code,data,level,msg)

      switch (code) {
        case 0x10://SignalData
          newData = [...newData, ...[data]];
          sbFn();
          break;
        case 0x11://卫星位置
          break;
        case 0x12://前向频率
          break;
        case 0x13://区域波束
          break;
        case 0x14://窄点波束
          break;
        case 0x15://返向频率
          break;
        case 0x20://目标位置
          break;
        case 0x21://话音业务
          store.commit('setMessageList', stringToJson(data))
          break;
        case 0x22://短消息业务
          store.commit('setMessageList', stringToJson(data))
          break;
        case 0x23://分组业务
          store.commit('setMessageList', stringToJson(data))
          break;
        case 0x41://B_SIGNAL_DECODE_SOFT_MONITOR_COMMAND
          break;
        case 0x42://MAINTENANCE_SOFT_MONITOR_COMMAND
          break;
        case 0x43://ATTACK_SOFT_MONITOR_COMMAND
          break;
        case 0x44://DATA_RESTORE_SOFT_MONITOR_COMMAND
          break;
        case 0x50://下发控制波束
          break;
        case 0x51://下发控守通道
          break;
        case 0x52://FPGA数据输出存储控制
          break;
        case 0x54://严控用户
          break;
        case 0x60://设备配置
          break;
        case 0x6B:
          const powerAmplifierInfo = stringToJson(data)
          if (!powerAmplifierInfo) return;
          store.commit('setPowerAmplifierInfo', powerAmplifierInfo)
          break;
        case 0xA1://下发攻击模式
          break;
        case 0xA2://Ⅰ型攻击任务下发
          break;
        case 0xB1://攻击模式命令响应
          store.commit('setRunnerData', data)
          break;
        case 0xB2://攻击任务命令响应
          break;
        case 0xB3://攻击模式下 接收和攻击通道状态上报
          const objs = stringToJson(data)
          const { channelList, attackList } = objs || {}
          store.commit('setAttackChannelList', channelList)
          store.commit('setAttackList', attackList)
          break;
        case 0xB4://攻击发送数据参数上报
          store.commit('setAttackSignalData', data)
          sysData = [...sysData, ...[data]];
          sysFn()
          break;
        case 0xB5://攻击模式状态
          break;
        case 0xB6://攻击模式IⅡⅢ的任务状态(处理的业务逻辑相同合并为一后续有需要再分开)
          store.commit('setTaskMessage', data)
          store.commit('setQueryTaskPage')
          break;
        case 0xB7://攻击模式Ⅱ的用户状态
          break;
        case 0xB8://攻击模式Ⅲ的任务状态
          break;
        case 0xB9://攻击模式任务状态
          store.commit('setStepData', data)
          break;
        case 0xBA://Ⅱ型吸附终端的状态
          store.commit('setAdsorbData', data)
          break;
        case 0xBC://调试模式 按载荷类型发射数据状态
          break;
        case 0xBD:
          break;
        case 0xC9:// 模式I的用户跟踪情况
          // console.log(data)
          break;
        case 0x200://发送task状态至前端
          store.commit('setTaskStatusList', data)
          break;
        case 0x201://发送tx_signal_Data至前端
          store.commit('setTxSignalData', data)
          sysData = [...sysData, ...[data]];
          sysFn()
          break;
        case 0x202://D2000/Arm机器运行状态
          break;
        case 0x203://温度与电压
          break;
        case 0x204://有存在板内task不匹配情况，前端需要主动查询一遍
          break;
        case 0x207://第三方下发，前端需要主动查询一遍
          store.commit('setQueryTaskPage')
          if (data) {
            const { name, spotBeamId, taskTypeId, imsi, tbcnid, duration } = data || {}
            ElNotification.success({
              title: '第三方下发行动',
              position: 'bottom-left',
              offset: 300,
              duration: 30000,
              dangerouslyUseHTMLString: true,
              message: `任务名称：${name}<br />波束号：${spotBeamId || '--'}<br />行动模式：${ATTACK_TYPE[taskTypeId]?.label}<br />IMSI：${imsi}`
            })
          }
          break;
        case 0x209://发送数据备份状态至前端
          store.commit('setBackupsTaskStatus')
          break;
        case 0x210://发送自动控守信息至前端
          store.commit('setSpotBeamControl', data)
          break;
        case 0x211:
          store.commit('setAttackChannel', data)
          break;
        case 0x212:
          store.commit('setSysStatus', data)
          break;
        case 0x1111://发送数据备份状态至前端
          store.commit('setBatData', data)
          break;
      }
    }
  }

  webSocket.onclose = () => {
    // console.log("Websocket disconnected")
    wsService.connecting = false
    setTimeout(() => {
      // console.log("Websocket reconnect")
      initWebsocket()
    }, 3000)
  }

  webSocket.onerror = (e) => {
    // console.log("Websocket error observed:", e)
  }
}

const initWebChannelInfoList = async () => {
  const webSocket = new WebSocket(`ws://${store.state.sysConfig.socketIp || window.location.hostname}:${store.state.sysConfig.socketPort || '8080'}/wsBgan/channelInfoList`);
  webSocket.onmessage = (e) => {
    let res = e.data
    if (isString(res)) {
      res = stringToJson(res)
      if (!res) return
      const { code, data, level, msg } = res
      if (level && msg) ElMessage({ message: msg, type: level })

      switch (code) {
        case 0x61://控守列表
          const controlChannelData = stringToJson(data)
          if (!controlChannelData) return;
          store.commit('setControlChannelData', controlChannelData)
          break;
      }
    }
  }
}
const initWebNarrowFreqInfo = async () => {
  const webSocket = new WebSocket(`ws://${store.state.sysConfig.socketIp || window.location.hostname}:${store.state.sysConfig.socketPort || '8080'}/wsBgan/narrowFreqInfo`);
  webSocket.onmessage = (e) => {
    let res = e.data
    if (isString(res)) {
      res = stringToJson(res)
      if (!res) return
      const { code, data, level, msg } = res
      if (level && msg) ElMessage({ message: msg, type: level })
      store.commit("setNarrowFreqInfo", stringToJson(data))
    }
  }
}
const initWebOther = async () => {
  let sbFn = throttle(goSubmitSingalData.bind(), 500);

  let sysFn = throttle(goSubmitSystemData.bind(), 500);
  const webSocket = new WebSocket(`ws://${store.state.sysConfig.socketIp || window.location.hostname}:${store.state.sysConfig.socketPort || '8080'}/wsBgan/other`);
  webSocket.onmessage = (e) => {
    let res = e.data
    if (isString(res)) {
      res = stringToJson(res)
      if (!res) return
      const { code, data, level, msg } = res
      if (level && msg) ElMessage({ message: msg, type: level })

      switch (code) {
        case 0x10://SignalData
          newData = [...newData, ...[data]];
          sbFn();
          break;
        case 0x11://卫星位置
          break;
        case 0x12://前向频率
          break;
        case 0x13://区域波束
          break;
        case 0x14://窄点波束
          break;
        case 0x15://返向频率
          break;
        case 0x20://目标位置
          break;
        case 0x21://话音业务
          store.commit('setMessageList', stringToJson(data))
          break;
        case 0x22://短消息业务
          store.commit('setMessageList', stringToJson(data))
          break;
        case 0x23://分组业务
          store.commit('setMessageList', stringToJson(data))
          break;
        case 0x41://B_SIGNAL_DECODE_SOFT_MONITOR_COMMAND
          break;
        case 0x42://MAINTENANCE_SOFT_MONITOR_COMMAND
          break;
        case 0x43://ATTACK_SOFT_MONITOR_COMMAND
          break;
        case 0x44://DATA_RESTORE_SOFT_MONITOR_COMMAND
          break;
        case 0x50://下发控制波束
          break;
        case 0x51://下发控守通道
          break;
        case 0x52://FPGA数据输出存储控制
          break;
        case 0x54://严控用户
          break;
        case 0x60://设备配置
          break;
        case 0x6B:
          const powerAmplifierInfo = stringToJson(data)
          if (!powerAmplifierInfo) return;
          store.commit('setPowerAmplifierInfo', powerAmplifierInfo)
          break;
        case 0xA1://下发攻击模式
          break;
        case 0xA2://Ⅰ型攻击任务下发
          break;
        case 0xB1://攻击模式命令响应
          store.commit('setRunnerData', data)
          break;
        case 0xB2://攻击任务命令响应
          break;
        case 0xB3://攻击模式下 接收和攻击通道状态上报
          const objs = stringToJson(data)
          const { channelList, attackList } = objs || {}
          store.commit('setAttackChannelList', channelList)
          store.commit('setAttackList', attackList)
          break;
        case 0xB4://攻击发送数据参数上报
          store.commit('setAttackSignalData', data)
          sysData = [...sysData, ...[data]];
          sysFn()
          break;
        case 0xB5://攻击模式状态
          break;
        case 0xB6://攻击模式IⅡⅢ的任务状态(处理的业务逻辑相同合并为一后续有需要再分开)
          store.commit('setTaskMessage', data)
          store.commit('setQueryTaskPage')
          break;
        case 0xB7://攻击模式Ⅱ的用户状态
          break;
        case 0xB8://攻击模式Ⅲ的任务状态
          break;
        case 0xB9://攻击模式任务状态
          store.commit('setStepData', data)
          break;
        case 0xBA://Ⅱ型吸附终端的状态
          store.commit('setAdsorbData', data)
          break;
        case 0xBC://调试模式 按载荷类型发射数据状态
          break;
        case 0xBD:
          break;
        case 0xC9:// 模式I的用户跟踪情况
          // console.log(data)
          break;
        case 0x200://发送task状态至前端
          store.commit('setTaskStatusList', data)
          break;
        case 0x201://发送tx_signal_Data至前端
          store.commit('setTxSignalData', data)
          sysData = [...sysData, ...[data]];
          sysFn()
          break;
        case 0x202://D2000/Arm机器运行状态
          break;
        case 0x203://温度与电压
          break;
        case 0x204://有存在板内task不匹配情况，前端需要主动查询一遍
          break;
        case 0x207://第三方下发，前端需要主动查询一遍
          store.commit('setQueryTaskPage')
          if (data) {
            const { name, spotBeamId, taskTypeId, imsi, tbcnid, duration } = data || {}
            ElNotification.success({
              title: '第三方下发行动',
              position: 'bottom-left',
              offset: 300,
              duration: 30000,
              dangerouslyUseHTMLString: true,
              message: `任务名称：${name}<br />波束号：${spotBeamId || '--'}<br />行动模式：${ATTACK_TYPE[taskTypeId]?.label}<br />IMSI：${imsi}`
            })
          }
          break;
        case 0x209://发送数据备份状态至前端
          store.commit('setBackupsTaskStatus')
          break;
        case 0x210://发送自动控守信息至前端
          store.commit('setSpotBeamControl', data)
          break;
        case 0x211:
          store.commit('setAttackChannel', data)
          break;
        case 0x212:
          store.commit('setSysStatus', data)
          break;
        case 0x1111://发送数据备份状态至前端
          store.commit('setBatData', data)
          break;
      }
    }
  }
}
let sysConfig = reactive({
  data: {}
})
onMounted(async () => {

  sysConfig.data = await store.dispatch("getSysJsonConfig");
  // initWebsocket()
  initWebChannelInfoList()
  initWebNarrowFreqInfo()
  initWebOther()
})

</script>