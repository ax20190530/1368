<template>
  <div>
    <el-dialog class="page-dialog" destroy-on-close v-model="props.modeDialog.model" title="设备配置" width="80%">
      <div class="satellite-dialog-bg">
        <div class="satellite-select">
          <SatelliteSelect :isEdit="props.modeDialog.isEdit" @selectOperate="selectOperate"/>
        </div>
        <div class="runner-ready">
          <RunnerReady :readyData="readyData" @readyOperate="readyOperate"/>
        </div>
      </div>
      <template v-if="props.modeDialog.isEdit" #footer>
        <el-button @click="props.modeDialog.model = false">取消</el-button>
        <el-button type="primary" @click="saveConf">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import {computed, reactive} from "vue";
import SatelliteSelect from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/MainView/SatelliteSelect.vue";
import RunnerReady from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/MainView/RunnerReady.vue";
import {ElMessage} from "element-plus";

import {useStore} from "vuex";
import {jsonToString} from "@/utils/commonUtil";
import {savaSysConfigApi} from "@/api/HomeViews/MaintenanceViews/SystemConfig";

const store = useStore();

const props = defineProps({
  modeDialog: Object
})

const status = computed(() => store.state.controlView1.runnerData?.status)

const runnerConfig = computed(() => store.state.controlView1.runnerConfig)

const dialogData = reactive({
  satelliteId: '',
  sLongitude: '',
  sLatitude: '',
  sAltitude: '',
  globalFreq: '',
  sateLocation: '',
  txPower: '',
  regional: [],
  narrow: [],
  adsorptionUser: []
})

const readyData = reactive({
  isEdit: props.modeDialog.isEdit,
  satelliteId: '',
  globalFreq: ''
})

const selectOperate = (data) => {
  dialogData.satelliteId = data?.satelliteId || ''
  dialogData.sateLocation = data?.sateLocation || ''
  dialogData.sLongitude = data?.sLongitude || ''
  dialogData.sLatitude = data?.sLatitude || ''
  dialogData.sAltitude = data?.sAltitude || ''

  readyData.satelliteId = data?.satelliteId || ''
  readyData.globalFreq = data?.globalFreq || ''
}

const readyOperate = (data) => {
  dialogData.ipv4AddressGateware = data?.ipv4AddressGateware || ''
  dialogData.primaryDNSServerAddress = data?.primaryDNSServerAddress || ''
  dialogData.secondaryDNSServerAddress = data?.secondaryDNSServerAddress || ''
  dialogData.globalFreq = data?.globalFreq || ''
  dialogData.txPower = data?.txPower || ''
  dialogData.regional = data?.regional || ''
  dialogData.narrow = data?.narrow || ''
  dialogData.adsorptionUser = data?.adsorptionUser || []
}

const saveConf = () => {
  if (status.value && status.value !== 0) {
    ElMessage.warning('攻击模式运行中')
    return;
  }
  let {adsorptionUser, ipv4AddressGateware, primaryDNSServerAddress, secondaryDNSServerAddress} = dialogData
  adsorptionUser = adsorptionUser || []
  dialogData.adsorptionUser = adsorptionUser.map(item => {
    return {
      ...item,
      ipv4AddressGateware,
      primaryDNSServerAddress,
      secondaryDNSServerAddress,
    }
  })
  let obj = {
    ...runnerConfig.value,
    configValue: jsonToString(dialogData) || null
  }
  savaSysConfigApi(obj).finally(() => {
    store.dispatch('getRunnerConfig', {configKey: "WORKING_MODE_2"})
    props.modeDialog.model = false
  })
}

</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');

.satellite-dialog-bg {
  width: 100%;
  height: 100%;
  color: #FFFFFF;
  position: relative;

  .satellite-select {
    margin-bottom: 20px
  }

  .runner-ready {
    height: calc(100% - 315px);
  }
}

:deep(.page-dialog) {
  height: 80%;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  margin: 0;

  .el-dialog__body {
    height: calc(100% - 116px);
    box-sizing: border-box;
    color: #FFFFFF;
  }
}
</style>