<template v-if="props.visible">
  <div>
    <el-dialog class="dialog-style attack-control-export" :title="`${form.data.name || ''}评估报告`" width="800"
               @close="emits('close')" v-model="props.visible">
      <el-scrollbar>
        <h2>执行结果</h2>
        <div v-if="form.data.workingMode === 1" class="statistical-info-content">
          <div>
            <div style="margin-bottom: 10px;">
              <span>干扰次数：</span><span>{{ statisticalInfo?.disturbNum || 0 }}</span>
            </div>
            <div>
              <span>断连次数：</span><span>{{ statisticalInfo?.disconnectNum || 0 }}</span>
            </div>
          </div>
          <div>
            <img v-if="statisticalInfo?.disconnectNum || 0 > 0" class="result-size"
                 src="../../../../assets/images/success.png">
            <img v-else class="result-size" src="../../../../assets/images/error.png">
          </div>
        </div>
        <div v-if="form.data.workingMode === 1">
          <CommonTable :tableData="infoContent"/>
        </div>
        <div v-if="form.data.workingMode === 2 || form.data.workingMode === 3 || form.data.workingMode === 4"
             class="statistical-info-content">
          <img v-if="statisticalInfo?.result" class="result-size" src="../../../../assets/images/success.png">
          <img v-else class="result-size" src="../../../../assets/images/error.png">
        </div>
        <h2>基本信息</h2>
        <el-descriptions border :column="2">
          <el-descriptions-item label="任务名称:" min-width="85">
            <el-text>{{ form.data.name || '--' }}</el-text>
          </el-descriptions-item>
          <el-descriptions-item label="任务ID:" min-width="85">
            <el-text>{{ form.data.taskId || '--' }}</el-text>
          </el-descriptions-item>
          <el-descriptions-item label="任务类型:" min-width="85">
            <el-text>{{ ATTACK_TYPE[form.data.taskTypeId]?.label || '--' }}</el-text>
          </el-descriptions-item>
          <el-descriptions-item label="任务时长:" min-width="85">
            <el-text v-if="form.data.finishTime">{{ useTime.toFixed(2) || '--' }}h</el-text>
          </el-descriptions-item>
          <el-descriptions-item label="开始时间:" min-width="85">
            <el-text>{{ form.data.execTime || '--' }}</el-text>
          </el-descriptions-item>
          <el-descriptions-item label="结束时间:" min-width="85">
            <el-text>{{ form.data.finishTime || '--' }}</el-text>
          </el-descriptions-item>
          <el-descriptions-item label="经纬度:" min-width="85">
            <el-text>{{ convertLatLon(form.data?.sLatitude, form.data?.sLongitude) }}</el-text>
          </el-descriptions-item>
          <el-descriptions-item label="用户:" min-width="85">
            <el-text>{{ form.data.account || '--' }}({{ form.data.owner || '--' }})</el-text>
          </el-descriptions-item>

        </el-descriptions>
        <h2>配置信息</h2>
        <div v-if="form.data.workingMode === 1">
          <el-descriptions border :column="2">
            <el-descriptions-item label="波束号:" min-width="85">
              <el-text>{{ form.data?.spotBeamId || '--' }}</el-text>
            </el-descriptions-item>
            <!--            <el-descriptions-item label="发射功率:" min-width="85">-->
            <!--              <el-text>{{ form.data?.txPower || '&#45;&#45;' }}</el-text>-->
            <!--            </el-descriptions-item>-->
            <el-descriptions-item label="IMSI:" min-width="85">
              <el-text>{{ form.data?.imsi || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="tBCnid:" min-width="85">
              <el-text>{{ form.data?.tbcnid || '--' }}</el-text>
            </el-descriptions-item>
            <!--            <el-descriptions-item label="前向频率:" min-width="85">-->
            <!--              <el-text>{{ form.data?.lDownFreq || '&#45;&#45;' }}</el-text>-->
            <!--            </el-descriptions-item>-->
            <el-descriptions-item label="攻击时长:" min-width="85">
              <el-text>{{ form.data?.duration === 0 ? '持续' : form.data?.duration || '--' }}</el-text>
            </el-descriptions-item>
          </el-descriptions>
        </div>
        <div v-if="form.data.workingMode === 2">
          <el-descriptions border :column="2">
            <el-descriptions-item label="波束号:" min-width="85">
              <el-text>{{ form.data?.spotBeamId || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="IMSI:" min-width="85">
              <el-text>{{ form.data?.imsi || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="终端号码:" min-width="85">
              <el-text>{{ form.data?.callerNumber || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="对方号码:" min-width="85">
              <el-text>{{ form.data?.calledNumber || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item v-if="form.data?.taskTypeId === 6" label="短信内容:" min-width="85">
              <el-text>{{ form.data?.smsContent || '--' }}</el-text>
            </el-descriptions-item>
          </el-descriptions>
        </div>
        <div v-if="form.data.workingMode === 3">
          <el-descriptions border :column="2">
            <el-descriptions-item label="卫星:" min-width="85">
              <el-text>{{ form.data?.satelliteName || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="波束号:" min-width="85">
              <el-text>{{ form.data?.spotBeamId || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="IMSI:" min-width="85">
              <el-text>{{ form.data?.imsi || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="设备位置:" min-width="85">
              <el-text>
                {{ convertLatLon(form.data?.sLatitude, form.data?.sLongitude) }}
              </el-text>
            </el-descriptions-item>
            <el-descriptions-item label="伪装位置:" min-width="85">
              <el-text>
                {{ convertLatLon(form.data?.mLatitude, form.data?.mLongitude) }}
              </el-text>
            </el-descriptions-item>
            <el-descriptions-item label="发射功率:" min-width="85">
              <el-text>{{ form.data.txPower || '--' }}dBm</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="IMSI:" min-width="85">
              <el-text>{{ form.data.imsi || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="IMEI:" min-width="85">
              <el-text>{{ form.data.imei || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="终端类型:" min-width="85">
              <el-text>{{ form.data.ueClass || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="IAI版本:" min-width="85">
              <el-text>{{ form.data.iaiVersion || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="终端号码:" min-width="85">
              <el-text>{{ form.data.callerNumber || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item v-if="form.data?.taskTypeId === 6 || form.data?.taskTypeId === 7" label="对方号码:"
                                  min-width="85">
              <el-text>{{ form.data?.calledNumber || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item v-if="form.data?.taskTypeId === 6" label="短信内容:" min-width="85">
              <el-text>{{ form.data?.smsContent || '--' }}</el-text>
            </el-descriptions-item>
          </el-descriptions>
        </div>
        <div v-if="form.data.workingMode === 4">
          <el-descriptions border :column="2">
            <el-descriptions-item label="卫星:" min-width="85">
              <el-text>{{ form.data?.satelliteName || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="波束号:" min-width="85">
              <el-text>{{ form.data?.spotBeamId || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="IMSI:" min-width="85">
              <el-text>{{ form.data?.imsi || '--' }}</el-text>
            </el-descriptions-item>
          </el-descriptions>
        </div>
        <div style="height: 600px;position: relative;margin-top: 20px;">
          <AttackProcess :processData="processData"/>
        </div>
      </el-scrollbar>
      <template #footer>
        <el-button class="cancel-btn" @click="emits('close')">取消</el-button>
        <el-button class="confirm-btn" type="primary" @click="exportEvaluateReport(form.data.taskId)">导出</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>

import {reactive, computed, onMounted, ref} from 'vue';
import AttackProcess from "@/components/HomeViews/ControlViews/ControlView1/AttackProcess.vue"
import {convertLatLon} from "@/utils/commonUtil";
import {exportEvaluateReportApi, getVoByTaskIdApi} from "@/api/HomeViews/ControlViews/ControlViews1";
import {getStepData, getTaskStatisticalInfo} from "@/api/HomeViews/ControlViews/ControlViews1";
import ATTACK_TYPE from "/public/json/ATTACK_TYPE.json";

const emits = defineEmits(['close'])
const props = defineProps(['visible', 'taskId', 'workingPageData']);
import {useStore} from "vuex";
import CommonTable from "@/components/HomeViews/SituationalViews/CommonTable.vue";
import dayjs from "dayjs";

const store = useStore();

let useTime = computed(() => {
  return (new Date(form.data.finishTime).getTime() - new Date(form.data.execTime).getTime()) / 3600000
})

const stepsData = reactive({
  taskId: ''
})

const processData = reactive({
  taskId: ''
})
//查询step列表
let stepList = reactive([]);
let size = 5;

function buildStep() {
  for (let i = 0; i < steps.list.length; i += size) {
    stepList.push(steps.list.slice(i, i + size))
  }
}

const infoContent = reactive({
  tableKey: 'info',
  tableName: '干扰详情',
  columns: [
    {
      width: 110,
      label: '干扰次数',
      format: (row) => {
        return `<span>第${row?.subId + 1}次</span>`
      }
    },
    {
      prop: 'startTime',
      label: '开始时间'
    },
    {
      prop: 'endTime',
      label: '结束时间'
    },
    {
      prop: 'duration',
      label: '干扰时长'
    },
    {
      width: 80,
      prop: 'spotBeamId',
      label: '波束号'
    },
    {
      prop: 'frequency',
      label: '频点'
    },
    {
      width: 73,
      prop: 'tbcnid',
      label: 'tBCnid'
    }
  ],
  data: []
})

//查询统计数据
let statisticalInfo = ref()

function getTaskStatisticalInfoApi(taskId) {
  getTaskStatisticalInfo({taskId}).then(res => {
    const data = res.data || '';
    statisticalInfo.value = data
    infoContent.data = data?.infoList || []
  })
}

const stepOperate = (data) => {
  // console.log(data)
}

const exportEvaluateReport = (taskId) => {
  if (!taskId) return
  exportEvaluateReportApi({taskId}).then((res => {
    let blob = res;
    if (!blob) return;
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `${taskId}.docx`;
    document.body.appendChild(a);
    a.click();
    a.remove();
    window.URL.revokeObjectURL(url);
  }))
}


let steps = reactive({
  list: []
})

function getStepDataApi(taskId) {
  if (!taskId) {
    return;
  }
  let obj = {
    taskId: taskId,
    source: 0
  }
  getStepData(obj).then((res) => {
    const data = res?.data || []
    steps.list = data.map(item => {
      item.status = 1;
      return item;
    })
    buildStep();
  })
}

//查询列表数据
let form = reactive({
  data: {}
})
const getTableRow = (taskId) => {
  if (!taskId) return;
  let obj = {
    taskId: taskId,
    workingMode: 1
  }
  getVoByTaskIdApi(obj).then((res) => {
    form.data = res.data || {};
  }).catch((e) => {
  })
}

onMounted(function () {
  getTableRow(props.taskId)
  getStepDataApi(props.taskId)
  getTaskStatisticalInfoApi(props.taskId);
  stepsData.taskId = props.taskId
  processData.taskId = props.taskId
})

</script>

<style lang="scss" scoped>
@import url('@/assets/css/vars.css');

.attack-control-export {
  .statistical-info-content {
    display: flex;
    justify-content: space-between;
    align-items: center;

    span {
      font-size: 16px;
      font-weight: bold;
    }
  }

  .el-dialog__header {
    display: flex;

    .el-dialog__title {
      flex: 1;
    }
  }

  ul {
    list-style: none;
  }

  .title-bg {
    background: var(--bgColor3);

    .title-font {
      color: #fff;
    }
  }

  .attack-steps {
    display: flex;
    flex-direction: column;


    .attack-steps-line {
      display: flex;
      position: relative;

      .attack-icon-vertical-line {
        position: absolute;
        top: 15px;
        height: 48px;

        &.duihao {
          border-right: 2px solid green;
        }

        &.cuohao {
          border-right: 2px solid red;
        }

        &.gantanhao {
          border-right: 2px solid #ddd;
        }

        &.left {
          left: 0px;
        }

        &.right {
          right: 0px;
        }
      }

      .attack-steps-block {
        display: flex;
        flex-direction: column;
        justify-content: center;
        width: 20%;
        //align-items: center;
        position: relative;


        .attack-icon-line {
          position: absolute;
          top: 15px;
          width: 100%;

          &.duihao {
            border-bottom: 2px solid green;
          }

          &.cuohao {
            border-bottom: 2px solid red;
          }

          &.gantanhao {
            border-bottom: 2px solid #ddd;
          }

          z-index: 1;
        }

        span {
          //text-align: center;
          width: 59px;
          margin-left: -19px;
        }

        .el-icon {
          width: 28px;
          height: 28px;
          z-index: 2;
          background-color: #fff;
          border-radius: 50%;

          &.duihao {
            font-size: 20px;
            border: 2px solid green;
          }

          &.cuohao {
            font-size: 16px;
            border: 2px solid red;
          }

          &.gantanhao {
            font-size: 16px;
            border: 2px solid #ddd;
          }
        }
      }


    }

    .attack-steps-line:nth-child(odd) {
      flex-direction: row;
    }

    .attack-steps-line:nth-child(even) {
      flex-direction: row-reverse;
    }

  }

  .result-size {
    height: 80px;
    width: 80px;
  }
}


:deep(.attack-control-export) {
  height: 90%;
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