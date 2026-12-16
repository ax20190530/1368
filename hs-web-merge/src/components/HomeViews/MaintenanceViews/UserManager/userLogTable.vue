<template>
  <div class="table-search-model" :style="{ 'height': searchExpand ? 'unset' : '0px' }">

    <div class="table-search-line">
      <span>任务详情：</span>
      <span>

                <el-input v-model="searchForm.operatorDetails" style="width:200px" placeholder="请输入任务详情"/>
            </span>
    </div>


    <div class="table-search-line">
      <span>任务状态：</span>
      <span>
                <el-select v-model="searchForm.status" placeholder="请选择任务状态" style="width:200px" clearable>
                    <el-option v-for="item in store.state.userManager.userLogEnum.status" :value="item.code"
                               :label="item.name"/>
                </el-select>
            </span>
    </div>
    <div class="table-search-line">
      <span>任务ID：</span>
      <span>
                <el-input v-model="searchForm.taskId" placeholder="请输入任务ID" style="width:200px"/>
            </span>
    </div>
    <div class="table-search-line">
      <span>任务类型：</span>
      <span>
                <el-select v-model="searchForm.taskType" placeholder="请选择任务类型" style="width:200px" clearable>
                    <el-option v-for="item in store.state.userManager.userLogEnum.taskTypeId" :value="item.code"
                               :label="item.name"/>
                </el-select>
            </span>
    </div>


    <div class="table-search-line">
      <span>工作模式：</span>
      <span>
                <el-select v-model="searchForm.working_mode" placeholder="请选择工作模式" style="width:200px"
                           clearable>
                    <el-option v-for="item in store.state.userManager.userLogEnum.working_mode" :value="item.code"
                               :label="item.name"/>
                </el-select>
            </span>
    </div>
    <div class="table-search-line">
      <span>操作人：</span>
      <span>
                <el-select v-model="searchForm.userName" placeholder="请选择操作人" style="width:200px" clearable>
                    <el-option v-for="item in store.state.userManager.userTable.data" :value="item.userId"
                               :label="item.userName"/>
                </el-select>
            </span>
    </div>
    <div class="table-search-line">
      <span>起止时间：</span>
      <span>
                <el-date-picker v-model="searchForm.dateRange" value-format="YYYY-MM-DD HH:mm:ss" type="daterange"
                                range-separator="到" start-placeholder="开始时间" end-placeholder="结束时间"/>
            </span>
    </div>
    <div class="table-search-line">
      <span>模块：</span>
      <span>
                <el-checkbox-group v-model="searchForm.modular">
                    <el-checkbox v-for="(item, index) in store.state.userManager.permissionRouteData" :key="index"
                                 :label="item.name" :value="item.id"/>
                </el-checkbox-group>
            </span>
    </div>

    <div style="width:100%">
      <el-button type="primary" @click="search">查询</el-button>
      <el-button type="primary" @click="exportData" style="margin-left:20px;">导出</el-button>
    </div>
  </div>
  <div class="search-expand" @click="searchExpand = !searchExpand">
    <p></p><span>
            <el-icon :style="{ 'transform': searchExpand ? 'rotate(180deg)' : 'rotate(0deg)' }">
                <svg-icon name="expand"/>
            </el-icon>
        </span>
    <p></p>
  </div>
  <DivTitle :titleName="tableData.tableName"/>
  <div class="table-bg">
    <el-popover popper-class="sort-popper"
                :popper-style="{ padding: '0', borderRadius: '0', border: '1px solid #0e94ea' }" @show="popoverShow"
                width="auto" :show-arrow="false" trigger="click">
      <template #reference>
        <div class="table-icon">
          <el-icon title="列表展示设置">
            <svg-icon name="operation"/>
          </el-icon>
        </div>
      </template>
      <div class="sort-heard">
        <div class="sort-name-bg">
          <span>字段名称</span>
        </div>
        <div class="sort-checkbox-bg">
          <span>启用</span>
        </div>
        <div class="sort-icon-bg">
          <span>顺序</span>
        </div>
      </div>
      <div :id="`sort-table${tableData.tableKey}`">
        <div class="sort-item" v-for="(item) in tableData.sortData" :key="item">
          <div class="item-name-bg" :title="item.label">
            <span>{{ item.label }}</span>
          </div>
          <div class="item-checkbox-bg">
            <el-checkbox class="sort-checkbox" @change="changeCheckBox" v-model="item.show"
                         :disabled="tableData.checkbox && item.show"/>
          </div>
          <div class="item-icon-bg">
            <el-icon>
              <svg-icon name="sort"/>
            </el-icon>
          </div>
        </div>
      </div>
    </el-popover>
    <!-- {{tableHeight}} -->
    <el-table class="common-table" border v-onTableDrop="tableData" :height="tabledHeight"
              :stripe="tableData.stripe" @row-click="hideContextMenu" @row-contextmenu="showContextMenu"
              :data="tableData.data">
      <el-table-column v-for="(item, index) in tableData.columns" :width="item.minWidth || item.width" :prop="item.prop"
                       :label="item.label" :key="index">
        <template #default="scope">
          {{ codeToName(scope.row[item.prop], item.filter || item.prop) }}
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="width:300px;margin: 0 auto" v-model:current-page="tableData.page.pageNum"
                   :page-size="tableData.page.pageSize" :total="tableData.page.total" @current-change="search"
                   layout="prev, pager, next"/>


  </div>
</template>
<script setup>
import {computed, onMounted, reactive, watch, ref, onUnmounted} from "vue";
import DivTitle from "@/components/DivTitle.vue";
import {Sortable} from "sortablejs"
import {deepClone} from "@/utils/commonUtil";
import SvgIcon from "@/components/SvgIcon/index.vue";
import {useStore} from "vuex";
import {exportLogApi} from '@/api/HomeViews/MaintenanceViews/UserManager'
import dayjs from "dayjs";
import {ElMessage} from "element-plus";


const store = useStore();
const emits = defineEmits(['tableOperate'])
const props = defineProps({
  tableData: Object
})

//自适应表格高度
let tabledHeight = computed(function () {
  return `${window.innerHeight - (searchExpand.value ? 475 : 317)}px`
})


//查询操作人
store.dispatch('getUserList');


//将code转为name
let codeToName = computed(() => function (value, key) {
  if (store.state.userManager.userLogEnum[key]) {
    let data = store.state.userManager.userLogEnum[key].filter(v => v.code == value);
    return data.length ? data[0].name : value;
  } else {
    return value;
  }

})


//展开查询
let searchExpand = ref(false);
//查询的条件
let searchForm = reactive({
  operatorDetails: '',
  dateRange: new Date(2000, 1, 1, 1, 1, 1),
  status: '',
  userName: '',
  taskId: '',
  taskType: '',
  modular: [],
  working_mode: '',
  startTime: "",
  endTime: "",
})

function isSearchValue() {
  let obj = {};
  for (let key in searchForm) {
    if (Array.isArray(searchForm[key])) {
      if (searchForm[key].length) obj[key] = searchForm[key];
    }
    if (searchForm[key] != "") {
      obj[key] = searchForm[key];
    }
  }
  return obj;
}

//查询
function search() {
  if (searchForm.dateRange && searchForm.dateRange.length) {
    searchForm.startTime = searchForm.dateRange[0];
    searchForm.endTime = searchForm.dateRange[1];
  } else {
    searchForm.dateRange = '';
  }

  if (searchForm.userName) {
    searchForm.userName = store.state.userManager.userTable.data.filter(v => v.userId == searchForm.userName)[0].userName;
  }


  //判断参数是否有值;
  let search = isSearchValue();

  if (searchExpand.value) {
    store.dispatch('getUserLogList', {...tableData.page, ...search});
  } else {
    store.dispatch('getUserLogList', {...tableData.page});
  }

}

const keyDown = (e) => {
  if (e.key === 'Enter' || e.keyCode === 13) search()
}

onMounted(() => {
  window.addEventListener("keydown", keyDown)
})

onUnmounted(() => {
  window.removeEventListener("keydown", keyDown)
})

//导出
function exportData() {
  if (searchForm.dateRange.length) {
    searchForm.startTime = searchForm.dateRange[0];
    searchForm.endTime = searchForm.dateRange[1];
  }
  if (!searchForm.startTime || !searchForm.endTime) {
    ElMessage.warning('请选择开始结束时间')
    return
  }
  //判断参数是否有值;
  let search = isSearchValue();
  exportLogApi({...tableData.page, ...search}).then(blob => {
    if (!blob) return;
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `${new dayjs().format('YYYY_MM_DD HH:mm:ss')}.txt`;
    document.body.appendChild(a);
    a.click();
    a.remove();
    window.URL.revokeObjectURL(url);
  }).catch(err => console.log(err));
}


watch(() => props.tableData.data, (value) => {
  value = value || []
  tableData.data = value
})

watch(() => props.tableData.page, (value) => {
  value = value || {};
  tableData.page = value
})

const tableData = reactive({
  tableName: '',
  columns: [],
  data: [],
  sortData: [],
  stripe: true,
  checkbox: false,
  page: {
    pageSize: 20,
    pageNum: 1,
    total: 0
  }
})
//查询role表格
store.dispatch('getUserLogList', props.tableData.page);
const showContextMenu = (row, co, event) => {
  event.preventDefault();
  let data = {
    row: row,
    x: event.clientX,
    y: event.clientY,
    show: true
  }
  emits('tableOperate', 'common', data)
};

const hideContextMenu = () => {
  let data = {
    show: false
  }
  emits('tableOperate', 'common', data)
};

const initTable = () => {
  const content = props.tableData
  const columns = content.columns || []
  tableData.tableKey = content.tableKey || ''
  tableData.tableName = content.tableName || '表'
  tableData.columns = content.columns || []
  tableData.data = content.data || []
  tableData.page = content.page || {}
  tableData.stripe = content?.stripe !== undefined ? content?.stripe : true
  initSortableData(columns)
}

const initSortable = () => {
  const el = document.getElementById(`sort-table${tableData.tableKey}`);
  new Sortable(el, {
    animation: 150,
    // ghostClass: 'active-sort-item'
    onEnd: (e) => {
      updateColumns(e.oldIndex, e.newIndex)
    }
  })
}

const changeCheckBox = () => {
  let sortData = tableData.sortData
  let columns = []
  sortData.forEach((item) => {
    if (item.show) {
      //将columns原有的值，重新赋予新的columns，目的是为了保证排序后宽度一致
      let index = tableData.columns.findIndex(v => v.prop == item.prop);
      let column = {
        ...tableData.columns[index],
        label: item.label,
        prop: item.prop
      }
      columns.push(column)
    }
  })
  if (columns.length === 1) tableData.checkbox = true
  else tableData.checkbox = false
  tableData.columns = columns
}

const updateColumns = (o, n) => {
  let sortData = tableData.sortData
  let spliceColumn = sortData.splice(o, 1)[0]
  sortData.splice(n, 0, spliceColumn)
  changeCheckBox()
}

const popoverShow = () => {
  initSortable()
}

const initSortableData = (columns) => {
  let sortData = deepClone(columns)
  if (sortData.length === 1) tableData.checkbox = true
  else tableData.checkbox = false
  sortData.forEach((item) => {
    item.show = true
  })
  tableData.sortData = sortData
}

onMounted(() => {
  if (!props.tableData) return;
  initTable()
})
</script>
<style lang="scss" scoped>
@import url('@/assets/css/vars.css');

.table-search-model {
  color: var(--el-text-color-regular);
  // margin: 20px 0px;
  display: flex;
  line-height: 32px;
  flex-wrap: wrap;
  transition: all .3s;
  overflow: hidden;

  .table-search-line {
    display: flex;
    margin-right: 20px;

    span {
      &:nth-child(1) {
        font-size: 16px;
        font-weight: bold;
        color: #fff;
        white-space: nowrap;
      }
    }

    .el-checkbox-group {
      margin-top: 9px;
    }
  }
}

.search-expand {
  display: flex;
  color: var(--borderBgColor);;
  height: 30px;
  line-height: 30px;
  justify-content: center;
  cursor: pointer;

  p {
    margin-top: 14px;
    width: 300px;
    height: 0px;
    border-bottom: 1px solid var(--borderBgColor);;
  }

  span {
    margin: 0px 30px;
    font-size: 16px;
  }
}

.table-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  background: var(--bgColor3);
  border: 2px solid #1a3f72;
  box-sizing: border-box;

  .common-table {
    height: 100%;
    //background: transparent;
  }

  .table-header {
    //background: transparent;
  }

  .table-row {
    //background: transparent;
  }

  :deep(.el-table__inner-wrapper::before) {
    height: 0;
  }
}

.sort-popper {
  .sort-heard {
    display: flex;
    align-items: center;
    //justify-content: space-between;
    border: 1px solid #0e94ea;

    .sort-name-bg {
      max-width: 200px;
      width: calc(100% - 80px);
      text-align: center;
    }

    .sort-checkbox-bg {
      min-width: 40px;
      width: 40px;
      text-align: center;
    }

    .sort-icon-bg {
      min-width: 40px;
      width: 40px;
      text-align: center;
    }
  }

  .sort-item {
    display: flex;
    align-items: center;
    border: 1px solid #0e94ea;
    cursor: move !important;

    .item-name-bg {
      max-width: 200px;
      width: calc(100% - 80px);
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
      text-align: center;
      padding: 0 10px;
      box-sizing: border-box;
    }

    .item-checkbox-bg {
      display: flex;
      align-items: center;
      justify-content: center;
      min-width: 40px;
      width: 40px;

      .sort-checkbox {
        margin-bottom: 0 !important;
      }
    }

    .item-icon-bg {
      min-width: 40px;
      width: 40px;
      text-align: center;
    }
  }

  .active-sort-item {
    background: #015B8D;
  }
}
</style>
