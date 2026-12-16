<template>
  <div class="control-train">
    <div class="below-left">
      <div class="view-heard">
        <el-popover v-model:visible="searchToolTask.model" width="auto" placement="top-end" :show-arrow="false"
                    trigger="click">
          <template #reference>
            <el-icon class="heard-icon view-table">
              <svg-icon name="search"/>
            </el-icon>
          </template>
          <div class="search-bg" style="width: 600px;">
            <ControlToolTrain :toolData="taskContent.page" @toolOperate="toolOperate"/>
          </div>
        </el-popover>
      </div>
      <ControlPageTable1 :tableData="taskContent" @tableOperate="tableOperate"/>
      <ControlToolLog v-if="ControlToolLogVisible" :data="checkRow" :visible="ControlToolLogVisible"
                      @close="ControlToolLogVisible = false"/>
      <template v-if="exportVisible">
        <AttackControlExport :visible="exportVisible" @close="exportVisible = false;" :taskId="checkRow?.taskId"/>
      </template>


      <ControlTranToolLog v-if="ControlTranToolLogVisible" :data="checkRow" :visible="ControlTranToolLogVisible"
                          @close="ControlTranToolLogVisible = false"/>
    </div>
  </div>
  <!-- <component :is="taskType.component" /> -->
</template>
<script setup>

import {reactive, ref} from "vue";
import ControlPageTable1 from "@/components/HomeViews/ControlViews/ControlView1/ControlPageTable1.vue";
import ControlToolLog from "@/components/HomeViews/ControlViews/ControlView3/ControlToolLog.vue";
import ControlTranToolLog from "@/components/HomeViews/ControlViews/ControlView3/ControlTranToolLog.vue";
import ControlToolTrain from "@/components/HomeViews/ControlViews/ControlView3/ControlToolTrain.vue";
import AttackControlExport from "@/components/HomeViews/ControlViews/ControlView1/AttackControlExport.vue";
import ATTACK_TYPE from "/public/json/ATTACK_TYPE.json";
import ATTACK_STATUS from "/public/json/ATTACK_STATUS.json";
import {lonLatToDMS} from "@/utils/turfUtil.js"
import {useStore} from "vuex";

const store = useStore();

//控制日志导出
let ControlToolLogVisible = ref(false);
let ControlTranToolLogVisible = ref(false);

const searchToolTask = reactive({
  model: false
})

//评估报告显隐
let exportVisible = ref(false);


//table
const taskContent = reactive({
  tableKey: 'attack',
  tableName: '任务列表',
  columns: [
    {
      width: 100,
      prop: 'workingMode',
      label: '工作模式',
      format: (row) => {
        return store.state.systemConfig.workingModeList[row.workingMode].code
      }
    },
    {
      width: 90,
      prop: 'noradId',
      label: '卫星编号'
    },
    {
      width: 80,
      prop: 'spotBeamId',
      label: '波束号'
    },
    {
      width: 160,
      prop: 'imei',
      label: 'IMEI'
    },
    {
      width: 80,
      prop: 'taskId',
      label: '任务ID'
    },
    {
      prop: 'name',
      label: '任务名'
    },
    {
      width: 120,
      prop: 'statusLabel',
      label: '任务状态'
    },
    {
      width: 160,
      prop: 'imsi',
      label: 'IMSI'
    },
    {
      width: 73,
      prop: 'tbcnid',
      label: 'tBCnid'
    },
    {
      width: 100,
      prop: 'taskTypeLabel',
      label: '类型'
    },
    {
      width: 100,
      prop: 'duration',
      label: '持续时间'
    },
    {
      prop: 'taskTime',
      label: '任务时间',
      width: 320,
      format: function (row) {
        return `<span>${row.execTime || ''} - ${row.finishTime || ''}</span>`
      }
    },
    {
      prop: 'lonlat',
      label: '经纬度',
      width: 200,
      format: function (row) {
        return `<span>${lonLatToDMS([row.slongitude, row.slatitude])}</span>`
      }
    },
    {
      prop: 'callerNumber',
      label: '主叫'
    },
    {
      prop: 'calledNumber',
      label: '被叫'
    },
    {
      width: 100,
      prop: 'result',
      label: '评估结果',
      format: function (row) {
        return `<span>${row.result === 0 ? '失败' : row.result === 1 ? '成功' : ''}</span>`
      }
    },
    {
      prop: 'owner',
      label: '创建人'
    },
    {
      width: 180,
      prop: 'createTime',
      label: '创建时间'
    }
  ],
  page: {
    currentPage: 1,
    pageSize: 20,
    layout: 'total,prev,pager,next',
    total: 0
  },
  data: []
})

//筛选操作
const toolOperate = (data) => {
  taskContent.data = data.records
  taskContent.page.pageSize = data.size
  taskContent.page.total = data.total
}

//table操作
let checkRow = reactive({})
const tableOperate = (type, content) => {
  checkRow = content;
  if (type === 'initLog') {
    ControlToolLogVisible.value = true;
  }
  if (type === 'initTranLog') {
    ControlTranToolLogVisible.value = true;
  }
  if (type === 'initControlExport') {

    store.commit('setTaskId', content.taskId)
    exportVisible.value = true;
  }
}

</script>

<style lang="scss" scoped>
.control-train {
  height: 100%;
  display: flex;
  flex-direction: column;

  .below-left {
    position: relative;
    height: 100%;
  }
}
</style>