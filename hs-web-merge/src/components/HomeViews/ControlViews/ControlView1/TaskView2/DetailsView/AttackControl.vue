<template>
  <DivTitle :titleName="titleName"/>
  <div class="view-heard">
    <el-icon class="heard-icon" @click="controlDialog.model = true">
      <svg-icon v-if="controlDialog.isEdit" name="edit"/>
      <svg-icon v-else name="eye"/>
    </el-icon>
  </div>
  <div class="control-bg">
    <el-scrollbar>
      <el-descriptions border :column="2">
        <el-descriptions-item label="任务名称:" min-width="85">
          <el-text>{{ taskDetails?.name || '--' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="行动模式:" min-width="85">
          <el-text>{{ taskDetails?.taskTypeLabel || '--' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="波束号:" min-width="85">
          <el-text>{{ taskDetails?.spotBeamId || '--' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="任务ID:" min-width="85">
          <el-text>{{ taskDetails?.taskId || '--' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="状态:" min-width="85">
          <el-text>{{ ATTACK_STATUS[taskDetails?.status] || '--' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="IMSI:" min-width="85">
          <el-text>{{ taskDetails?.imsi || '--' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="终端号码:" min-width="85">
          <el-text>{{ taskDetails?.callerNumber || '--' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="对方号码:" min-width="85">
          <el-text>{{ taskDetails?.calledNumber || '--' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item v-if="taskDetails?.taskTypeId === 6" label="短信内容:" min-width="85">
          <el-text>{{ taskDetails?.smsContent || '--' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item v-if="taskDetails?.taskTypeId === 8" label="上网时长(秒):" min-width="85">
          <el-text>{{ onlineTime || '--' }}</el-text>
        </el-descriptions-item>
      </el-descriptions>
      <div class="btn-group-bg">
        <el-popconfirm v-if="taskDetails?.status === 1 || taskDetails?.status === 2 || taskDetails?.status === 3"
                       title="确认执行任务？" confirm-button-text="确认"
                       cancel-button-text="取消"
                       @confirm="controlOperate('preform')">
          <template #reference>
            <el-button type="success" :disabled="taskDetails?.status !== 3">执行任务</el-button>
          </template>
        </el-popconfirm>
        <el-popconfirm v-if="taskDetails?.status < 4" title="确认取消任务？" confirm-button-text="确认"
                       cancel-button-text="取消"
                       @confirm="controlOperate('cancel')">
          <template #reference>
            <el-button>取消任务</el-button>
          </template>
        </el-popconfirm>
        <el-popconfirm v-if="taskDetails?.status === 4 || taskDetails?.status === 5" title="确认终止任务？"
                       confirm-button-text="确认"
                       cancel-button-text="取消"
                       @confirm="controlOperate('abort')">
          <template #reference>
            <el-button type="danger" :disabled="taskDetails?.status !== 5">终止任务</el-button>
          </template>
        </el-popconfirm>
        <el-popconfirm v-if="taskDetails?.status !== 4 && taskDetails?.status !== 5 && taskDetails?.status !== 6"
                       title="确认删除任务？" confirm-button-text="确认"
                       cancel-button-text="取消"
                       @confirm="controlOperate('delete')">
          <template #reference>
            <el-button>删除任务</el-button>
          </template>
        </el-popconfirm>
        <el-button v-if="taskDetails?.status === 10" :disabled="taskDetails?.status !== 10"
                   @click="exportVisible = true">评估报告
        </el-button>
        <template v-if="exportVisible">
          <AttackControlExport :visible="exportVisible" @close="exportVisible = false" :taskId="taskDetails?.taskId"/>
        </template>
        <el-button v-if="taskDetails?.account !== 'UE'" style="margin-left: 12px" @click="controlOperate('copy')">
          复制任务
        </el-button>
        <el-button @click="pageBack" :icon="ArrowLeft" type="primary">返回主页面</el-button>
      </div>
    </el-scrollbar>
  </div>
  <ControlDialog :controlDialog="controlDialog"/>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {computed, onMounted, reactive, ref, watch,} from "vue";
import {intTimeToDayjs, strTimeToDayjs} from "@/utils/commonUtil";
import {
  cancelTask, copyTask,
  deleteTask,
  executeTask,
  suspendTask
} from "@/api/HomeViews/ControlViews/ControlViews1";
import ATTACK_STATUS from "/public/json/ATTACK_STATUS.json";
import AttackControlExport from "@/components/HomeViews/ControlViews/ControlView1/AttackControlExport.vue";
import ControlDialog from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/DetailsView/ControlDialog.vue";

import {ElMessage} from "element-plus";
import SvgIcon from "@/components/SvgIcon/index.vue";

import {useStore} from "vuex";
import {ArrowLeft} from "@element-plus/icons-vue";

const store = useStore();

const taskId = computed(() => store.state.controlView1.taskId)

const runnerData = computed(() => store.state.controlView1.runnerData)
watch(runnerData, (value) => {
  value = value || null
  const {status} = value
  if (status === 0 && taskId.value) store.dispatch('getTaskDetails', taskId.value)
})

const taskDetails = computed(() => store.state.controlView1.taskDetails)
watch(taskDetails, (value) => {
  value = value || ''
  // value.createTime = intTimeToDayjs(value.createTime)
  stepsData.taskId = value?.taskId
}, {deep: true})

const taskStatusList = computed(() => store.state.controlView1.taskStatusList)

watch(taskStatusList, (value) => {
  value = value || []
  handleTaskStatus(value)
}, {deep: true})

const titleName = ref('控制台')

const stepsData = reactive({
  taskId: '',
  data: []
})


const controlDialog = reactive({
  title: '新建任务',
  model: false,
  isEdit: true
})

const stepOperate = (steps) => {
  stepsData.data = steps || []
}

const controlOperate = async (type) => {
  const taskId = await store.dispatch("getTaskId")
  if (!taskId) return
  let obj = {
    taskId: taskId
  }
  switch (type) {
    case 'preform':
      executeTask(obj).then((res) => {
        store.commit('setTaskDetails', res.data)
        ElMessage.success('开始执行任务')
      }).catch(() => {
        ElMessage.error('开始执行任务异常')
      })
      break;
    case 'cancel':
      cancelTask(obj).then((res) => {
        store.commit('setTaskDetails', res.data)
        ElMessage.success('取消任务成功')
        pageBack()
      }).catch(() => {
        ElMessage.error('取消任务异常')
      })
      break;
    case 'abort':
      suspendTask(obj).then((res) => {
        store.commit('setTaskDetails', res.data)
        ElMessage.success('开始终止任务')
      }).catch(() => {
        ElMessage.error('开始终止任务异常')
      })
      break;
    case 'delete':
      deleteTask(obj).then(() => {
        ElMessage.success('删除任务成功')
        pageBack()
      }).catch(() => {
        ElMessage.error('删除任务异常')
      })
      break;
    case 'copy':
      copyTask(obj).then(() => {
        ElMessage.success('复制任务成功')
        pageBack()
      }).catch(() => {
        ElMessage.error('复制任务异常')
      })
      break;
    case 'back':
      pageBack()
      break;
    default:
      console.log(type)
      break;
  }
}

const pageBack = () => {
  store.commit('setTaskId', '')
  store.commit('setTaskDetails', '')
  store.commit('setPageView', 'main')
}

//控制评估报告显隐
let exportVisible = ref(false);

const handleTaskStatus = (data) => {
  data = data || []
  const {status, taskId} = taskDetails.value
  if (data.length === 0 && status === 3) {
    taskDetails.value.status = 2
    taskDetails.value.statusLabel = "待执行"
    return
  }
  if (!taskId) return
  const index = data.findIndex(task => task?.taskId === taskId);
  if (index === -1 || !taskId) return;
  taskDetails.value.status = data[index].status
  taskDetails.value.statusLabel = data[index].statusLabel
}

const initView = async () => {
  const taskId = await store.dispatch('getTaskId')
  if (!taskId) controlDialog.model = true
  else {
    const taskDetails = await store.dispatch('getTaskDetails', taskId)
    const list = await store.dispatch("getTaskStatusList")
    handleTaskStatus(list)
    stepsData.taskId = taskId
    const status = taskDetails.status
    controlDialog.title = '编辑任务'
    if (status > 3) {
      controlDialog.title = '查看任务'
      controlDialog.isEdit = false
    }
    if (status === 1) controlDialog.model = true
  }
}

const onlineTime = ref()
const onlineCheck = ref(false)

const localTimeStamp = computed(() => store.state.websocketData.localTimeStamp)
watch(localTimeStamp, value => {
  if (onlineCheck.value) return
  const list = stepsData.data || []
  const sStep = list.find(item => item?.evalType === 20)
  const eStep = list.find(item => item?.evalType === 24)
  if (eStep) onlineCheck.value = true
  if (sStep?.createTime && eStep?.createTime) {
    const st = strTimeToDayjs(sStep?.createTime).valueOf()
    const et = strTimeToDayjs(eStep?.createTime).valueOf()
    onlineTime.value = Math.floor((et - st) / 1000)
    return;
  }
  if (sStep?.createTime) {
    const st = strTimeToDayjs(sStep?.createTime).valueOf()
    onlineTime.value = Math.floor((value - st) / 1000)
  }
})

onMounted(() => {
  initView()
})

</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');

.control-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  background: var(--bgColor3);
  box-sizing: border-box;
  padding: 10px;

  .step-data-bg {
    margin-top: 20px;

    .el-steps-bg {
      display: block;
    }

    :deep(.el-step .el-step__main) {
      padding-right: 25px;
      white-space: inherit;
    }
  }

  .btn-group-bg {
    margin-top: 10px;
    display: flex;
  }
}

</style>