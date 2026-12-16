<template>
  <DivTitle :titleName="titleName" />
  <div class="ready-bg">
    <el-scrollbar>
      <el-form :model="formReady">
        <el-form-item class="form-row" label="任务名称:" label-width="90" prop="">
          <el-input placeholder="请输入" :disabled="!props.readyData.isEdit" v-model="formReady.name" />
        </el-form-item>
        <el-form-item class="form-row" label="行动模式:" label-width="90" prop="">
          <el-select style="width: 100%;" placeholder="请选择"
            :disabled="!props.readyData.typeMode || !props.readyData.isEdit" type="number"
            v-model="formReady.taskTypeId">
            <el-option v-for="(item, index) in taskTypeOptions" :key="index" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item class="form-row" label="发射功率:" label-width="90" prop="">
          <el-input placeholder="请输入" :disabled="!props.readyData.isEdit" type="number" v-model="formReady.txPower">
            <template #append>
              <el-text>dBm</el-text>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item class="form-row" label="IMSI:" label-width="90" prop="">
          <el-select style="width: 100%;" filterable placeholder="请选择" v-model="formReady.imsi" @change="changeIMSI">
            <el-option v-for="(item, index) in imsiOptions" :key="index" :label="item.imsi" :value="item.imsi" />
          </el-select>
        </el-form-item>
        <el-form-item class="form-row" label="IMEI:" label-width="90" prop="">
          <el-input placeholder="请输入" :disabled="!props.readyData.isEdit" v-model="formReady.imei" />
        </el-form-item>
        <el-form-item class="form-row" label="终端类型:" label-width="90" prop="">
          <el-select style="width: 100%;" type="number" v-model="formReady.ueClass" placeholder="请选择"
            :disabled="!props.readyData.isEdit">
            <el-option v-for="(item, index) in ueClassOptions" :key="index" :label="item.type" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item class="form-row" label="IAI版本:" label-width="90" prop="">
          <el-select style="width: 100%;" v-model="formReady.iaiVersion" placeholder="请选择"
            :disabled="!props.readyData.isEdit">
            <el-option v-for="item in iaiVersionOptions" :key="item" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item class="form-row" label="终端号码:" label-width="90" prop="">
          <el-input placeholder="请输入" :disabled="!props.readyData.isEdit" v-model="formReady.callerNumber" />
        </el-form-item>
        <el-form-item v-if="formReady.taskTypeId === 6 || formReady.taskTypeId === 7" class="form-row" label="对方号码:"
          label-width="90" prop="">
          <el-input placeholder="请输入" :disabled="!props.readyData.isEdit" v-model="formReady.calledNumber" />
        </el-form-item>
        <el-form-item v-if="formReady.taskTypeId === 6" class="form-row" label="短息内容:" label-width="90" prop="">
          <el-input type="textarea" :autosize="{ minRows: 2 }" resize="none" placeholder="请输入"
            :disabled="!props.readyData.isEdit" v-model="formReady.smsContent" />
        </el-form-item>
        <el-form-item v-if="formReady.taskTypeId === 8" class="form-row" label="IP:" label-width="90" prop="">
          <el-input placeholder="请输入" :disabled="!props.readyData.isEdit" v-model="formReady.ip" />
        </el-form-item>
      </el-form>
    </el-scrollbar>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import { computed, onMounted, reactive, ref, watch } from "vue";
import { deepClone } from "@/utils/commonUtil";
import { getImsiList, getTaskTypeList, getUeClassList } from "@/api/HomeViews/ControlViews/ControlViews1";
import { ElMessage } from "element-plus";

import { useStore } from "vuex";

const store = useStore();

const taskDetails = computed(() => store.state.controlView1.taskDetails)

const emits = defineEmits(['readyOperate'])

const props = defineProps({
  readyData: Object
})

const titleName = ref('行动准备')

const formReady = reactive({
  name: '',
  taskTypeId: '',
  txPower: '',
  imsi: '',
  imei: '',
  ueClass: '',
  iaiVersion: '',
  callerNumber: '',
  calledNumber: '',
  smsContent: '',
  ip: ''
})

watch(formReady, () => {
  readyData()
})

const iaiVersionOptions = ref([
  {
    label: '81',
    value: 81
  },
  {
    label: '82',
    value: 82
  }
])

const ueClassOptions = ref([])

const taskTypeOptions = ref([])

const imsiOptions = ref([])

const readyData = () => {
  emits('readyOperate', formReady)
}

const changeIMSI = (val) => {
  formReady.callerNumber = imsiOptions.value.filter(t => t.imsi == val)[0].phoneNumber
}

const getUeClassOptions = () => {
  getUeClassList().then(res => {
    ueClassOptions.value = res.data || []
    store.commit('setUeClassOptions', res.data || []);
  }).catch((e) => {
    console.log(e)
    ElMessage.error("getUeClassList 获取参照表异常")
  })
}

const getTaskTypeOptions = () => {
  getTaskTypeList().then(res => {
    taskTypeOptions.value = res.data || []
    console.log(res.data);

  }).catch((e) => {
    console.log(e)
    ElMessage.error("getUeClassList 获取参照表异常")
  })
}

const getImsiOptions = () => {
  getImsiList().then(res => {
    imsiOptions.value = res.data || []
  }).catch((e) => {
    console.log(e)
    ElMessage.error("getUeClassList 获取参照表异常")
  })
}

const initView = async () => {
  if (!taskDetails.value) formReady.taskTypeId = await store.dispatch('getTaskTypeId')
  else {
    const data = deepClone(taskDetails.value)
    formReady.taskTypeId = data?.taskTypeId
    formReady.name = data?.name
    formReady.txPower = data?.txPower
    formReady.imsi = data?.imsi
    formReady.imei = data?.imei
    formReady.ueClass = data?.ueClass
    formReady.iaiVersion = data?.iaiVersion
    formReady.callerNumber = data?.callerNumber
    formReady.calledNumber = data?.calledNumber
    formReady.smsContent = data?.smsContent
    formReady.ip = data?.ip
    formReady.hexadecimal = data?.hexadecimal
  }
}
onMounted(() => {
  initView()
  getUeClassOptions()
  getTaskTypeOptions()
  getImsiOptions()
})
</script>
<style scoped lang="scss">
.ready-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  box-sizing: border-box;
  padding: 10px;
  display: flex;

  .form-row {
    width: 50%;
    display: inline-flex;
  }
}
</style>