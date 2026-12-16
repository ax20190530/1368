<template>
  <DivTitle :titleName="tableData.tableName" v-if="tableData.tableNameVisible"/>
  <div class="table-bg">
    <el-popover popper-class="sort-popper"
                :popper-style="{ padding: '0', borderRadius: '0', border: '1px solid #0e94ea' }" @show="popoverShow"
                width="auto"
                :show-arrow="false" trigger="click">
      <template #reference>
        <div class="table-icon">
          <el-icon>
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
    <el-table v-onTableDrop="tableData" class="page-table" border :row-class-name="rowClassName"
              @row-click="hideContextMenu" :data="tableData.data">
      <el-table-column v-for="(item, index) in tableData.columns" :width="item.minWidth || item.width" :prop="item.prop"
                       :label="item.label" :key="index" show-overflow-tooltip>
        <template #default="{ row }">
          <div style="display: block" class="format-column" v-if="item.format" v-html="item.format(row)"></div>
          <span v-else>{{ row[item.prop] }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="tableOption" fixed="right" width="110" label="操作">
        <template #default="{ row }">
          <el-button link type="primary" size="small" v-if="row?.status === 0"
                     @click="emits('tableOperate','confirm',{taskId:row?.taskId})">确认
          </el-button>
          <el-button link type="primary" size="small" @click="toInfoPage(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-bg">
      <el-pagination hide-on-single-page v-model:current-page="props.tableData.page.currentPage"
                     v-model:page-size="props.tableData.page.pageSize" :layout="props.tableData.page.layout"
                     :total="props.tableData.page.total"/>
    </div>
  </div>
</template>
<script setup>
import {onMounted, reactive, watch} from "vue";
import DivTitle from "@/components/DivTitle.vue";
import {Sortable} from "sortablejs"
import {deepClone} from "@/utils/commonUtil";
import {useStore} from "vuex";

const store = useStore();

const emits = defineEmits(['tableOperate'])

const props = defineProps({
  tableData: Object
})

watch(() => props.tableData.data, (value) => {
  value = value || []
  tableData.data = value
})

const tableData = reactive({
  tableKey: '',
  tableName: '',
  tableNameVisible: '',
  columns: [],
  data: [],
  sortData: [],
  checkbox: false,
})


const rowClassName = ({rowIndex, row}) => {
  const {status} = row || {}
  if (status === 3 && rowIndex === props.tableData.index) return 'allow-run-task-row select-row'
  if (status === 3) return 'allow-run-task-row'
  if (status === 5 && rowIndex === props.tableData.index) return 'run-task-row select-row'
  if (status === 5) return 'run-task-row'
  if (rowIndex === props.tableData.index) return 'select-row'
  return ''
}

const hideContextMenu = (row, co, event) => {
  let obj = {
    key: tableData.tableKey,
    data: row
  }
  emits('tableOperate', 'tableRow', obj)
};

const toInfoPage = ({taskId}) => {
  store.commit('setTaskId', taskId)
  store.commit('setPageView', 'details')
}

const initTable = () => {
  const content = props.tableData
  const columns = content.columns || []
  tableData.tableKey = content.tableKey || ''
  tableData.tableId = content.tableId || ''
  tableData.tableNameVisible = content.tableNameVisible || false
  tableData.tableName = content.tableName || '表'
  tableData.columns = content.columns || []
  tableData.data = content.data || []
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

.table-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  background: var(--bgColor3);
  box-sizing: border-box;

  .page-table {
    height: calc(100% - 32px);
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

  .pagination-bg {
    background: var(--bgColor1);
    width: 100%;
    height: 32px;
    display: flex;
    justify-content: center;
    align-items: center;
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

:deep(.select-row) {
  background: #0035ff !important;
  color: #FFFFFF !important;
  --el-table-row-hover-bg-color: #0035ff !important;
}

:deep(.allow-run-task-row) {
  color: #50E648 !important;
  font-weight: 600;
}

:deep(.run-task-row) {
  //color: #F75691 !important;
  //color: #F46F4B !important;
  color: #F07250 !important;
  font-weight: 600;
}
</style>
