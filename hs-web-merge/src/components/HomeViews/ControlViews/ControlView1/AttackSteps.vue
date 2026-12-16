<template>
  <el-scrollbar :height="65" ref="scrollbarL" :id="`scrollbarL-${taskId}`" @scroll="handleScrollL">
    <div style="display: flex">
      <el-steps class="el-steps-bg" :active="stepData.active">
        <el-step :class="showClass(item?.evalType,index)" :status="showStatus(item?.evalType,index)"
                 v-for="(item, index) in stepData.data.length === 0 ? stepData.defaultData : stepData.data"
                 :key="index">
          <template #icon>
            <span v-if="item?.evalType === 22">!</span>
          </template>
          <template #title>
            <span>{{ item.title }}</span>
          </template>
        </el-step>
      </el-steps>
    </div>
  </el-scrollbar>
</template>
<script setup>

import {computed, nextTick, reactive, ref, watch} from "vue";
import {useStore} from "vuex";
import {getStepData, getVoByTaskIdApi} from "@/api/HomeViews/ControlViews/ControlViews1";

const store = useStore();

const props = defineProps({
  stepsData: Object
})


const emits = defineEmits(['stepOperate'])

const taskDetails = ref()

const details = computed(() => store.state.controlView1.taskDetails)
watch(details, (value) => {
  value = value || ''
  if (!value) return
  const {taskId} = value
  if (value?.taskId === taskId.value) taskDetails.value = value
})

const wsStep = computed(() => store.state.controlView1.stepData)

watch(wsStep, (data) => {
  data = data || null
  if (!data) return
  const tid = data?.taskId
  if (!tid || tid !== taskId.value) return;
  stepData.data.push(data)
  emits('stepOperate', stepData.data)
  stepData.active = stepData.data.lengthf
  if (stepData.lock) return
  const msgDom = document.getElementById(`scrollbarL-${taskId.value}`) || {}
  if (msgDom) {
    nextTick(() => {
      msgDom.scrollLeft = msgDom.scrollWidth
    })
  }
})

const taskId = computed(() => props.stepsData?.taskId)

const scrollbarL = ref()

const stepData = reactive({
  lock: false,
  active: 0,
  data: [],
  defaultData: [
    {
      evalType: null,
      title: '评估节点'
    }
  ]
})

const handleScrollL = () => {
  const msgDom = document.getElementById(`scrollbarL-${taskId.value}`) || {}
  const {scrollWidth, scrollLeft, clientWidth} = msgDom
  const scrollRight = scrollWidth - scrollLeft - clientWidth
  if (scrollRight > 50) stepData.lock = true
  else stepData.lock = false
}

const initStepsData = async (taskId) => {
  if (!taskId) return;
  let obj = {
    taskId: taskId,
    source: 0
  }
  getStepData(obj).then((res) => {
    const data = res?.data || []
    stepData.data = data
    emits('stepOperate', stepData.data)
    stepData.active = data.length
    nextTick(() => {
      scrollbarL.value.setScrollLeft(scrollbarL.value.wrapRef.scrollWidth)
    })
  })
}

const initTaskDetails = (taskId) => {
  getVoByTaskIdApi({taskId}).then((res) => {
    taskDetails.value = res?.data || ''
  })
}

const showClass = (evalType, index) => {
  if (evalType === 22) return 'warning-step'
  if (evalType !== 22 && stepData.active === index + 1 && details.value?.status === 5) return 'breathing-lamp'
}

const showStatus = (evalType, index) => {
  if (!evalType) return 'wait'
  if (stepData.active === index + 1 && details.value?.status === 5) return 'wait'
  return 'success'
}

watch(taskId, (value) => {
  value = value || ''
  if (!value) return
  initTaskDetails(value)
  initStepsData(value)
}, {deep: true, immediate: true})

</script>

<style lang="scss" scoped>
.el-steps-bg {
  display: block;
}

:deep(.warning-step .el-step__icon.is-text) {
  color: #E6A23C;
  border-color: #E6A23C;
}

:deep(.warning-step .el-step__title) {
  color: #E6A23C;
}

:deep(.warning-step .el-step__icon.is-icon) {
  border: 2px solid #E6A23C;
  color: #E6A23C;
}

:deep(.el-step__icon.is-icon) {
  background-color: #01172E;
  border: 2px solid #67C23A;
  border-radius: 50%;
  height: 24px;
  width: 24px;
}

:deep(.el-step .el-step__main) {
  padding-right: 25px;
  white-space: inherit;
}

@keyframes breathing {
  0% {
    opacity: 0.5;
  }
  50% {
    opacity: 1;
    text-shadow: 0 0 2px #FFFFFF;
  }
  100% {
    opacity: 0.5;
  }
}

.breathing-lamp {
  animation: breathing 1s infinite;
}

:deep(.breathing-lamp .el-step__title) {
  color: #67C23A;
}

:deep(.breathing-lamp .el-step__icon.is-icon) {
  border: 2px solid #67C23A;
  color: #67C23A;
}
</style>