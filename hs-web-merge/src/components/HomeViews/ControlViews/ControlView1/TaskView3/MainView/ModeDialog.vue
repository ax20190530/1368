<template>
  <el-dialog width="1250" destroy-on-close draggable v-model="props.modeDialog.model" title="设备配置">
    <div class="satellite-dialog-bg">
      <SatelliteSelect :isEdit="props.modeDialog.isEdit" @selectOperate="selectOperate"/>
    </div>
    <template v-if="props.modeDialog.isEdit" #footer>
      <el-button @click="props.modeDialog.model = false">取消</el-button>
      <el-button type="primary" @click="saveConf">保存</el-button>
    </template>
  </el-dialog>
</template>
<script setup>
import {computed, reactive} from "vue";
import SatelliteSelect from "@/components/HomeViews/ControlViews/ControlView1/TaskView3/SatelliteSelect.vue";
import {ElMessage} from "element-plus";

import {useStore} from "vuex";

const store = useStore();

const props = defineProps({
  modeDialog: Object
})

const status = computed(() => store.state.controlView1.runnerData?.status)

const dialogData = reactive({
  satelliteId: '',
  satelliteName: ''
})

const selectOperate = (data) => {
  dialogData.satelliteId = data?.satelliteId
  dialogData.satelliteName = data?.satelliteName
}

const saveConf = () => {
  if (status.value !== 0) {
    ElMessage.warning('攻击模式运行中')
    return;
  }
  props.modeDialog.model = false
  store.commit("setModeDialogData", dialogData)
}


</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');

.satellite-dialog-bg {
  width: 100%;
  height: 100%;
  color: #FFFFFF;
  position: relative;
}
</style>