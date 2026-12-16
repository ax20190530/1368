<template>
  <div style="position: absolute;z-index: 999;left: 170px;top: -32px;">
    <AttackAnimateTime :time="formTask.runnerTime"/>
    <div style="position: relative;left: 150px;top: -6px;">
      <el-button size="small" @click="toTargetPage">
        目标态势
        <el-icon><Promotion /></el-icon>
      </el-button>
      <el-button size="small" @click="emits('openDrawer','list')">任务列表</el-button>
      <el-button size="small" @click="emits('openDrawer','interdict')">区域阻断</el-button>
    </div>
  </div>
</template>
<script setup>
import {computed, onMounted, onUnmounted, reactive, ref, watch} from "vue";
import {saveOrUpdateSpotBeamConf} from "@/api/HomeViews/SituationalViews/SituationalViews1";
import {ElMessage} from "element-plus";
import {updateRunner, saveRunner} from "@/api/HomeViews/ControlViews/ControlViews1";
import {
  intTimeToHms,
} from "@/utils/commonUtil";
import AttackAnimateTime
  from "@/components/HomeViews/ControlViews/ControlView1/TaskView1/MainView/AttackAnimateTime.vue"

import {useStore} from "vuex";
import {Promotion} from "@element-plus/icons-vue";
import router from "@/router";
import {openOrFocusTab} from "@/utils/openTab";

const store = useStore();

const emits = defineEmits(['openDrawer'])

const workingMode = computed(() => store.state.systemConfig.basicConfig.workingMode)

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

const toTargetPage = () => {
  openOrFocusTab('/home/action/targetSituation',"targetSituation")
}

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
  data = data || 0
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

.mode-time {
  width: 141px;
  height: 36px;
  position: absolute;
  z-index: 999;
  bottom: 332px;
  left: 9px;
}

.fade-active, .fade-leave-active {
  transition: opacity 1s ease, transform 1s ease;
}

.fade-enter-form, .fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

.mode-opacity {
  opacity: 1;
}

.mode-content {
  transition: all .8s;
  height: 240px;
  width: 400px;
  position: absolute;
  z-index: 999;
  border: 2px solid #1a3f72;
  background: var(--bgColor1);
  bottom: 90px;
  left: 10px;

  .content-bg {
    height: calc(100% - 40px);
    background: var(--bgColor3);
    position: relative;

    .animate-bg {
      height: 100%;
      width: 100%;
      display: flex;
      justify-content: space-around;
      align-items: center;

      .animate-size {
        height: 160px;
        width: 160px;
        transform: scaleX(-1);
        scale: 0.8;
      }

      .btn-group-bg {
        display: grid;
        align-items: center;

        .el-button + .el-button {
          margin: 0;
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
