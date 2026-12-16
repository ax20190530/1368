<template>
  <DivTitle :titleName="titleName" />
  <div class="ready-bg">
    <el-scrollbar>
      <el-form :model="formReady">
        <el-form-item label="行动模式:" label-width="100" prop="">
          <el-select style="width: 100%;" placeholder="请选择" :disabled="!upReadyData?.typeMode || !upReadyData?.isEdit"
            type="number" v-model="formReady.taskTypeId">
            <el-option v-for="(item, index) in taskTypeOptions" :key="index" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="formReady.taskTypeId === 1 || formReady.taskTypeId === 2" label="IMSI:" label-width="100"
          prop="">
          <el-input placeholder="请输入" :disabled="!upReadyData?.isEdit" v-model="formReady.imsi" />
        </el-form-item>
        <el-form-item v-if="formReady.taskTypeId === 1 || formReady.taskTypeId === 2" label="tbcnid:" label-width="100"
          prop="">
          <el-input placeholder="请输入" :disabled="!upReadyData?.isEdit" v-model="formReady.tbcnid" />
        </el-form-item>
        <el-form-item label="波束号:" label-width="100" prop="">
          <el-input placeholder="请输入" :disabled="!upReadyData?.isEdit" v-model="formReady.spotBeamId" />
        </el-form-item>
        <el-form-item label="频率:" label-width="100" prop="">
          <el-input placeholder="请输入" :disabled="!upReadyData?.isEdit" v-model="formReady.lDownFreq" />
        </el-form-item>
        <el-form-item v-if="formReady.taskTypeId === 3" label="间隔时间:" label-width="100" prop="">
          <el-input placeholder="请输入" :disabled="!upReadyData?.isEdit" v-model="formReady.intervalTime" />
        </el-form-item>
      </el-form>
    </el-scrollbar>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import { onMounted, reactive, ref, watch } from "vue";
import { getTaskTypeList } from "@/api/HomeViews/ControlViews/ControlViews1";
import { ElMessage } from "element-plus";

import { useStore } from "vuex";

const store = useStore();

const emits = defineEmits(['readyOperate'])

const upReadyData = ref()

const titleName = ref('行动准备')

const formReady = reactive({
  taskTypeId: '',
  imsi: '',
  tbcnid: '',
  spotBeamId: '',
  intervalTime: '',
  lDownFreq: ''
})

watch(formReady, () => {
  readyData()
})

const taskTypeOptions = ref([])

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

const initView = (upData) => {
  upReadyData.value = upData
  const data = upData?.taskDetails

  if (!data) formReady.taskTypeId = 1
  else {
    formReady.taskTypeId = data?.taskTypeId
    formReady.imsi = data?.imsi
    formReady.tbcnid = data?.tbcnid
    formReady.spotBeamId = data?.spotBeamId
    formReady.intervalTime = data?.intervalTime
    formReady.lDownFreq = data?.lDownFreq
    formReady.bearType = data?.bearType
  }
}
onMounted(() => {
  getTaskTypeOptions()
})

defineExpose({
  initView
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