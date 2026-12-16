<template>
  <DivTitle :titleName="titleName"/>
  <div class="mode-bg">
    <el-icon class="map-icon" @click="modeDialog.model = true">
      <svg-icon name="setting"/>
    </el-icon>
    <div class="mode-box-bg">
      <div class="mode-info">
        <div style="display: flex;">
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
  <ModeDialog :modeDialog="modeDialog"/>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import SvgIcon from "@/components/SvgIcon/index.vue";
import {computed, onMounted, onUnmounted, reactive, ref, watch} from "vue";
import ModeDialog from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/MainView/ModeDialog.vue";
import {ElMessage} from "element-plus";
import {updateRunner, saveRunner} from "@/api/HomeViews/ControlViews/ControlViews1";
import {intTimeToHms} from "@/utils/commonUtil";
import {isEmpty, isEmptyObject} from "@/utils/ChecksUtils";

import AttackAnimate from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/MainView/AttackAnimate.vue"
import AttackAnimateTime
  from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/MainView/AttackAnimateTime.vue"

import {useStore} from "vuex";

const store = useStore();

const workingMode = computed(() => store.state.systemConfig.basicConfig.workingMode)

const runnerData = computed(() => store.state.controlView1.runnerData)

const runnerContent = computed(() => store.state.controlView1.runnerContent)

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

const titleName = ref('系统信号生成模式')

const modeDialog = reactive({
  model: false,
  isEdit: true
})

const formTask = reactive({
  runnerTime: '',
  runnerTimePlay: null,
})

const startRunner = async () => {
  const attackStatus = await store.dispatch('getKafkaRunnerData')
  if (!attackStatus) {
    ElMessage.warning("行动模块已超时，请检查设备环境。")
    return;
  }
  if (isEmptyObject(runnerContent.value)) {
    modeDialog.model = true
    ElMessage.warning("行动模式配置为空，请检查设备环境。")
    return;
  }
  const {
    ipv4AddressGateware,
    primaryDNSServerAddress,
    secondaryDNSServerAddress,
    satelliteId,
    sateLocation,
    globalFreq,
    regional,
    narrow,
    adsorptionUser
  } = runnerContent.value
  let regionalRetFreq = []
  if (regional) {
    const list = regional?.retList || []
    regionalRetFreq = list.map(item => {
      return item?.freq
    }).filter(item => !isEmpty(item))
  }
  let narrowRetFreq = []
  if (narrow) {
    const list = narrow?.retList || []
    narrowRetFreq = list.map(item => {
      return item?.freq
    }).filter(item => !isEmpty(item))
  }
  let obj = {
    ipv4AddressGateware: ipv4AddressGateware,
    primaryDNSServerAddress: primaryDNSServerAddress,
    secondaryDNSServerAddress: secondaryDNSServerAddress,
    satelliteId: satelliteId,
    workingMode: workingMode.value,
    sateLocation: sateLocation || '',
    globalFreq: globalFreq || '',
    regionalSpotBeamId: regional?.spotBeamId || '',
    regionalFreq: regional?.fwd || '',
    regionalRetFreq: regionalRetFreq,
    narrowSpotBeamId: narrow?.spotBeamId || '',
    narrowFreq: narrow?.fwd || '',
    narrowRetFreq: narrowRetFreq,
    adsorptionUser: adsorptionUser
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

//控制开关按钮的启停
function changeBtn(data) {
  if (data === 0) {
    startRunner()
  }
  if (data === 2) {
    stopRunner();
  }
}

const runnerTimer = (runningTime) => {
  if (!runningTime) return;
  if (formTask.runnerTimePlay) clearInterval(formTask.runnerTimePlay)
  formTask.runnerTimePlay = setInterval(() => {
    formTask.runnerTime = intTimeToHms(runningTime)
    runningTime += 1000
  }, 1000)
}


const initView = async () => {
  const configValue = await store.dispatch('getRunnerConfig', {configKey: "WORKING_MODE_2"}) || {}
  if (isEmptyObject(configValue)) {
    modeDialog.model = true
    return
  }
  await store.dispatch('getRunnerData')
  await store.dispatch('getBasicConfig')
}

onMounted(() => {
  initView()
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

      .mode-btn-time {
        position: absolute;
        right: 50%;
        top: 10%;
      }

      .mode-btn-bg {
        position: absolute;
        width: 200px;
        height: 200px;
        top: 65%;
        left: 50%;
        transform: translate(-50%, -50%) scaleX(-1);
      }
    }

    .mode-box-info {
      margin: 0;
      padding: 0;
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