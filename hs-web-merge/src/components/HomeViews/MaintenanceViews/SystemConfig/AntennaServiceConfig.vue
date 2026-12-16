<template v-if="props.visible">
  <el-dialog class="dialog-style" title="收发机配置" width="400" draggable @close="emits('close')"
             v-model="props.visible">
    <div class="trans-seciver-config">
      <el-form :model="form.data" label-position="left" :rules="antennaServiceForm" ref="formRef">
        <el-form-item label="设备名称" label-width="120" required>
          <el-input :disabled="true" v-model="form.data.deviceName" placeholder="请输入名称"/>
        </el-form-item>
        <el-form-item label="IP" label-width="120" required prop="ipAddr">
          <el-input v-model="form.data.ipAddr" placeholder="请输入ip地址"/>
        </el-form-item>
        <el-form-item label="端口" label-width="120" required prop="ipPort">
          <el-input v-model.number="form.data.ipPort" placeholder="请输入端口"/>
        </el-form-item>
        <el-form-item label="经度" label-width="120" required prop="longitude">
          <el-input v-model="form.data.longitude" @input="handleFloatInput" placeholder="请输入经度"/>
        </el-form-item>
        <el-form-item label="频率" label-width="120" required prop="beaconFrequency">
          <el-input v-model.number="form.data.beaconFrequency" placeholder="请输入频率"/>
        </el-form-item>
      </el-form>
    </div>
    <div class="dialog-bottom">
      <el-button class="cancel-btn" @click="emits('close')">取消</el-button>
      <el-button class="confirm-btn" type="primary" @click="submit(formRef)">提交</el-button>
    </div>
  </el-dialog>
</template>
<script setup>

import {ref, reactive, onMounted, onUnmounted} from 'vue';
import {useStore} from "vuex";
import {getSysConfigApi, saveAntennaInfoApi} from '@/api/HomeViews/MaintenanceViews/SystemConfig.js';
import {antennaServiceForm} from '@/utils/formRuleUtil.js'

const emits = defineEmits(['close'])
import {ElMessage} from "element-plus";
import {deepClone, getName} from "@/utils/commonUtil";

const props = defineProps(['visible', 'form', 'model', 'checked']);
const store = useStore();

let formRef = ref();
let form = reactive({
  data: {
    deviceName: '',
    deviceType: 0,
    ipAddr: '',
    ipPort: '',
    longitude: '',
    beaconFrequency: ''
  }
})

let newArr = [{
  name: '',
  ip: '',
  port: '',
  power: ''
}];

let update;

function getConfig() {
  getSysConfigApi({
    configKey: `ANTENNA_CONFIG_WORK_MODEL_${props.model}`
  }).then(res => {
    if (res.data) {
      newArr = JSON.parse(res.data.configValue);

      if (!newArr[props.checked.id]) {
        newArr[props.checked.id] = {
          deviceName: getName(props.model, 'ANTENNA', props.checked.id),
          deviceType: 0,
          beaconFrequency: '',
          ipAddr: '',
          ipPort: '',
          longitude: ''
        }
      }
      update = res.data.id;

      form.data = newArr[props.checked.id || 0]
    }
  }).catch(err => console.log(err));
}

const handleFloatInput = (value) => {
  if (!value) return ''
  value = value.replace(/[^0-9.]/g, '')
  if (value.split(".").length > 2) value = value.split(".").slice(0, 2).join('.')
  form.data.longitude = value
}

getConfig();

function submit(formRef) {
  formRef.validate((valid) => {
    if (valid) {
      newArr[props.checked.id || 0] = form.data;
      newArr[props.checked.id || 0].deviceName = newArr[props.checked.id || 0].deviceName || getName(props.model, 'ANTENNA', props.checked.id);
      saveAntennaInfoApi({
        configKey: `ANTENNA_CONFIG_WORK_MODEL_${props.model}`,
        configValue: JSON.stringify(newArr),
        details: '',
        id: update,
        updateTime: ''
      }).then(res => {
        ElMessage.success("修改成功");
        emits('close');
        getConfig();
      }).catch(err => ElMessage.error("修改失败"));

    }
  })
}

const keyDown = (e) => {
  if ((e.key === 'Enter' || e.keyCode === 13) && props.visible === true) submit(formRef.value)
}

onMounted(() => {
  window.addEventListener("keydown", keyDown)
})

onUnmounted(() => {
  window.removeEventListener("keydown", keyDown)
})

</script>

<style lang="scss" scoped>
.trans-seciver-config {
  margin-top: 20px;
}
</style>
