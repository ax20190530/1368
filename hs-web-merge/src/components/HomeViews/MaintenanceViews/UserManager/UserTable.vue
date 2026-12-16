<template>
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
    <el-table class="common-table" border v-onTableDrop="tableData" :stripe="tableData.stripe"
              @row-click="hideContextMenu" @row-contextmenu="showContextMenu" :data="tableData.data">
      <el-table-column v-for="(item, index) in tableData.columns" :width="item.minWidth || item.width" :prop="item.prop"
                       :label="item.label" :key="index" show-overflow-tooltip/>
      <el-table-column width="200" label="操作" prop="tableOption">
        <template #default="{ row }">
          <el-button link type="primary" size="small"
                     @click="emits('tableOperate', 'updatePassword', row)">重置密码
          </el-button>
          <el-button link type="primary" size="small"
                     @click="emits('tableOperate', 'update', row)">编辑
          </el-button>
          <el-popconfirm title="确认删除？" @confirm="emits('tableOperate', 'delete', row)"
                         confirm-button-text="确认" cancel-button-text="取消" v-if="row.userId != systemPointer">
            <template #reference>
              <el-button link type="primary" size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>
<script setup>
import {computed, onMounted, reactive, watch} from "vue";
import DivTitle from "@/components/DivTitle.vue";
import {Sortable} from "sortablejs"
import {deepClone} from "@/utils/commonUtil";
import SvgIcon from "@/components/SvgIcon/index.vue";

const emits = defineEmits(['tableOperate'])

const props = defineProps({
  tableData: Object
})

let systemPointer = computed(() => sessionStorage.getItem('SYSTEM_WORK_POINTER'));

watch(() => props.tableData.data, (value) => {
  value = value || []
  tableData.data = value
})

const tableData = reactive({
  tableName: '',
  columns: [],
  data: [],
  sortData: [],
  stripe: true,
  checkbox: false
})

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
  height: calc(100% - 80px);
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