<template>
  <DivTitle :titleName="tableData.tableName" :titleTip="tableData.tableTip" v-if="tableData.tableNameVisible" />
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
    <el-table class="page-table" v-onTableDrop="tableData" :id="tableData.tableKey" border :row-style="rowStyle"
      @row-click="hideContextMenu" @row-contextmenu="rowContextMenu" :data="tableData.data">
      <el-table-column v-for="(item, index) in tableData.columns" :width="item.minWidth || item.width" :prop="item.prop"
        :label="item.label" :key="index" show-overflow-tooltip>
        <template #default="{ row }">
          <div style="display: block" class="format-column" v-if="item.format" v-html="item.format(row)"></div>
          <span v-else>{{ row[item.prop] }}</span>
        </template>
      </el-table-column>
      <el-table-column v-for="(item, index) in tableData.evColumns" :width="item.minWidth || item.width"
        :prop="item.prop" :label="item.label" :key="index" show-overflow-tooltip>
        <template #default="{ row }">
          <!-- {{ item }} -->
          <span v-for="(td, tdIndex) in item.optionList" :key="tdIndex">
            <span v-if="td.type == 'del'">
              <el-popconfirm title="确认删除任务？" confirm-button-text="确认" cancel-button-text="取消" @confirm="td.fn(row)">
                <template #reference>
                  <span v-html="td.label"></span>
                </template>
              </el-popconfirm>
            </span>
            <span v-else @click="td.fn(row)" v-html="td.label"></span>
          </span>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-bg">
      <el-pagination hide-on-single-page v-model:current-page="props.tableData.page.currentPage"
        v-model:page-size="props.tableData.page.pageSize" :layout="props.tableData.page.layout" :total="pageTotal"
        @current-change="currentChange" />
    </div>
  </div>
</template>
<script setup>
import { onMounted, reactive, watch, ref } from "vue";
import DivTitle from "@/components/DivTitle.vue";
import { Sortable } from "sortablejs"
import { deepClone } from "@/utils/commonUtil";

const emits = defineEmits(['tableOperate'])

const props = defineProps({
  tableData: Object
})

const pageTotal = ref(0);


const tableData = reactive({
  tableKey: '',
  tableId: '',
  tableName: '',
  tableNameVisible: '',
  tableTip: '',
  columns: [],
  evColumns: [],
  data: [],
  sortData: [],
  checkbox: false
})

const rowStyle = ({ row }) => {
  if (row?.importanceLevel === 2) return { color: '#ffcc00' }
}

//右击表行事件
function rowContextMenu(row, el, event) {
  event.preventDefault();
  emits('tableOperate', 'rowContextMenu', arguments)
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
    data: row
  }
  emits('tableOperate', 'tableRow', obj)
};
const initTable = () => {
  const content = props.tableData
  const columns = content.columns || []
  tableData.tableKey = content.tableKey || ''
  tableData.tableId = content.tableId || ''
  tableData.tableName = content.tableName || '表'
  tableData.tableNameVisible = content.tableNameVisible || false
  tableData.tableTip = content.tableTip || ''
  tableData.columns = content.columns || []
  tableData.evColumns = content.evColumns || []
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

watch(() => props.tableData.data, (value) => {
  value = value || []
  tableData.data = value
  //TODO 解决element 告警的问题——某些方法已弃用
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
</style>