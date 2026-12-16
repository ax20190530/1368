<template>
  <DivTitle :titleName="tableData.tableName"/>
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
    <el-table
        class="page-table"
        border
        v-onTableDrop="tableData"
        @selection-change="selectionChange"
        :row-class-name="rowClassName"
        :data="tableData.data">
      <el-table-column type="selection" width="55"/>
      <el-table-column
          v-for="(item,index) in tableData.columns"
          :width="item.minWidth || item.width"
          :prop="item.prop"
          :label="item.label"
          :key="index"
          show-overflow-tooltip>
        <template #default="{row}">
          <span v-if="item.format" v-html="item.format(row)"></span>
          <span v-else>{{ row[item.prop] }}</span>
        </template>
      </el-table-column>
      <el-table-column
          width="120"
          label="操作" prop="tableOption">
        <template #default="{row}">
          <div class="operate-bg">
            <el-switch :title="row.operate ? '启动' : '禁用'" v-model="row.operate" @change="changeOperate(row)"/>
            <el-icon title="编辑" @click="editOperate(row)" class="icon-bg">
              <svg-icon name="edit"/>
            </el-icon>
            <el-popconfirm title="确认删除吗？" confirm-button-text="确认" cancel-button-text="取消"
                           @confirm="deleteOperate(row)">
              <template #reference>
                <el-icon title="删除" class="icon-bg">
                  <svg-icon name="trash"/>
                </el-icon>
              </template>
            </el-popconfirm>
          </div>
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
import SvgIcon from "@/components/SvgIcon/index.vue";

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
  columns: [],
  data: [],
  sortData: [],
  checkbox: false,
})

const changeOperate = (row) => {
  row.status = row.operate ? 1 : 0
  let obj = {
    key: tableData.tableKey,
    data: row
  }
  emits('tableOperate', 'tableRow', obj)
}

const editOperate = (row) => {
  let obj = {
    key: tableData.tableKey,
    data: row
  }
  emits('tableOperate', 'editRow', obj)
}

const deleteOperate = (row) => {
  row.status = -1
  let obj = {
    key: tableData.tableKey,
    data: row
  }
  emits('tableOperate', 'tableRow', obj)
}

const rowClassName = ({rowIndex}) => {
  if (rowIndex === props.tableData.index) return 'select-row'
  return ''
}

const selectionChange = (list) => {
  let obj = {
    key: tableData.tableKey,
    data: list
  }
  emits('tableOperate', 'tableRows', obj)
}

const initTable = () => {
  const content = props.tableData
  const columns = content.columns || []
  tableData.tableKey = content.tableKey || ''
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

  .operate-bg {
    display: flex;
    align-items: center;

    .icon-bg {
      cursor: pointer;
      margin-left: 10px;
    }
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

:deep(.el-checkbox) {
  margin-bottom: 0;
}
</style>