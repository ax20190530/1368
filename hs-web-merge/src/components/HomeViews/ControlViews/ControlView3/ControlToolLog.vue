<template>
  <el-dialog class="dialog-style" title="任务日志列表" width="80%" draggable @close="emits('close')"
             v-model="props.visible">
    <div style="margin-top:20px">
      <ControlToolTable :tableData="dataContent" @tableOperate="tableOperate"/>
    </div>
  </el-dialog>
</template>
<script setup>
import {onMounted, reactive, ref, watch} from "vue";
import {ElMessage} from "element-plus";
import ControlToolTable from "@/components/HomeViews/ControlViews/ControlView3/ControlToolTable.vue";

import {getUserLogApi} from '@/api/HomeViews/MaintenanceViews/UserManager.js'

const emits = defineEmits(['toolOperate'])

const props = defineProps({
  visible: Boolean,
  data: Object
})

const dataContent = reactive({
  tableKey: 'contralToolLog',
  tableName: '任务日志',
  columns: [{
    label: '创建时间',
    prop: 'createTime',
    width: '200',
  }, {
    label: '操作人',
    prop: 'userName',
  }, {
    label: '工作模式',
    prop: 'workingMode',
    filter: 'working_mode'
  }, {
    label: '服务模块',
    prop: 'modularId',
  }, {
    label: '操作内容',
    prop: 'operatorDetails',
  }, {
    label: '任务类型',
    prop: 'taskTypeId',
  }, {
    label: '任务状态',
    prop: 'status',
  },],
  data: [],
  page: {
    currentPage: 1,
    pageSize: 10,
    layout: 'total,prev,pager,next',
    total: 0,
  },
})

//查询数据
function getLogs() {
  getUserLogApi({
    pageSize: dataContent.page.pageSize,
    pageNum: dataContent.page.currentPage,
    taskId: props.data.taskId
  }).then(res => {
    if (res.data.records) {
      dataContent.data = res.data.records;
    }
  }).catch((() => ElMessage.info("查询失败")))
}

getLogs();

onMounted(() => {
})

function tableOperate() {

}

</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');

.tool-bg {
}
</style>