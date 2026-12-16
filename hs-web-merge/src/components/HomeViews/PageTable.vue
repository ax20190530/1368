<template>
  <DivTitle :titleName="tableData.tableName" v-if="tableData.tableNameVisible"/>
  <div class="table-bg">
    <el-popover popper-class="sort-popper"
                :popper-style="{ padding: '0', borderRadius: '0', border: '1px solid #0e94ea' }" @show="popoverShow"
                width="auto"
                :show-arrow="false" trigger="click">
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
    <el-table v-loading="loading" class="page-table" :row-class-name="highLightRow" border stripe
              @row-click="hideContextMenu" v-onTableDrop="tableData"
              :data="tableData.data" @selection-change="handleSelectionChange" @row-contextmenu="rowContextMenu">
      <el-table-column v-if="tableData.selectable" type="selection" width="55"></el-table-column>
      <template v-for="(item, index) in tableData.columns" :key="index">
        <el-table-column v-if="item.dataType === 'link'" :prop="item.prop" :width="item.minWidth || item.width"
                         :label="item.label"
                         show-overflow-tooltip>
          <template #default="{ row }">
            <el-link type="primary" :icon="Download">{{ row[item.prop] }}</el-link>
          </template>
        </el-table-column>
        <el-table-column v-else :width="item.minWidth || item.width" :prop="item.prop" :label="item.label"
                         show-overflow-tooltip>
          <template #default="{row}">
            <span v-if="item.format" v-html="item.format(row)"></span>
            <span v-else>{{ row[item.prop] }}</span>
          </template>
        </el-table-column>
      </template>
    </el-table>
    <div class="pagination-bg">
      <el-pagination hide-on-single-page v-model:current-page="props.tableData.page.currentPage"
                     v-model:page-size="props.tableData.page.pageSize" :layout="props.tableData.page.layout"
                     @current-change="currentChange" :total="pageTotal"/>
    </div>
  </div>
</template>
<script setup>


import {ref, onMounted, reactive, watch, computed} from "vue";
import DivTitle from "@/components/DivTitle.vue";
import {Sortable} from "sortablejs"
import {deepClone} from "@/utils/commonUtil";
import {Download} from "@element-plus/icons-vue";


const emits = defineEmits(['tableOperate'])

const props = defineProps({
  tableData: Object,
  loading: Boolean
})


let loading = computed(() => props.loading || false);

const pageTotal = ref(0);

const tableData = reactive({
  tableKey: '',
  tableNameVisible: '',
  tableName: '',
  columns: [],
  data: [],
  sortData: [],
  checkbox: false
})

const highLightRow = ({row}) => {
  const tableRow = props.tableData?.tableRow
  if (!tableRow) return ''
  if (row?.id === tableRow?.id) return 'select-row'
}

const currentChange = (e) => {
  let data = {
    key: tableData.tableKey,
    data: e
  }
  emits("tableOperate", 'page', data)
}

const hideContextMenu = (row, co, event) => {
  let obj = {
    key: tableData.tableKey,
    data: row,
    co
  }
  emits('tableOperate', 'tableRow', obj)
};


const initTable = () => {
  const content = props.tableData
  const columns = content.columns || []
  tableData.tableKey = content.tableKey || ''
  tableData.tableNameVisible = content.tableNameVisible == false ? content.tableNameVisible : true;
  tableData.tableId = content.tableId || ''
  tableData.tableName = content.tableName || '表'
  tableData.columns = content.columns || []
  tableData.data = content.data || []
  tableData.selectable = content.selectable || false;
  initSortableData(columns)
}

//右击表行事件
function rowContextMenu(row, el, event) {
  event.preventDefault();
  emits('tableOperate', 'rowContextMenu', arguments)
}


//多选操作
function handleSelectionChange(val) {
  emits('tableOperate', 'tableSelection', val)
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
watch(() => props.tableData.data, (value) => {
  value = value || []
  tableData.data = value;

  //#TODO解决element 告警的问题——某些方法已弃用
  pageTotal.value = props.tableData.page.total;
}, {
  immediate: true
})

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
  --el-fill-color-lighter: #0035ff !important;
}
</style>