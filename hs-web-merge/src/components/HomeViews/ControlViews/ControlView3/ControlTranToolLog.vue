<template>
  <el-dialog class="dialog-style" title="训练报告" width="80%" draggable @close="emits('close')"
             v-model="props.visible">
    <h2>基本信息</h2>
    <el-descriptions border :column="2">
      <el-descriptions-item label="任务名称:" min-width="85">
        <el-text>{{ props.data.name || '--' }}</el-text>
      </el-descriptions-item>
      <el-descriptions-item label="任务ID:" min-width="85">
        <el-text>{{ props.data.taskId || '--' }}</el-text>
      </el-descriptions-item>
      <el-descriptions-item label="任务类型:" min-width="85">
        <el-text>{{ ATTACK_TYPE[props.data.taskTypeId]?.label || '--' }}</el-text>
      </el-descriptions-item>
      <el-descriptions-item label="任务时长:" min-width="85">
        <el-text v-if="props.data.finishTime">{{ useTime.toFixed(2) || '--' }}h</el-text>
      </el-descriptions-item>
      <el-descriptions-item label="开始时间:" min-width="85">
        <el-text>{{ props.data.execTime || '--' }}</el-text>
      </el-descriptions-item>
      <el-descriptions-item label="结束时间:" min-width="85">
        <el-text>{{ props.data.finishTime || '--' }}</el-text>
      </el-descriptions-item>
      <el-descriptions-item label="经纬度:" min-width="85">
        <el-text>{{ convertLatLon(props.data?.sLatitude, props.data?.sLongitude) }}</el-text>
      </el-descriptions-item>
      <el-descriptions-item label="用户:" min-width="85">
        <el-text>{{ props.data.account || '--' }}({{ props.data.owner || '--' }})</el-text>
      </el-descriptions-item>
    </el-descriptions>
    <h2>训练评估结果</h2>
    <div class="control-tran-result">
      <div>
        <h3 style="margin-bottom: 10px;">训练步骤评估结果:</h3>
        <p style="margin-left:10px">{{ result.data.trainingModelResult || '未生成结果！' }}</p>
      </div>
      <div>
        <el-popover
            title="异常日志"
            :width="800"
            placement="left-start"
            trigger="click">
          <template #reference>
            <el-button link type="primary" style="float: right;height: 12px;"
                       v-if="props.data?.execTime && props.data?.finishTime">详情
            </el-button>
          </template>
          <el-table :data="result.data?.errorLogs || []" show-overflow-tooltip style="width: 100%;height: 300px;">
            <el-table-column prop="createTime" label="时间" width="180"/>
            <el-table-column prop="modular" label="服务模块" width="180">
              <template #default="{ row }">
                {{ serviceName(row?.modular) }}
              </template>
            </el-table-column>
            <el-table-column prop="message" label="内容"/>
          </el-table>
        </el-popover>
        <h3 style="margin-bottom: 10px;">设备状态评估结果:</h3>
        <p style="margin-left:10px">{{ result.data.facilityResult || '未生成结果！' }}</p>
      </div>
    </div>
    <div class="control-tran-tool" style="margin-top:20px;position: relative;">
      <el-scrollbar>
        <ControlToolTable class="control-tran-table" :tableData="dataContent" @tableOperate="tableOperate"/>
      </el-scrollbar>
    </div>
  </el-dialog>
</template>
<script setup>
import {computed, onMounted, reactive} from "vue";
import {ElMessage} from "element-plus";
import ControlToolTable from "@/components/HomeViews/ControlViews/ControlView3/ControlToolTable1.vue";

import {selectListByTrainingIdApi, getSelectResultByTrainingId} from '@/api/HomeViews/MaintenanceViews/SystemConfig.js'
import ATTACK_TYPE from "../../../../../public/json/ATTACK_TYPE.json";
import {convertLatLon} from "@/utils/commonUtil";

const emits = defineEmits(['toolOperate'])


import {useStore} from "vuex";

const store = useStore();

let serviceName = computed(() => function (item) {
  return store.state.systemConfig.serviceNameList[item]
})

//评估结果
let result = reactive({
  data: ''
})
const props = defineProps({
  visible: Boolean,
  data: Object
})

let useTime = computed(() => {
  return (new Date(props.data.finishTime).getTime() - new Date(props.data.execTime).getTime()) / 3600000
})

//查询训练结果
function getResult() {
  let req = {
    trainingId: props.data.trainingModeId
  }
  if (props.data.execTime && props.data.finishTime) {

    req.beginTime = props.data.execTime;
    req.endTime = props.data.finishTime;
  }
  getSelectResultByTrainingId(req).then(res => {
    if (res.data) {
      result.data = res.data;
    }
  }).catch(err => {
    ElMessage.error('查询训练结果失败');
  })
}

getResult();

const dataContent = reactive({
  tableKey: 'contralToolLog',
  tableName: '操作步骤',
  columns: [{
    label: '创建时间',
    prop: 'createTime',
    width: '200',
  }, {
    label: '操作',
    prop: 'details',
    width: '500'
  }, {
    label: '分析结果',
    prop: 'typeStr',
    format: (val) => {
      return `<span style="color:${val.type == 2 ? '#00FF00' : val.type == 3 ? 'red' : 'unset'}">${val.typeStr}</span>`
    }
  }],
  data: [],
  page: {
    currentPage: 1,
    pageSize: 20,
    layout: 'total,prev,pager,next',
    total: 0,
  },
})

//查询数据
function getLogs() {
  selectListByTrainingIdApi({
    pageSize: dataContent.page.pageSize,
    pageNum: dataContent.page.currentPage,
    trainingId: props.data.trainingModeId
  }).then(res => {
    if (res.data) {
      dataContent.page.total = res.data.total;
      let data = res.data.records;
      let optionList = ['操作记录', '操作正常', '操作异常']
      let tackModuleList = ['任务新增']
      dataContent.data = data.map(v => {
        v.tackModuleStr = tackModuleList[v.tackModule - 1];
        v.typeStr = optionList[v.type - 1];
        return v;
      });
    }
  }).catch((() => {
    ElMessage.info("查询失败")
  }))
}

getLogs();

onMounted(() => {
})

function tableOperate(type, data) {
  if (type == 'page') {
    getLogs();
  }
}

</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');

.control-tran-result {
  background: var(--bgColor3);
  display: flex;

  div {
    flex: 1;
    border: 1px solid var(--borderBgColor);
    padding: 10px;

    h3 {
      margin: 0px;
    }

    &:nth-child(1) {
      margin-right: 20px;
    }
  }

  p {
    margin: 0px;
  }
}

.control-tran-tool {
  :deep(.el-table) {
    height: 400px;
  }
}


.tool-bg {
}
</style>