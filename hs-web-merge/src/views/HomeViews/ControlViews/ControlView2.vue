<template>
  <div class="view-bg">
    <div class="view-upper">
      <div class="view-heard">

      </div>
      <ControlTool :toolData="dataContent.page" @toolOperate="toolOperate"/>
    </div>
    <div class="view-below">
      <div class="view-heard">

      </div>
      <ControlPageTable :tableData="dataContent" @tableOperate="tableOperate"/>
    </div>
  </div>
</template>
<script setup>
import ControlTool from "@/components/HomeViews/ControlViews/ControlView2/ControlTool.vue"
import ControlPageTable from "@/components/HomeViews/ControlViews/ControlView2/ControlPageTable.vue"
import {onMounted, reactive} from "vue";
import CONTROL_TYPE from "/public/json/CONTROL_TYPE.json";
import IMPORTANT_LEVEL from "/public/json/IMPORTANT_LEVEL.json";

const dataContent = reactive({
  tableKey: 'control',
  tableName: '严控列表',
  columns: [
    {
      prop: 'controlTypeLabel',
      label: '严控类型'
    },
    {
      prop: 'controlContent',
      label: '严控内容'
    },
    {
      prop: 'importantLevelLabel',
      label: '严控等级'
    },
    {
      prop: 'createTime',
      label: '创建时间'
    },
    {
      prop: 'createUser',
      label: '创建用户'
    },
    {
      prop: 'details',
      label: '备注信息'
    }
  ],
  page: {
    currentPage: 1,
    pageSize: 10,
    layout: 'total,prev,pager,next',
    total: 0,
    editRow: '',
    tableRow: '',
    tableRows: []
  },
  data: []
})

const toolOperate = (data) => {
  if (data) {
    const records = handleTableData(data.records)
    dataContent.data = records
    dataContent.page.pageSize = data.size
    dataContent.page.total = data.total
  } else {
    dataContent.page.editRow = ''
  }
}

const handleTableData = (data) => {
  data = data || []
  data.forEach((item) => {
    item.controlTypeLabel = CONTROL_TYPE[item.controlType]
    item.importantLevelLabel = IMPORTANT_LEVEL[item.importantLevel]
    item.createUser = `${item.owner}(${item.account})`
    item.operate = item.status === 1
  })
  return data
}

const tableOperate = (type, content) => {
  if (type === 'editRow') {
    let key = content.key
    let data = content.data || ''
    if (key === 'control') {
      dataContent.page.editRow = data
    }
  }
  if (type === 'tableRow') {
    let key = content.key
    let data = content.data || ''
    if (key === 'control') {
      dataContent.page.tableRow = data
    }
  }
  if (type === 'tableRows') {
    let key = content.key
    let data = content.data || []
    if (key === 'control') {
      dataContent.page.tableRows = data
    }
  }
}

onMounted(() => {

})

</script>

<style lang="scss" scoped>
@import url('@/assets/css/vars.css');

.view-bg {
  height: 100%;
  width: 100%;

  .view-upper {
    height: 285px;
    width: 100%;
    background: var(--bgColor3);
    position: relative;
  }

  .view-below {
    height: calc(100% - 295px);
    width: 100%;
    background: #FFFFFF;
    position: relative;
    margin-top: 10px;
  }

}

</style>