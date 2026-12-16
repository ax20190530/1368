<template>
  <DivTitle :titleName="titleName" />
  <div class="ready-bg">
    <el-scrollbar>
      <el-form :model="formReady">
        <el-form-item label="任务名称:" label-width="90" prop="">
          <el-input placeholder="请输入" :disabled="!props.readyData.isEdit" v-model="formReady.name" />
        </el-form-item>
        <el-form-item label="行动模式:" label-width="90" prop="">
          <el-select style="width: 100%;" placeholder="请选择"
            :disabled="!props.readyData.typeMode || !props.readyData.isEdit" type="number"
            v-model="formReady.taskTypeId">
            <el-option v-for="(item, index) in taskTypeOptions" :key="index" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="波束号:" label-width="90" prop="">
          <el-input placeholder="请输入" :disabled="!props.readyData.isEdit" v-model="formReady.spotBeamId" />
        </el-form-item>
        <el-form-item v-if="formReady.taskTypeId === 15" class="form-row" label="信号类型:" label-width="90" prop="">
          <el-select type="number" v-model="formReady.bearType" placeholder="请选择" :disabled="!props.readyData.isEdit">
            <el-option v-for="(item, index) in bearTypeOptions" :key="index" :label="item.bearName"
              :value="item.bearId" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="formReady.taskTypeId === 15" label="前向频率:" label-width="90" prop="">
          <el-input placeholder="请输入" :disabled="!props.readyData.isEdit" v-model="formReady.lDownFreq" />
        </el-form-item>
        <el-form-item v-if="formReady.taskTypeId === 6 || formReady.taskTypeId === 7" label="发射功率:" label-width="90"
          prop="">
          <el-input placeholder="请输入" :disabled="!props.readyData.isEdit" type="number" v-model="formReady.txPower">
            <template #append>
              <el-text>dBm</el-text>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="IMSI:" label-width="90" prop="">
          <el-select style="width: 100%;" filterable placeholder="请选择" v-model="formReady.imsi" @change="changeIMSI">
            <el-option v-for="(item, index) in imsiOptions" :key="index" :label="item.imsi" :value="item.imsi" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="formReady.taskTypeId === 6 || formReady.taskTypeId === 7" label="终端号码:" label-width="90"
          prop="">
          <el-input placeholder="请输入" :disabled="!props.readyData.isEdit" v-model="formReady.callerNumber" />
        </el-form-item>
        <el-form-item v-if="formReady.taskTypeId === 6 || formReady.taskTypeId === 7" label="对方号码:" label-width="90"
          prop="">
          <el-input placeholder="请输入" :disabled="!props.readyData.isEdit" v-model="formReady.calledNumber" />
        </el-form-item>
        <el-form-item v-if="formReady.taskTypeId === 6" label="短息内容:" label-width="90" prop="">
          <el-input type="textarea" :autosize="{ minRows: 2 }" resize="none" placeholder="请输入"
            :disabled="!props.readyData.isEdit" v-model="formReady.smsContent" />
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
  spotBeamId: '',
  bearType: '',
  lDownFreq: '',
  imsi: '',
  imei: '',
  ueClass: '',
  iaiVersion: '',
  callerNumber: '',
  calledNumber: '',
  smsContent: ''
})

watch(formReady, () => {
  readyData()
})

const taskTypeOptions = ref([])

const imsiOptions = ref([])

const bearTypeOptions = ref([
  {
    bearName: '区域',
    bearId: 13
  },
  {
    bearName: '窄点',
    bearId: 15
  }
])

const readyData = () => {
  emits('readyOperate', formReady)
}

const getTaskTypeOptions = () => {
  getTaskTypeList().then(res => {
    taskTypeOptions.value = res.data || []
  }).catch((e) => {
    console.log(e)
    ElMessage.error("getUeClassList 获取参照表异常")
  })
}

const changeIMSI = (val) => {
  formReady.callerNumber = imsiOptions.value.filter(t => t.imsi == val)[0].phoneNumber
}

const getImsiOptions = () => {
  getImsiList().then(res => {
    imsiOptions.value = res.data || []
    if (formReady?.imsi) {
      //自动填充终端号码
      let imsiData = imsiOptions.value.filter(v => v.imsi == formReady?.imsi);
      if (imsiData?.length && !formReady.callerNumber) {
        formReady.callerNumber = imsiData[0].phoneNumber;
      }
    }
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
    formReady.spotBeamId = data?.spotBeamId
    formReady.bearType = data?.bearType
    formReady.lDownFreq = data?.lDownFreq
    formReady.imsi = data?.imsi
    formReady.callerNumber = data?.callerNumber
    formReady.calledNumber = data?.calledNumber
    formReady.smsContent = data?.smsContent
  }
}
onMounted(() => {
  initView()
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
}
</style>