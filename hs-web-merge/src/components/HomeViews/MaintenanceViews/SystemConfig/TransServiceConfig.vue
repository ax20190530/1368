<template v-if="props.visible">
  <el-dialog class="dialog-style" title="功放配置" width="420" draggable @close="emits('close')"
             v-model="props.visible">
    <div class="trans-seciver-config">
      <el-form :model="form.data" label-position="left" :rules="transSceiverForm" ref="formRef">
        <el-form-item label="name" label-width="140" required>
          <el-input :disabled="true" v-model="form.data.name" placeholder="请输入名称"/>
        </el-form-item>
        <el-form-item label="IP" label-width="140" required prop="ip">
          <el-input v-model="form.data.ip" placeholder="请输入ip地址"/>
        </el-form-item>
        <el-form-item label="端口" label-width="140" required prop="port">
          <el-input v-model="form.data.port" placeholder="请输入端口"/>
        </el-form-item>

        <el-divider v-if="!(props.model === 2 && props.checked.id === 1)" />

        <el-form-item v-if="!(props.model === 2 && props.checked.id === 1)" label="卫星信号接收增益" label-width="140">
          <span>{{form.data.AD0Gain}} dB</span>
        </el-form-item>

        <el-divider />

        <el-form-item label="接收衰减值" label-width="140" required prop="JSSJ">
          <div class="unit-form-line">
            <el-input style="margin-right: 10px;" v-model.number="form.data.JSSJ"/>
            <span class="unit-block" style="width:80px;text-align: left;">dB</span>
          </div>
        </el-form-item>
        <el-form-item label="终端信号接收增益" label-width="140">
          <span>{{form.data.AD1Gain}} dB</span>
        </el-form-item>

        <el-divider v-if="!(props.model === 2 && props.checked.id === 0)" />

        <el-form-item label="发射衰减值" v-if="!(props.model === 2 && props.checked.id === 0)" label-width="140" required prop="GFSJ">
          <div class="unit-form-line">
            <el-input v-model.number="form.data.GFSJ" placeholder="0-62" @input="stepValue('GFSJ')"/>
            <span class="unit-block" style="width:80px"><span style="font-size:12px">(x0.5)</span> dB</span>
          </div>
        </el-form-item>

        <el-form-item v-if="!(props.model === 2 && props.checked.id === 0)" label="发射信号增益" label-width="140">
          <span>{{form.data.DAGain}} dB</span>
        </el-form-item>
        <el-form-item v-if="!(props.model === 2 && props.checked.id === 0)" label="发射信号饱和值" label-width="140">
          <span>{{form.data.DAMax}} dBm</span>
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

import {ref, reactive, computed, onMounted, onUnmounted, watch} from 'vue';
import {useStore} from "vuex";
import {savaSysConfigApi, getSysConfigApi} from '@/api/HomeViews/MaintenanceViews/SystemConfig.js';
import {transSceiverForm} from '@/utils/formRuleUtil.js'

const emits = defineEmits(['close'])
import {ElMessage} from "element-plus";
import {deepClone, getName} from "@/utils/commonUtil";

const props = defineProps(['visible', 'form', 'model', 'checked']);
const store = useStore();

const powerAmplifierInfo = computed(() => store.state.websocketData.powerAmplifierInfo)
watch(powerAmplifierInfo,value => {
  if (!value)return
  newArr = value;
  if (!newArr[props.checked.id]) {
    newArr[props.checked.id] = {
      name: getName(props.model, 'AMPLIFIER', props.checked.id),
      ip: '',
      port: '',
      power: ''
    }
  }
  const arr = newArr[props.checked.id || 0];
  arr.JSSJ = arr.JSSJ === 0 ? 0 : arr.JSSJ || ''
  arr.GFSJ = arr.GFSJ === 0 ? 0 : arr.GFSJ || ''
  form.data = arr
  form.data.TR = form.data.TR == 1 ? true : false;
  form.data.RST = form.data.RST == 1 ? true : false;
  //新增
  form.data.AD0Gain = arr.AD0Gain === 0 ? 0 : arr.AD0Gain || 0
  form.data.AD1Gain = arr.AD1Gain === 0 ? 0 : arr.AD1Gain || 35
  form.data.DAGain = arr.DAGain === 0 ? 0 : arr.DAGain || 59
  form.data.DAMax = arr.DAMax === 0 ? 0 : arr.DAMax || 48.5
})

let formRef = ref();
let form = reactive({
  data: {
    name: '',
    ip: '',
    port: '',
    JSSJ: 0,
    GFSJ: 31,
    TR: false,
    RST: false,
    AD0Gain: 0,
    AD1Gain: 35,
    DAGain: 59,
    DAMax: 48.5
  }
})

//控制输入框step + 0.5
function stepValue(key) {
  setTimeout(function () {
    form.data[key] = form.data[key] - form.data[key] % 0.5
  }, 1500)
}

//控制输入框step + 0.5
function stepValue1(key) {
  setTimeout(function () {
    form.data[key] = form.data[key] - form.data[key] % 1
  }, 1500)
}

//根据configKey查询
let newArr = [{
  name: '',
  ip: '',
  port: '',
  power: ''
}, {
  name: '',
  ip: '',
  port: '',
  power: ''
}];
let update;

function getConfig() {
  getSysConfigApi({
    configKey: `AMPLIFIER_CONFIG_WORK_MODEL_${props.model}`
  }).then(res => {
    if (res.data) {
      let data = JSON.parse(res.data.configValue);
      data = data || []
      if (data.length === 0)return
      newArr = data;
      if (!newArr[props.checked.id]) {
        newArr[props.checked.id] = {
          name: getName(props.model, 'AMPLIFIER', props.checked.id),
          ip: '',
          port: '',
          power: ''
        }
      }

      update = res.data.id;
      const arr = newArr[props.checked.id || 0];
      arr.JSSJ = arr.JSSJ === 0 ? 0 : arr.JSSJ || ''
      arr.GFSJ = arr.GFSJ === 0 ? 0 : arr.GFSJ || ''
      form.data = arr
      form.data.TR = form.data.TR == 1 ? true : false;
      form.data.RST = form.data.RST == 1 ? true : false;
      //新增
      form.data.AD0Gain = arr.AD0Gain === 0 ? 0 : arr.AD0Gain || 0
      form.data.AD1Gain = arr.AD1Gain === 0 ? 0 : arr.AD1Gain || 35
      form.data.DAGain = arr.DAGain === 0 ? 0 : arr.DAGain || 59
      form.data.DAMax = arr.DAMax === 0 ? 0 : arr.DAMax || 48.5
    }
  }).catch(err => console.log(err));
}

getConfig();

function submit(formRef) {
  formRef.validate((valid) => {
    if (valid) {
      newArr[props.checked.id || 0] = form.data;
      newArr[props.checked.id || 0].port = Number(newArr[props.checked.id || 0].port);
      newArr[props.checked.id || 0].TR = newArr[props.checked.id || 0].TR ? 1 : 0;
      newArr[props.checked.id || 0].RST = newArr[props.checked.id || 0].RST ? 1 : 0;
      newArr[props.checked.id || 0].name = newArr[props.checked.id || 0].name || getName(props.model, 'AMPLIFIER', props.checked.id);

      newArr[props.checked.id || 0].AD0Gain = newArr[props.checked.id || 0].AD0Gain || 0
      newArr[props.checked.id || 0].AD1Gain = newArr[props.checked.id || 0].AD1Gain || 35
      newArr[props.checked.id || 0].DAGain = newArr[props.checked.id || 0].DAGain || 59
      newArr[props.checked.id || 0].DAMax = newArr[props.checked.id || 0].DAMax || 48.5

      newArr = newArr.filter(item => item.TR != undefined);
      if (props.checked.id === 1 && newArr.length === 1){
        newArr.unshift({
          name: getName(props.model, 'AMPLIFIER', 0),
          ip: '',
          port: '',
          power: '',
          AD0Gain: 0,
          AD1Gain: 35,
          DAGain: 59,
          DAMax: 48.5,
        })
      }
      savaSysConfigApi({
        configKey: `AMPLIFIER_CONFIG_WORK_MODEL_${props.model}`,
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
