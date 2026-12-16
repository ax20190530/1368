<template>
  <DivTitle :titleName="titleName"/>
  <div class="view-heard">
    <el-icon class="heard-icon" @click="openDialog">
      <svg-icon v-if="pageDialog.edit" name="edit"/>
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
          <el-text>{{ ATTACK_TYPE[taskDetails?.taskTypeId]?.label || '--' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="任务ID:" min-width="85">
          <el-text>{{ taskDetails?.taskId || '--' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="任务状态:" min-width="85">
          <el-text>{{ ATTACK_STATUS[taskDetails?.status] || '--' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="IMSI:" min-width="85">
          <el-text>{{ taskDetails?.imsi || '--' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="IMEI:" min-width="85">
          <el-text>{{ taskDetails?.imei || '--' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="卫星:" min-width="85">
          <el-text>{{ taskDetails?.satelliteName || '--' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="波束号:" min-width="85">
          <el-text>{{ taskDetails?.spotBeamId || '--' }}</el-text>
        </el-descriptions-item>
      </el-descriptions>
      <div class="btn-group-bg">
        <el-popconfirm v-if="taskDetails?.status === 1 || taskDetails?.status === 2 || taskDetails?.status === 3"
                       title="确认执行任务？" confirm-button-text="确认"
                       cancel-button-text="取消"
                       @confirm="controlOperate('preform')">
          <template #reference>
            <el-button :disabled="taskDetails?.status !== 3">执行任务</el-button>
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
            <el-button :disabled="taskDetails?.status !== 5">终止任务</el-button>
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
  <div>
    <el-dialog :title="pageDialog.title" v-model="pageDialog.model" :close-on-click-modal="!!taskDetails"
               :close-on-press-escape="!!taskDetails" :show-close="!!taskDetails" destroy-on-close class="page-dialog"
               width="800">
      <div class="attack-dialog-bg">
        <div class="ready-bg">
          <el-scrollbar>
            <el-form :model="formTask">
              <el-form-item class="form-row" label="任务名称:" label-width="90" prop="name">
                <el-input placeholder="请输入" :disabled="!pageDialog.edit" v-model="formTask.name"/>
              </el-form-item>
              <el-form-item class="form-row" label="行动模式:" label-width="90">
                <el-text>{{ formTask.taskTypeLabel }}</el-text>
              </el-form-item>
              <el-form-item class="form-row" label="IMSI:" label-width="90" prop="imsi">
                <el-input placeholder="请输入" :disabled="!pageDialog.edit" v-model="formTask.imsi"/>
              </el-form-item>
              <el-form-item class="form-row" label="IMEI:" label-width="90" prop="imei">
                <el-input placeholder="请输入" :disabled="!pageDialog.edit" v-model="formTask.imei"/>
              </el-form-item>
              <el-form-item class="form-row" label="卫星:" label-width="90" prop="satelliteId">
                <el-select v-model="formTask.satelliteId" :disabled="!pageDialog.edit">
                  <el-option v-for="item in satelliteInfoOptions" :value="item.satelliteId" :label="item.satelliteName"
                             :key="item"/>
                </el-select>
              </el-form-item>
              <el-form-item class="form-row" label="波束号:" label-width="90" prop="spotBeamId">
                <el-select v-model="formTask.spotBeamId" :disabled="!pageDialog.edit">
                  <el-option v-for="item in spotBeamIdOptions" :value="item.spotBeamId" :label="item.spotBeamId"
                             :key="item"/>
                </el-select>
              </el-form-item>
            </el-form>
          </el-scrollbar>
        </div>
        <div v-if="pageDialog.edit" style="margin-top: 20px;display: flex;justify-content: space-between;">
          <span style="color:#e6a23c" v-if="typeof formWarn == 'string' ">{{ formWarn }}</span>
          <span v-else></span>
          <div>
            <el-button @click="taskDetails ? pageDialog.model = false : pageBack()">{{
                !!taskDetails ? '取消' : '返回'
              }}
            </el-button>
            <el-button type="primary" @click="handleTaskDetails">{{ !!taskDetails ? '保存' : '创建' }}</el-button>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {computed, onMounted, reactive, ref, watch, nextTick} from "vue";
import ATTACK_TYPE from "/public/json/ATTACK_TYPE.json";
import ATTACK_STATUS from "/public/json/ATTACK_STATUS.json";
import AttackControlExport
  from '@/components/HomeViews/ControlViews/ControlView1/AttackControlExport.vue'
import {ArrowLeft} from '@element-plus/icons-vue'
import {
  cancelTask,
  copyTask,
  deleteTask,
  executeTask,
  saveOrEditTask,
  suspendTask,
  trainingModeLogSave
} from "@/api/HomeViews/ControlViews/ControlViews1";
import {ElMessage} from "element-plus";
import SvgIcon from "@/components/SvgIcon/index.vue";
import {deepClone, intToStr} from "@/utils/commonUtil";

const emits = defineEmits(['queryData'])

//参数对照表
const jsonValToLabel = computed(() => store.state.controlView1.jsonValToLabel);

import {useStore} from "vuex";
import {getSpotBeamInfoApi} from "@/api/HomeViews/SituationalViews/SituationalViews1";
import satelliteInfoOptions from "/public/json/SATELLITE_INFO_OPTIONS.json";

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
  value = value || []
  stepsData.taskId = value?.taskId
}, {deep: true})

const taskStatusList = computed(() => store.state.controlView1.taskStatusList)

watch(taskStatusList, (value) => {
  value = value || []
  handleTaskStatus(value)
}, {deep: true})

let spotBeamIdOptions = ref([]);

const titleName = ref('控制台')

const stepsData = reactive({
  taskId: ''
})

const pageDialog = reactive({
  title: '新建任务',
  model: false,
  edit: true
})

const formTask = reactive({
  taskTypeId: '',
  taskTypeLabel: '',
  name: '',
  imsi: '',
  imei: '',
  satelliteId: '',
  spotBeamId: ''
})

watch(() => formTask.satelliteId, value => {
  value = value || ''
  if (!value) return
  getSpotBeamInfo(value)
})

const stepOperate = (data) => {
  // console.log(data)
}

const getSpotBeamInfo = (satelliteId) => {
  let obj = {
    systemType: 'B',
    satelliteId: satelliteId,
    day: 30
  }
  getSpotBeamInfoApi(obj).then((res) => {
    const data = res.data || []
    spotBeamIdOptions.value = data
    const index = data.findIndex(item => intToStr(item?.spotBeamId) === formTask.spotBeamId)
    if (index === -1) formTask.spotBeamId = ''
  }).catch((e) => {
    console.log(e)
    ElMessage.error("获取波束信息异常")
  })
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
        emits("queryData", '')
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

const openDialog = () => {
  if (taskDetails.value) handleFormTask()
  pageDialog.model = true
}

const handleFormTask = () => {
  const from = deepClone(taskDetails.value)
  formTask.taskTypeId = from.taskTypeId
  formTask.taskTypeLabel = ATTACK_TYPE[from?.taskTypeId].label
  formTask.name = from.name
  formTask.imsi = from.imsi
  formTask.imei = from.imei
  formTask.satelliteId = from.satelliteId
  formTask.spotBeamId = from.spotBeamId
}

const handleTaskDetails = () => {
  //校验用户训练情况
  let checkedResult = checkForm();
  formWarn.value = checkedResult;
  savelog(`用户提交${checkedResult === true ? '成功' : checkedResult}`, checkedResult === true ? 2 : 3);

  if (checkedResult === true) {
    let obj = {
      id: taskDetails.value?.id || null,
      taskId: taskDetails.value?.taskId || null,
      name: formTask.name || null,
      imsi: formTask.imsi || null,
      imei: formTask.imei || null,
      spotBeamId: formTask.spotBeamId || null,
      taskTypeId: formTask.taskTypeId || null,
      trainingModeId: trainingId,
      workingMode: 4
    }
    saveOrEditTask(obj).then((res) => {
      const data = res.data || ''
      store.commit('setTaskId', data?.taskId || '')
      initView()
      pageDialog.model = false
      ElMessage.success(`${obj.id ? '保存' : '创建'}任务成功`);
    }).catch(() => {
      ElMessage.error(`${obj.id ? '保存' : '创建'}任务异常`);
    })
  }

}

/***********************************通过监听表单变化训练********************************* */
//每次进入页面之后记录训练id，训练id为前端新建
const dayjs = require('dayjs')
let trainingId = dayjs(new Date()).format('YYYYMMDDHHmmss');
//判断值发生了变化，哪个值发生了变化
let formData = {};
let changeLog = [];
let sustain = false;
let inputSustain = false;

function isFormChangedEv() {
  let lastLog = {};
  document.addEventListener('blur', function () {
    //提交修改数据
    let last = changeLog[changeLog.length - 1];
    if (!last || last.length == 0) {
      return;
    }
    if (JSON.stringify(lastLog) != JSON.stringify(last)) {
      lastLog = JSON.parse(JSON.stringify(last));
      savelog(lastLog, 1);
      //监听blur事件截断监听
      sustain = false;
      inputSustain = false;
    }
  }, true)
}

nextTick(function () {
  watch(() => formTask, (val, oldValue) => {
    isFormChanged(val);
  }, {
    deep: true
  });
})

//判断是否改变
function isFormChanged(data) {
  let keys = [];
  let uploadKeys = [];
  //找出更新的值
  for (let key in data) {
    if (data[key] != formData[key]) {
      keys.push({
        key: key,
        value: data[key],
        oldValue: formData[key]
      })
      uploadKeys.push(key);
    }
  }

  //是否为重复保存
  if (sustain) {
    changeLog[changeLog.length - 1] = keys;
    //#TODO 如果为input持续录入，则将旧的值减一位，目前没想到更好的方法
    if (!inputSustain && formData[sustain]) {
      formData[sustain] = String(formData[sustain]).slice(0, -1);
      inputSustain = true;
    }
  } else {
    if (keys.length == 1) {
      formData = JSON.parse(JSON.stringify(data));
      sustain = keys[0].key;
      changeLog.push(keys);
    } else {
      //提交修改数据
      changeLog.push(keys);
      // savelog(changeLog[changeLog.length - 1], 1);
      formData = JSON.parse(JSON.stringify(data));
    }
  }
}

isFormChangedEv();


//校验数据的准确
let formWarn = ref(true);

function checkForm() {
  if (!formTask.name) {
    return '任务名称没有录入';
  }
  if (!formTask.imsi) {
    return 'IMSI没有录入';
  }
  if (String(formTask.imsi.length) != 15) {
    return 'IMSI格式不为15位';
  }
  if (formTask.imei && String(formTask.imei.length) != 16) {
    return 'IMEI格式不为16位';
  }
  if (!formTask.spotBeamId) {
    return '波束号没有录入';
  }
  return true;
}

//提交修改数据
function savelog(saveLog, type) {
  trainingModeLogSave({
    details: Array.isArray(saveLog) ? saveLog.map(v => {
      return `数据${jsonValToLabel.value[0][v.key] || null}从（${v.oldValue || null}）修改为（${v.value || null}）`
    }).join(',') : saveLog,
    trainingId: trainingId,
    type,
    tackModule: 1
  }).then(res => {
  }).catch(err => {
    console.log(err);
  });
}


const initView = async () => {
  const taskId = await store.dispatch('getTaskId')
  if (taskId) {
    const taskDetails = await store.dispatch('getTaskDetails', taskId)
    const list = await store.dispatch("getTaskStatusList")
    handleTaskStatus(list)
    stepsData.taskId = taskId
    const status = taskDetails.status
    pageDialog.title = '编辑任务'
    if (status > 3) {
      pageDialog.title = '查看任务'
      pageDialog.edit = false
    }
    if (status === 1) openDialog()
  } else {
    pageDialog.model = true
    const taskTypeId = await store.dispatch('getTaskTypeId')
    formTask.taskTypeId = taskTypeId
    formTask.taskTypeLabel = ATTACK_TYPE[taskTypeId]?.label
  }
}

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
  padding: 10px 10px 0 10px;

  .step-data-bg {
    margin-top: 20px;
  }

  .btn-group-bg {
    margin: 10px 0;
    display: flex;
  }

}

.attack-dialog-bg {
  width: 100%;
  height: 100%;
  position: relative;

  .ready-bg {
    position: relative;
    height: calc(100% - 40px);
    width: 100%;
    border: 2px solid #1a3f72;
    box-sizing: border-box;
    padding: 10px 10px 0 10px;
    display: flex;

    .form-row {
      width: 50%;
      display: inline-flex;
    }
  }

}
</style>