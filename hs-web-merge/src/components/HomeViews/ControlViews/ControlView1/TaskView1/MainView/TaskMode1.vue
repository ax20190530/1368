<template>
  <DivTitle :titleName="titleName"/>
  <div class="mode-bg">
    <el-icon class="map-icon" @click="settingDialog.model = true">
      <svg-icon name="setting"/>
    </el-icon>
    <div class="mode-box-bg">
      <div class="mode-info">
        <div class="mode-info-content">
          <div class="mode-btn-time">
            <AttackAnimateTime :time="formTask.runnerTime"/>
          </div>
          <div class="mode-btn-bg">
            <AttackAnimate @changeBtn="changeBtn" :state="runnerData?.status || 0"/>
          </div>
        </div>
      </div>
    </div>
  </div>
  <div>
    <el-dialog width="1250" destroy-on-close draggable v-model="settingDialog.model" :show-close="!settingDialog.check"
               :close-on-click-modal="!settingDialog.check" :close-on-press-escape="!settingDialog.check"
               title="设备配置">
      <div class="satellite-dialog-bg">
        <div class="view-heard">

        </div>
        <SatelliteSelect @selectOperate="selectOperate" :formMap="deviceConfig"/>
      </div>
      <template #footer>
        <el-button v-if="!settingDialog.check" @click="settingDialog.model = false">取消</el-button>
        <el-button type="primary" @click="saveConf" :loading="settingDialog.loading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import SvgIcon from "@/components/SvgIcon/index.vue";
import {computed, onMounted, onUnmounted, reactive, ref, watch} from "vue";
import SatelliteSelect from "@/components/HomeViews/SituationalViews/SatelliteSelect.vue";
import {saveOrUpdateSpotBeamConf} from "@/api/HomeViews/SituationalViews/SituationalViews1";
import {ElMessage} from "element-plus";
import {updateRunner, saveRunner} from "@/api/HomeViews/ControlViews/ControlViews1";
import {
  intTimeToHms,
  jsonToString,
  stringToJson
} from "@/utils/commonUtil";
import {commandControlChannel, commandControlSpotBeam} from "@/api/Kafka/Kafka";
import AttackAnimate from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/MainView/AttackAnimate.vue"
import AttackAnimateTime
  from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/MainView/AttackAnimateTime.vue"

import {useStore} from "vuex";

const store = useStore();

let workingModeList = computed(function () {
  return store.state.systemConfig.workingModeList;
})
const workingMode = computed(() => store.state.systemConfig.basicConfig.workingMode)

//设备配置
const deviceConfig = computed(() => store.state.controlView1.deviceConfig)

const runnerData = computed(() => store.state.controlView1.runnerData)

watch(runnerData, value => {
  value = value || ''
  const {status, runningTime} = value
  if (status === 2) {
    runnerTimer(runningTime)
    return
  }
  clearInterval(formTask.runnerTimePlay)
  formTask.runnerTimePlay = null
  formTask.runnerTime = ''
})

const titleName = ref('返向链路信号生成模式')


const settingDialog = reactive({
  model: false,
  check: false,
  loading: false,
  id: '',
  satelliteId: '',
  globalFreq: '',
  sateLocation: '',
  systemType: '',
  longitude: '',
  latitude: '',
  altitude: '',
  sourceType: '',
  satelliteList: [],
  satelliteLocation: [],
  wideDots: [],//宽点波束
  narrowDots: [],//窄点波束
  cWideDots: [],//控制宽点波束
  cNarrowDots: []//控制窄点波束
})

const formTask = reactive({
  runnerTime: '',
  runnerTimePlay: null,
})


const selectOperate = (data) => {
  settingDialog.satelliteId = data?.satelliteId || ''
  settingDialog.globalFreq = data?.globalFreq || ''
  settingDialog.sateLocation = data?.sateLocation || ''
  settingDialog.longitude = data?.longitude || ''
  settingDialog.latitude = data?.latitude || ''
  settingDialog.altitude = data?.altitude || ''
  settingDialog.sourceType = data?.sourceType || ''
  settingDialog.systemType = data?.systemType || ''
  settingDialog.satelliteList = data?.satelliteList || []
  settingDialog.satelliteLocation = data?.satelliteLocation || []
  settingDialog.wideDots = data?.wideDots || []
  settingDialog.narrowDots = data?.narrowDots || []
  settingDialog.cWideDots = data?.cWideDots || []
  settingDialog.cNarrowDots = data?.cNarrowDots || []
}

const saveConf = () => {
  const {status} = runnerData.value
  if (status !== 0) {
    ElMessage.warning('攻击模式运行中')
    return;
  }
  settingDialog.loading = true
  let obj = {
    satelliteId: settingDialog.satelliteId,
    globalFreq: settingDialog.globalFreq,
    sateLocation: settingDialog.sateLocation,
    systemType: settingDialog.systemType,
    longitude: settingDialog.longitude,
    latitude: settingDialog.latitude,
    altitude: settingDialog.altitude,
    sourceType: settingDialog.sourceType,
    regionalSpotBeamId: jsonToString(settingDialog.cWideDots || []),
    narrowSpotBeamId: jsonToString(settingDialog.cNarrowDots || [])
  }
  saveOrUpdateSpotBeamConf(obj).then((res) => {
    if (res.code !== 200) {
      ElMessage.error('保存设备配置失败')
      return;
    }
    const data = res.data || null
    settingDialog.model = false
    settingDialog.check = false
    settingDialog.id = data?.id
    sendChannelConfig()
    sendSpotBeamConf()
    store.dispatch('getRunnerData')
    ElMessage.success('保存设备配置成功')
  }).catch((e) => {
    console.log(e)
    ElMessage.error('保存设备配置异常')
  }).finally(() => {
    settingDialog.loading = false
  })
}

//手动控守通道
const sendChannelConfig = () => {
  const data = settingDialog.satelliteLocation || []
  const satellite = data.find(item => item?.satelliteId === settingDialog.satelliteId)
  let obj = {
    channalNo: 0,
    frequency: satellite?.primaryFreq || satellite?.alternateFreq || satellite?.receiveFreq,
    daopu: 0,
    gain: 10,
    ADChannalNo: 0,
    beamId: 0,
    bearType: 12,
    priority: 3
  }
  commandControlChannel(obj)
}

//配置波束号
const sendSpotBeamConf = () => {
  const cWideDots = stringToJson(formTask.regionalSpotBeamId || []);
  const cNarrowDots = stringToJson(formTask.narrowSpotBeamId || []);
  let obj = {
    regionalSpotBeamId: cWideDots,
    narrowSpotBeamId: cNarrowDots
  }
  commandControlSpotBeam(obj)
}

const startRunner = async () => {
  const attackStatus = await store.dispatch('getKafkaRunnerData')
  if (!attackStatus) {
    ElMessage.warning("行动模块已超时，请检查设备环境。")
    return;
  }
  let obj = {
    workingMode: workingMode.value
  }
  saveRunner(obj).then((res) => {
    store.commit('setRunnerData', res.data)
  }).catch((e) => {
    console.log(e)
  })
}

const stopRunner = async () => {
  const attackStatus = await store.dispatch('getKafkaRunnerData')
  if (!attackStatus) {
    ElMessage.warning("行动模块已超时，请检查设备环境。")
    return;
  }
  const {runnerId} = runnerData.value
  let obj = {
    runnerId: runnerId
  }
  updateRunner(obj).then((res) => {
    store.commit('setRunnerData', res.data)
  }).catch((e) => {
    console.log(e)
  })
}

const runnerTimer = (runningTime) => {
  if (!runningTime) return;
  if (formTask.runnerTimePlay) clearInterval(formTask.runnerTimePlay)
  formTask.runnerTimePlay = setInterval(() => {
    formTask.runnerTime = intTimeToHms(runningTime)
    runningTime += 1000
  }, 1000)
}

//控制开关按钮的启停
function changeBtn(data) {
  if (data === 0) {
    startRunner()
  }
  if (data === 2) {
    stopRunner();
  }
}


onMounted(() => {
  store.dispatch('getRunnerData')
  store.dispatch('getBasicConfig');
})

onUnmounted(() => {
  if (formTask.runnerTimePlay) clearInterval(formTask.runnerTimePlay)
  formTask.runnerTimePlay = null
})

</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');

.mode-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  background: var(--bgColor1);
  box-sizing: border-box;

  .mode-box-bg {
    height: 100%;
    width: 100%;
    display: flex;
    background: var(--bgColor3);
    position: relative;

    .mode-info {
      display: flex;
      width: 100%;
      flex-direction: column;

      .mode-info-head {
        margin-top: 18%;
        margin-left: 19%;
      }

      .mode-info-content {
        display: flex;
        align-items: center;
        width: 100%;
        height: 100%;
        flex-direction: column;

        .mode-btn-time {
          // position: absolute;
          // right: 50%;
          // top: 10%;
          width: 100px;
          height: 100px;
          margin-top: 20%;
        }

        .mode-btn-bg {
          position: absolute;
          width: 200px;
          height: 200px;
          top: 50%;
          left: 50%;
          transform: translate(-50%, -50%) scaleX(-1);
        }
      }

    }

    .mode-box-info {
      margin: 0px;
      padding: 0px;
      list-style: none;
      position: absolute;
      left: 5%;
      top: 15%;
      font-weight: bold;
      font-size: 18px;

      li {
        span {
          display: inline-block;

          &:nth-child(1) {
            width: 90px;
          }
        }
      }
    }


  }
}

.satellite-dialog-bg {
  width: 100%;
  height: 100%;
  color: #FFFFFF;
  position: relative;
}
</style>