<template>
  <DivTitle v-if="tableData.tableNameVisible" :titleName="tableData.tableName" />
  <div class="table-bg" :class="!tableData.tableNameVisible ? 'table-full-height' : 'table-height'">
    <el-popover popper-class="sort-popper"
      :popper-style="{ padding: '0', borderRadius: '0', border: '1px solid #0e94ea' }" @show="popoverShow" width="auto"
      :show-arrow="false" trigger="click">
      <template #reference>
        <div class="table-icon">
          <el-icon title="列表展示设置">
            <svg-icon name="operation" />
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
              :disabled="tableData.checkbox && item.show" />
          </div>
          <div class="item-icon-bg">
            <el-icon>
              <svg-icon name="sort" />
            </el-icon>
          </div>
        </div>
      </div>
    </el-popover>

    <el-table class="common-table" border :class="tableData.class" v-onTableDrop="tableData" ref="tableRef"
      :stripe="tableData.stripe" :highlight-current-row="tableData.currentRow" :row-style="rowStyle"
      @row-click="hideContextMenu" @row-contextmenu="showContextMenu" :data="tableData.data"
      @current-change="currentChange">
      <el-table-column v-for="(item, index) in tableData.columns" :width="item.minWidth || item.width" :prop="item.prop"
        :label="item.label" :align="item.align" :key="index" show-overflow-tooltip>
        <template #default="{ row, column }" v-if="item.format">
          <span v-if="item.format" v-html="item.format(row)"></span>
          <span v-else>{{ row[item.prop] }}</span>
        </template>
      </el-table-column>
    </el-table>

  </div>
</template>
<script setup>
import { onMounted, reactive, watch, ref } from "vue";
import DivTitle from "@/components/DivTitle.vue";
import { Sortable } from "sortablejs"
import { deepClone } from "@/utils/commonUtil";
import SvgIcon from "@/components/SvgIcon/index.vue";

import { useStore } from "vuex";

const store = useStore();

const emits = defineEmits(['tableOperate'])

const props = defineProps({
  tableData: Object
})

let tableRef = ref();


watch(() => props.tableData.data, (value) => {
  value = value || []
  tableData.data = value.map((item, index) => {
    item.subId = index;
    return item;
  })

  //如果其中一行被选中，则重新赋予这行选中状态，解决数据刷新过程中选中状态丢失
  if (selectedRow.subId) {
    tableRef.value.setCurrentRow(tableData.data[selectedRow.subId]);
  }
})

const tableData = reactive({
  tableNameVisible: true,
  tableName: '',
  columns: [],
  data: [],
  sortData: [],
  stripe: true,
  checkbox: false
})

const rowStyle = ({ row }) => {
  return { background: store.state.systemConfig.collectColorList[row?.index] }
}

//选择某一行
let selectedRow = {};
const currentChange = (row) => {
  if (row) {
    selectedRow = row;
  }
}

const showContextMenu = (row, co, event) => {
  event.preventDefault();
  tableRef.value.setCurrentRow(row);
  if (!props.tableData._noCheckRowMenu) {
    if (!selectedRow) {
      return;
    }
    if (selectedRow.subId != row.subId) {
      return;
    }
  }


  let data = {
    row: row,
    x: event.clientX,
    y: event.clientY,
    show: true
  }
  emits('tableOperate', 'contextMenu', data)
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
  tableData.class = content.class;
  tableData.currentRow = content.currentRow || ''
  tableData.tableNameVisible = (content.tableNameVisible === '' || content.tableNameVisible === undefined) ? true : content.tableNameVisible
  tableData.tableName = content.tableName || '表'
  tableData.columns = content.columns || []
  tableData.data = content.data || []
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

.table-bg {
  position: relative;
  width: 100%;
  border: 2px solid #1a3f72;
  background: var(--bgColor3);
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