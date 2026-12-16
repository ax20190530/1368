<template>
  <div class="target-manager">
    <div class="view-heard">
      <el-icon class="heard-icon" @click="createTargetVisible = true">
        <svg-icon name="chuangjian"/>
      </el-icon>
      <el-popover v-model:visible="searchOptionVisible" title="" width="600" :show-arrow="false" trigger="click">
        <template #reference>
          <el-icon title="过滤功能" class="heard-icon view-table">
            <svg-icon name="search"/>
          </el-icon>
        </template>
        <targetControlTool :toolData="toolData" @clearSearchOption="clearSearchOption"
                           @sendSearchOption="searchTable"/>
      </el-popover>
    </div>
    <PageTable :tableData="dataContent" @tableOperate="tableOperate"/>
    <DivTableMenu :option="tableMenuOption" @close="tableMenuOption.visible = false">
      <div class="table-menu-line" @click="openFootMap">
        <el-icon style="margin-right: 5px;">
          <svg-icon name="zuji"/>
        </el-icon>
        <p>足迹</p>
      </div>
    </DivTableMenu>
    <template v-if="createTargetVisible">
      <createTarget :visible="createTargetVisible" :updateRow="updateRow"
                    @close="createTargetVisible = false; updateRow.data = {}" @tableReload="getTableData"/>
    </template>
    <template v-if="footprintMapOption.visible">
      <footprintMap :visible="footprintMapOption.visible" @close="footprintMapOption.visible = false"
                    :data="footprintMapOption.data"/>
    </template>
  </div>
</template>
<script setup>
import {onMounted, reactive, ref} from "vue";
import {getTargetManagerApi, delTargetManagerApi} from '@/api/HomeViews/SituationalViews/SituationalViews1'
import createTarget from "@/components/HomeViews/SituationalViews/createTarget.vue";
import PageTable from "@/components/HomeViews/SituationalViews/PageTable.vue"
import {ElMessage} from "element-plus";
import IMPORTANT_LEVEL from "/public/json/IMPORTANT_LEVEL.json"
import targetControlTool from "@/components/HomeViews/SituationalViews/targetControlTool.vue"
import footprintMap from '@/components/HomeViews/SituationalViews/footprintMap.vue'
import DivTableMenu from '@/components/DivTableMenu.vue'


//查询条件
let searchOptionVisible = ref(false);
let toolData = reactive({
  data: {
    name: '',
    description: '',
    country: '',
    importantLevel: '',
    imeiList: [],
    imsiList: []
  }
})


//添加目标显隐
let createTargetVisible = ref(false);

//表格
const dataContent = reactive({
  tableKey: 'targetManager',
  tableName: '目标阅览',
  currentRow: true,
  tableNameVisible: true,
  columns: [
    {
      prop: 'name',
      label: '目标名称'
    },
    {
      prop: 'description',
      label: '描述'
    },
    {
      prop: 'country',
      label: '国家'
    },
    {
      prop: 'importantLevel',
      label: '严控等级',
      format: (row) => {
        return `<span>${IMPORTANT_LEVEL[row?.importantLevel]}<span>`
      }
    },
    {
      prop: 'imeiList',
      label: 'IMEI',
      width: "500",
      format: function (row) {
        let el = '';
        row.imeiList.forEach((r, index) => {
          el += `<span style="margin-bottom:5px;padding:0px 2px">${r}${(index + 1) < row.imeiList.length ? ',' : ''}</span>`;
        })
        return `<div class="imsi-column-style">${el}</div>`
      }
    },
    {
      prop: 'imsiList',
      label: 'IMSI',
      width: "500",
      format: function (row) {
        let el = '';
        row.imsiList.forEach((r, index) => {
          el += `<span style="margin-bottom:5px;padding:0px 2px">${r}${(index + 1) < row.imsiList.length ? ',' : ''}</span>`;
        })
        return `<div class="imsi-column-style">${el}</div>`
      }
    },
    {
      prop: 'createTime',
      label: '创建时间',
      width: "200",
    }
  ],
  evColumns: [{
    label: '操作',
    optionList: [{
      label: '<span style="color:#409eff;margin-right:10px;cursor:pointer">编辑</span>',
      fn: (row) => {
        updateRow.data = row;
        createTargetVisible.value = true;
      }
    }, {
      label: '<span style="color:#409eff;cursor:pointer;margin-right:10px">删除</span>',
      type: 'del',
      fn: (row) => {
        updateRow.data = row;
        delTarget();
      }
    }]
  }],
  data: [],
  page: {
    pageNum: 1,
    pageSize: 20,
    layout: 'total,prev,pager,next',
    total: 0
  },
})

//展示足迹
let footprintMapOption = reactive({
  data: {},
  visible: false,
})

function openFootMap() {
  footprintMapOption.data = checkRow;
  footprintMapOption.visible = true
}

//编辑某个用户
let updateRow = reactive({
  data: {}
});

//删除某个用户
function delTarget() {
  delTargetManagerApi({
    id: updateRow.data.id
  }).then(res => {
    ElMessage.success("删除目标成功")
    getTableData();
  }).catch(err => {
    ElMessage.error("删除目标失败")
  })
}


function searchTable(data) {
  toolData.data = data;
  getTableData(function (status) {
    status ? ElMessage.success("查询完成") : ElMessage.error("查询失败");
  });
}

function clearSearchOption(data) {
  toolData.data = data
}

//查询表格数据
function getTableData(cb) {
  getTargetManagerApi({...dataContent.page, ...toolData.data}).then(res => {
    if (res.data && res.data) {
      dataContent.data = res.data.records;
      dataContent.page.total = res.data.total;
      cb && cb(true);
    }
  }).catch(err => {
    cb && cb(false);
  })
}


//表格操作
let checkRow;

function tableOperate(operate, data) {
  if (operate == "page") {
    dataContent.page.pageNum = data.data;
    getTableData();
  }
  if (operate == "rowContextMenu") {
    checkRow = data[0];
    tableMenuOption.visible = true;
    tableMenuOption.left = data[2].x + 'px';
    tableMenuOption.top = data[2].y + 'px';
  }
}

//表格右键操作
let tableMenuOption = reactive({
  visible: false,
  left: 0,
  top: 0
})
onMounted(() => {
  getTableData();
})

</script>

<style lang="scss" scoped>
@import url('@/assets/css/vars.css');

.target-manager {
  height: 100%;
  background-color: var(--bgColor3);
  position: relative;

  :deep(.el-table) {
    .imsi-column-style {
      display: flex;
      flex-wrap: wrap;

    }
  }

}
</style>
