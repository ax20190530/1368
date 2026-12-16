<template>
  <div>
    <el-dialog :title="props.controlDialog.title" v-model="props.controlDialog.model"
               :close-on-click-modal="!!taskDetails" :close-on-press-escape="!!taskDetails" :show-close="!!taskDetails"
               destroy-on-close class="page-dialog" width="400px">
      <div class="attack-dialog-bg">
        <TaskReady :readyData="readyData" @readyOperate="readyOperate"/>
      </div>
      <template v-if="props.controlDialog.isEdit" #footer>
        <div v-if="props.controlDialog.isEdit">
          <span style="color:#e6a23c;float: left;line-height: 30px;"
                v-if="formWarn !== true">{{ formWarn !== false && formWarn }}</span>
          <div style="float: right;">
            <el-button @click="taskDetails ? props.controlDialog.model = false : pageBack()">
              {{ !!taskDetails ? '取消' : '返回' }}
            </el-button>
            <el-button type="primary" @click="handleTaskDetails">{{ !!taskDetails ? '保存' : '创建' }}</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import {computed, onMounted, reactive, nextTick, watch, ref} from "vue";
import TaskReady from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/DetailsView/TaskReady.vue";

import {useStore} from "vuex";
import {saveOrEditTask, trainingModeLogSave} from "@/api/HomeViews/ControlViews/ControlViews1";
import {ElMessage} from "element-plus";

const store = useStore();

const props = defineProps({
  controlDialog: Object
})

const taskDetails = computed(() => store.state.controlView1.taskDetails)
//参数对照表
const jsonValToLabel = computed(() => store.state.controlView1.jsonValToLabel);

const formTask = reactive({
  name: '',
  taskTypeId: '',
  imsi: '',
  txPower: '',
  bearType: '',
  lDownFreq: '',
  callerNumber: '',
  calledNumber: '',
  smsContent: ''
})

const readyData = reactive({
  isEdit: props.controlDialog.isEdit,
  typeMode: false
})
const readyOperate = (data) => {
  formTask.name = data?.name
  formTask.taskTypeId = data?.taskTypeId
  formTask.spotBeamId = data?.spotBeamId
  formTask.imsi = data?.imsi
  formTask.txPower = data?.txPower
  formTask.callerNumber = data?.callerNumber
  formTask.calledNumber = data?.calledNumber
  formTask.smsContent = data?.smsContent
  formTask.bearType = data?.bearType
  formTask.lDownFreq = data?.lDownFreq
}

const pageBack = () => {
  store.commit('setTaskId', '')
  store.commit('setTaskDetails', '')
  store.commit('setPageView', 'main')
}

//校验提示
let formWarn = ref();
const handleTaskDetails = () => {
  //校验用户训练情况
  let checkedResult = checkForm();
  savelog(`用户提交${checkedResult === true ? '成功' : checkedResult}`, checkedResult === true ? 2 : 3);
  formWarn.value = checkedResult;
  if (checkedResult === true) {
    let obj = {
      id: taskDetails.value?.id || null,
      taskId: taskDetails.value?.taskId || null,
      name: formTask.name,
      taskTypeId: formTask.taskTypeId,
      imsi: formTask.imsi,
      bearType: formTask.bearType,
      lDownFreq: formTask.lDownFreq,
      spotBeamId: formTask.spotBeamId,
      txPower: formTask.txPower,
      callerNumber: formTask.callerNumber,
      calledNumber: formTask.calledNumber,
      smsContent: formTask.smsContent,
      trainingModeId: trainingId
    }
    saveOrEditTask(obj).then((res) => {
      const data = res.data || ''
      store.commit('setTaskId', data?.taskId || '')
      store.commit('setPageView', 'details')
      initView()
      props.controlDialog.model = false
      ElMessage.success(`${obj.id ? '保存' : '创建'}任务成功`);
    }).catch(() => {
      ElMessage.error(`${obj.id ? '保存' : '创建'}任务异常`);
    }).finally(() => {
      formWarn.value = ''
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
function checkForm() {
  if (!formTask.name) {
    return '任务名称没有录入';
  }
  if ((formTask.taskTypeId === 6 || formTask.taskTypeId === 7) && !formTask.callerNumber) {
    return '终端号码没有录入';
  }
  if ((formTask.taskTypeId === 6 || formTask.taskTypeId === 7) && formTask.callerNumber.length < 14) {
    return '终端号码不为14位数';
  }
  if ((formTask.taskTypeId === 6 || formTask.taskTypeId === 7) && !formTask.calledNumber) {
    return '对方号码没有录入';
  }
  if (formTask.taskTypeId === 6 && !formTask.smsContent) {
    return '短信内容没有录入';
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
  if (taskId) await store.dispatch('getTaskDetails', taskId)
}

onMounted(() => {
  initView()
})
</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');


.attack-dialog-bg {
  width: 100%;
  height: 100%;
}

:deep(.page-dialog) {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  margin: 0;

  .el-dialog__body {
    height: calc(100% - 116px);
    box-sizing: border-box;
    color: #FFFFFF;
  }
}
</style>