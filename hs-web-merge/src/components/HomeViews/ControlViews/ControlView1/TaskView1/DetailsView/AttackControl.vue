<template>
  <DivTitle :titleName="titleName" />
  <div class="view-heard">
    <el-icon class="heard-icon" @click="openDialog">
      <svg-icon v-if="pageDialog.edit" name="edit" />
      <svg-icon v-else name="eye" />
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
        <el-descriptions-item label="波束号:" min-width="85">
          <el-text>{{ taskDetails?.spotBeamId || '--' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="IMSI:" min-width="85">
          <el-text>{{ taskDetails?.imsi || '--' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="tBCnid:" min-width="85">
          <el-text>{{ taskDetails?.tbcnid || '--' }}</el-text>
        </el-descriptions-item>
      </el-descriptions>
      <div class="btn-group-bg">
        <el-popconfirm v-if="taskDetails?.status !== 4 && taskDetails?.status !== 5 && taskDetails?.status !== 6"
          title="确认删除任务？" confirm-button-text="确认" cancel-button-text="取消" @confirm="controlOperate('delete')">
          <template #reference>
            <el-button>删除任务</el-button>
          </template>
        </el-popconfirm>
        <el-button v-if="taskDetails?.status === 10" :disabled="taskDetails?.status !== 10"
          @click="exportVisible = true">评估报告
        </el-button>
        <template v-if="exportVisible">
          <AttackControlExport :visible="exportVisible" @close="exportVisible = false" :taskId="taskDetails?.taskId" />
        </template>
        <!-- <el-popconfirm v-if="taskDetails?.status !== 4 && taskDetails?.status !== 5 && taskDetails?.status !== 6"
                       title="确认删除任务？" confirm-button-text="确认"
                       cancel-button-text="取消"
                       @confirm="controlOperate('delete')">
          <template #reference>
            <el-button>删除任务</el-button>
          </template>
        </el-popconfirm> -->
        <el-button v-if="(taskDetails?.status === 4 || taskDetails?.status === 6) && taskDetails?.taskTypeId !== 1"
          type="danger" @click="controlOperate('rest')">复位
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
              <el-form-item class="form-row" label="任务名称:" label-width="90" prop="">
                <el-input placeholder="请输入" :disabled="!pageDialog.edit" v-model="formTask.name" />
              </el-form-item>
              <el-form-item class="form-row" label="行动模式:" label-width="90" prop="">
                <el-text>{{ formTask.taskTypeLabel }}</el-text>
              </el-form-item>
              <el-form-item class="form-row" label="波束号:" label-width="90" prop="">
                <el-input placeholder="请输入" :disabled="!pageDialog.edit" type="number" v-model="formTask.spotBeamId" />
              </el-form-item>
              <!--              <el-form-item class="form-row" label="发射功率:" label-width="90" prop="">-->
              <!--                <el-input placeholder="请输入" :disabled="!pageDialog.edit" type="number" v-model="formTask.txPower">-->
              <!--                  <template #append>-->
              <!--                    <el-text>dBm</el-text>-->
              <!--                  </template>-->
              <!--                </el-input>-->
              <!--              </el-form-item>-->
              <el-form-item class="form-row" label="IMSI:" label-width="90" prop="">
                <el-input placeholder="请输入" :disabled="!pageDialog.edit" v-model="formTask.imsi" />
              </el-form-item>
              <el-form-item class="form-row" label="tBCnid:" label-width="90" prop="">
                <el-input placeholder="请输入" :disabled="!pageDialog.edit" v-model="formTask.tBCnid" />
              </el-form-item>
              <!--              <el-form-item class="form-row" label="前向频率:" label-width="90" prop="">-->
              <!--                <el-input placeholder="请输入" :disabled="!pageDialog.edit" v-model="formTask.lDownFreq">-->
              <!--                  <template #append>-->
              <!--                    <el-select v-model="lDownFreqUnit" :disabled="!pageDialog.edit" style="width:80px">-->
              <!--                      <el-option v-for="(item, index) in lDownFreqUnitList" :key="index" :label="item.label"-->
              <!--                                 :value="item.value"/>-->
              <!--                    </el-select>-->
              <!--                  </template>-->
              <!--                </el-input>-->
              <!--              </el-form-item>-->
            </el-form>
          </el-scrollbar>
        </div>
        <div v-if="pageDialog.edit" style="margin-top: 20px;display: flex;justify-content: space-between;">
          <span style="color:#e6a23c" v-if="typeof formWarn == 'string'">{{ formWarn }}</span>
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
import { computed, onMounted, reactive, ref, watch, nextTick } from "vue";
import ATTACK_TYPE from "/public/json/ATTACK_TYPE.json";
import ATTACK_STATUS from "/public/json/ATTACK_STATUS.json";
import AttackControlExport
  from '@/components/HomeViews/ControlViews/ControlView1/AttackControlExport.vue'
import { ArrowLeft } from '@element-plus/icons-vue'
import {
  cancelTask,
  copyTask,
  deleteTask,
  executeTask, restTask,
  saveOrEditTask,
  suspendTask,
  trainingModeLogSave
} from "@/api/HomeViews/ControlViews/ControlViews1";
import { ElButton, ElMessage } from "element-plus";
import SvgIcon from "@/components/SvgIcon/index.vue";
import { deepClone } from "@/utils/commonUtil";
//参数对照表
const jsonValToLabel = computed(() => store.state.controlView1.jsonValToLabel);

const emits = defineEmits(['queryData'])

import { useStore } from "vuex";

const store = useStore();

const channelTaskDetails = computed(() => store.state.controlView1.channelTaskDetails)

watch(channelTaskDetails, (value) => {
  value = value || {}
  const tid = value.taskId
  if (tid !== taskId.value) return
  emits("queryData", '')
}, { deep: true })


const taskId = computed(() => store.state.controlView1.taskId)

const runnerData = computed(() => store.state.controlView1.runnerData)
watch(runnerData, (value) => {
  value = value || {}
  const { status } = value
  if (status === 0 && taskId.value) store.dispatch('getTaskDetails', taskId.value)
})

const taskDetails = computed(() => store.state.controlView1.taskDetails)
watch(taskDetails, (value) => {
  value = value || []
  stepsData.taskId = value?.taskId
}, { deep: true })

const taskStatusList = computed(() => store.state.controlView1.taskStatusList)

watch(taskStatusList, (value) => {
  value = value || []
  handleTaskStatus(value)
}, { deep: true })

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
  spotBeamId: '',
  txPower: '',
  imsi: '',
  tBCnid: '',
  lDownFreq: ''
})

const stepOperate = (data) => {
  // console.log(data)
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
    case 'rest':
      restTask(obj).then((res) => {
        store.commit('setTaskDetails', res.data)
      }).catch(() => {
        ElMessage.error('复位任务异常')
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
  const { status, taskId } = taskDetails.value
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

//前向频率单位
let lDownFreqUnit = ref(4);
let lDownFreqUnitList = reactive([{
  value: 1,
  label: 'Hz',
  range: 1
}, {
  value: 2,
  label: 'kHz',
  range: 1000
}, {
  value: 3,
  label: 'MHz',
  range: 1000 * 1000
}, {
  value: 4,
  label: 'GHz',
  range: 1000 * 1000 * 1000
}])


const openDialog = () => {
  if (taskDetails.value) handleFormTask()
  pageDialog.model = true
}

const handleFormTask = () => {
  const from = deepClone(taskDetails.value)
  formTask.taskTypeId = from.taskTypeId
  formTask.taskTypeLabel = ATTACK_TYPE[from?.taskTypeId].label
  formTask.name = from.name
  formTask.spotBeamId = from.spotBeamId
  formTask.txPower = from.txPower
  formTask.imsi = from.imsi
  formTask.tBCnid = from.tbcnid
  formTask.lDownFreq = from.lDownFreq
}

const handleTaskDetails = () => {
  //校验用户训练情况
  let checkedResult = checkForm();
  formWarn.value = checkedResult;
  savelog(`用户提交${checkedResult === true ? '成功' : checkedResult}`, checkedResult === true ? 2 : 3);

  //前向频率单位
  let unitRange = lDownFreqUnitList[lDownFreqUnit.value - 1]


  if (checkedResult === true) {
    let obj = {
      id: taskDetails.value?.id || null,
      taskId: taskDetails.value?.taskId || null,
      name: formTask.name || null,
      spotBeamId: formTask.spotBeamId || null,
      // txPower: formTask.txPower === 0 ? 0 : formTask.txPower || null,
      imsi: formTask.imsi || null,
      tbcnid: formTask.tBCnid || '000',
      // lDownFreq: formTask.lDownFreq === 0 ? 0 : Number(formTask.lDownFreq) * unitRange.range || null,
      taskTypeId: formTask.taskTypeId || null,
      trainingModeId: trainingId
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
  // if (!formTask.txPower) {
  //   return '发射功率没有录入';
  // }
  if (!formTask.imsi) {
    return 'IMSI没有录入';
  }
  if (String(formTask.imsi.length) != 15) {
    return 'IMSI格式不为15位';
  }
  // if (formTask.tBCnid) {
  //   return 'tBCnid没有录入';
  // }
  if (formTask.tBCnid && String(formTask.tBCnid).length != 3) {
    return 'tBCnid格式不为3位';
  }
  // if (!formTask.lDownFreq) {
  //   return '前向频率没有录入';
  // }
  // if (formData.lDownFreq && !Number(formData.lDownFreq)) {
  //   return '前向频率录入有误';
  // }
  // if (formTask.lDownFreq && !isLDownFreq(Number(formTask.lDownFreq))) {
  //   return '前向频率超出实际范围（1.5~1.56）GHz';
  // }
  return true;
}

//判断前向频率
function isLDownFreq(value) {
  let unitRange = lDownFreqUnitList[lDownFreqUnit.value - 1];
  let min = 1.5 * (1000 * 1000 * 1000);
  let max = 1.56 * (1000 * 1000 * 1000);
  if (max < unitRange.range * value || unitRange.range * value < min) {
    return false;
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
    //编辑和查看任务前向频率单位为Hz
    lDownFreqUnit.value = 1;
    if (status > 3) {
      pageDialog.title = '查看任务'
      pageDialog.edit = false
    }
    console.log(status);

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