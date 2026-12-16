<template>
  <div>
    <el-dialog :title="props.controlDialog.title" v-model="props.controlDialog.model"
               :close-on-click-modal="!!taskDetails" :close-on-press-escape="!!taskDetails" :show-close="!!taskDetails"
               destroy-on-close class="page-dialog" width="75%">
      <div class="attack-dialog-bg">
        <div class="view-upper">
          <div class="view-heard">

          </div>
          <SatelliteSelect :isEdit="props.controlDialog.isEdit" @selectOperate="selectOperate"/>
        </div>
        <div class="view-below">
          <div class="below-left">
            <div class="view-heard">

            </div>
            <DisguisePosition :positionData="positionData" @positionOperate="positionOperate"/>
          </div>
          <div class="below-right">
            <div class="view-heard">

            </div>
            <TaskReady :readyData="readyData" @readyOperate="readyOperate"/>
          </div>
        </div>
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
import {computed, nextTick, onMounted, onUnmounted, reactive, watch, ref} from "vue";
import SatelliteSelect from "@/components/HomeViews/ControlViews/ControlView1/TaskView3/SatelliteSelect.vue";
import DisguisePosition
  from "@/components/HomeViews/ControlViews/ControlView1/TaskView3/DetailsView/DisguisePosition.vue";
import TaskReady from "@/components/HomeViews/ControlViews/ControlView1/TaskView3/DetailsView/TaskReady.vue";
import {getSpotBeamInfoApi} from "@/api/HomeViews/SituationalViews/SituationalViews1";

import {useStore} from "vuex";
import {saveOrEditTask, trainingModeLogSave} from "@/api/HomeViews/ControlViews/ControlViews1";
import {ElMessage} from "element-plus";

import * as turf from '@turf/turf'

const store = useStore();

const props = defineProps({
  controlDialog: Object
})

const taskDetails = computed(() => store.state.controlView1.taskDetails)
//参数对照表
const jsonValToLabel = computed(() => store.state.controlView1.jsonValToLabel);
//ueClassOptions对照表
const ueClassOptions = computed(() => store.state.controlView1.ueClassOptions);
const formTask = reactive({
  satelliteId: '',
  sLongitude: '',
  sLatitude: '',
  s_altitude: '',
  mLongitude: '',
  mLatitude: '',
  spotBeamId: '',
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


//选择的是哪个卫星
let checkedSatallite;
const selectOperate = (data) => {
  if (data.satelliteList && data.satelliteList.length && data.satelliteId) {
    checkedSatallite = data.satelliteList.filter(v => v.satelliteId == data.satelliteId)[0];
  }
  positionData.satelliteId = data.satelliteId
  positionData.sLongitude = data.sLongitude
  positionData.sLatitude = data.sLatitude
  positionData.satelliteList = data.satelliteList
  //卫星选择
  //1.实际位置
  //2.选中卫星信息
  //3.卫星信息列表
  formTask.satelliteId = data.satelliteId
  formTask.sLongitude = data.sLongitude
  formTask.sLatitude = data.sLatitude
  formTask.sAltitude = data.sAltitude

  //查询波束位置
  if (data.satelliteId) {
    getSpotBeamInfoEv();
  }

}

const positionData = reactive({
  isEdit: props.controlDialog.isEdit,
  satelliteId: '',
  sLongitude: '',
  sLatitude: '',
  satelliteList: ''
})

const readyData = reactive({
  isEdit: props.controlDialog.isEdit,
  typeMode: false
})

const positionOperate = (data) => {
  //伪装位置
  //1.模拟纬度
  //2.模拟经度
  //3.选中的波束ID
  formTask.mLongitude = data.mLongitude
  formTask.mLatitude = data.mLatitude
  formTask.spotBeamId = data.spotBeamId
}

const readyOperate = (data) => {
  //行动准备
  //任务名称
  //行动模式
  //sid
  //发射功率
  //imsi
  //imei
  //终端类型
  //iai版本
  //设备手机号
  //对方手机号
  //短信内容
  //ip(上网业务的暂时没有)
  formTask.name = data?.name
  formTask.taskTypeId = data?.taskTypeId
  formTask.txPower = data?.txPower
  formTask.imsi = data?.imsi
  formTask.imei = data?.imei
  formTask.ueClass = data?.ueClass
  formTask.iaiVersion = data?.iaiVersion
  formTask.callerNumber = data?.callerNumber
  formTask.calledNumber = data?.calledNumber
  formTask.smsContent = data?.smsContent
  formTask.ip = data?.ip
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
  formWarn.value = checkedResult;
  savelog(`用户提交${checkedResult === true ? '成功' : checkedResult}`, checkedResult === true ? 2 : 3);

  if (checkedResult === true) {
    let obj = {
      id: taskDetails.value?.id || null,
      taskId: taskDetails.value?.taskId || null,
      satelliteId: formTask.satelliteId,
      sLongitude: formTask.sLongitude,
      sLatitude: formTask.sLatitude,
      sAltitude: formTask.sAltitude,
      mLongitude: formTask.mLongitude,
      mLatitude: formTask.mLatitude,
      spotBeamId: formTask.spotBeamId,
      name: formTask.name,
      taskTypeId: formTask.taskTypeId,
      txPower: formTask.txPower,
      imsi: formTask.imsi,
      imei: formTask.imei,
      ueClass: formTask.ueClass,
      iaiVersion: formTask.iaiVersion,
      callerNumber: formTask.callerNumber,
      calledNumber: formTask.calledNumber,
      smsContent: formTask.smsContent,
      ip: formTask.ip,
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
    })
  }

}

const initView = async () => {
  const taskId = await store.dispatch('getTaskId')
  if (taskId) await store.dispatch('getTaskDetails', taskId)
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
      //因为录入是依靠watch监听启动的，所以需要将监听到变化的第一个值删除
      // let replaceStr = String(data[uploadKeys[0]]);
      // data[uploadKeys[0]] = replaceStr.slice(0, -1);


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

//查询所有波束的位置，目的是为了在训练时判断位置
let spotBeamInfo = [];

function getSpotBeamInfoEv() {
  if (!formTask.satelliteId) {
    return;
  }
  getSpotBeamInfoApi({
    systemType: 'B',
    satelliteId: formTask.satelliteId,
    day: 30
  }).then(res => {
    if (res.data) {
      //记录设备所在波束的波束list
      spotBeamInfo = res.data.filter(v => {
        let ranges = JSON.parse(v.position);
        ranges.push(ranges[0]);
        ranges = ranges.map(v => [handleLon(v[1]), v[0]]);
        return turf.booleanPointInPolygon(turf.point([formTask.sLongitude, formTask.sLatitude]), turf.polygon([ranges])) && v.beamType == 1
      })
    }
  }).catch(err => {
    console.log(err);
  })
}

//处理纬度
const handleLon = (lat) => {
  if (lat < 0) return lat + 360
  return lat;
}


//校验数据的准确
function checkForm() {
  //判断选择的卫星的俯仰角不能为负数
  if (checkedSatallite.elevation < 0) {
    return '所选卫星的俯仰角小于0';
  }

  //校验伪装位置和设备位置不能超过十公里
  if (!formTask.mLongitude || !formTask.mLatitude) {
    return '经纬度未正常输入';
  }
  if (!checkLonLatInSpotBeam([formTask.mLongitude, formTask.mLatitude])) {
    return '输入伪终端与设备不在同一波束';
  }
  if (!formTask.name) {
    return '任务名称没有录入';
  }
  if (!formTask.imsi) {
    return 'IMSI没有录入';
  }
  if (String(formTask.imsi).length != 15) {
    return 'IMSI格式不为15位';
  }
  if (String(formTask.imei).length != 16) {
    return 'IMEI格式不为16位';
  }
  if (!formTask.txPower) {
    return '发射功率没有录入';
  }
  if (!Number(formTask.txPower)) {
    return '发射功率未正常录入';
  }
  if (Number(formTask.txPower) > 50 || Number(formTask.txPower) < 0) {
    return '发射功率范围超过0~50';
  }
  return true;
}

//判断选择的波束是否与设备所在波束在同一波束
function checkLonLatInSpotBeam(point) {
  let arr = spotBeamInfo.filter(v => {
    let ranges = JSON.parse(v.position);
    ranges.push(ranges[0]);
    ranges = ranges.map(v => [handleLon(v[1]), v[0]]);

    return turf.booleanPointInPolygon(turf.point(point), turf.polygon([ranges]))
  })
  return !!arr.length
}

//提交修改数据
function savelog(saveLog, type) {
  trainingModeLogSave({
    details: Array.isArray(saveLog) ? saveLog.map(v => {
      let oldValue = v.oldValue;
      let value = v.value;
      if (v.key == 'ueClass') {
        ueClassOptions.value.forEach(ue => {
          if (ue.id == v.oldValue) {
            oldValue = ue.type;
          }
          if (ue.id == v.value) {
            value = ue.type;
          }
        })
      }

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


onMounted(() => {
  initView()
})

onUnmounted(() => {
  // window.removeEventListener('blur');
})
</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');


.attack-dialog-bg {
  width: 100%;
  height: 100%;

  .view-upper {
    height: 300px;
    position: relative;
  }

  .view-below {
    height: calc(100% - 320px);
    margin-top: 10px;
    display: flex;

    .below-left {
      width: 40%;
      position: relative;
    }

    .below-right {
      width: calc(60% - 10px);
      margin-left: 10px;
      position: relative;
    }
  }

  .view-left {
    width: 40%;
    height: 100%;
    min-width: 535px;

    .left-upper {
      height: 295px;
      margin-bottom: 10px;
      background: #FFFFFF;
      position: relative;
    }

    .left-below {
      height: calc(100% - 305px);
      background: #FFFFFF;
      position: relative;
    }

  }

  .view-right {
    width: calc(60% - 10px);
    height: 100%;
    margin-left: 10px;
    position: relative;

  }
}

:deep(.page-dialog) {
  height: 90%;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  margin: 0;
  padding-bottom: 0;

  .el-dialog__body {
    height: calc(100% - 116px);
    box-sizing: border-box;
    color: #FFFFFF;
  }

  .el-dialog__footer {
    padding-top: 10px;
  }
}
</style>