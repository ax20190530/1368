<template>
  <div class="key-manager">
    <div class="below-left">
      <div class="view-heard">
        <el-tooltip content="下载密钥模板" effect="dark">
          <el-icon class="heard-icon" @click="exportModel">
            <svg-icon name="daochu"/>
          </el-icon>
        </el-tooltip>
        <el-popover v-model:visible="uploadTool.model" width="auto" placement="top-end" :show-arrow="false"
                    trigger="click">
          <template #reference>
            <el-icon class="heard-icon">
              <svg-icon name="miyao"/>
            </el-icon>
          </template>
          <div class="search-bg" style="width: 400px;">
            <keyManagerUpload @uploadOperate="uploadOperate"/>
          </div>
        </el-popover>
        <el-popover v-model:visible="searchTool.model" width="auto" placement="top-end" :show-arrow="false"
                    trigger="click">
          <template #reference>
            <el-icon class="heard-icon view-table">
              <svg-icon name="search"/>
            </el-icon>
          </template>
          <div class="search-bg" style="width: 400px;">
            <keyManagerSearch @toolOperate="toolOperate"/>
          </div>
        </el-popover>


      </div>
      <keyManagerTable :tableData="taskContent" @tableOperate="tableOperate"/>
      <template v-if="keyUpdateVisible">
        <KeyManagerUpdate :data="checkRow.data" :visible="keyUpdateVisible" @update="getKeyList"
                          @close="keyUpdateVisible = false"/>
      </template>
    </div>
  </div>
</template>
<script setup>

import {reactive, ref, computed, watch} from "vue";
import keyManagerTable from "@/components/HomeViews/ControlViews/ControlView3/keyManagerTable.vue"
import keyManagerSearch from "@/components/HomeViews/ControlViews/ControlView3/keyManagerSearch.vue";
import {addKeyListApi, delKeyListApi, downloadTemplateApi} from '@/api/HomeViews/MaintenanceViews/SystemConfig';
import KeyManagerUpdate from "@/components/HomeViews/ControlViews/ControlView1/KeyManagerUpdate.vue"
import keyManagerUpload from "@/components/HomeViews/ControlViews/ControlView3/keyManagerUpload.vue"
import {useStore} from "vuex";
import {ElMessage} from "element-plus";

const store = useStore();

const uploadTool = reactive({
  model: false
})

const searchTool = reactive({
  model: false
})

//table
const taskContent = reactive({
  tableKey: 'keyManager',
  tableName: '安全参数',
  columns: [
    {
      prop: 'id',
      label: '记录标识'
    },
    {
      width: 160,
      prop: 'imsi',
      label: 'IMSI'
    },
    {
      prop: 'phoneNumber',
      label: '电话号码'
    },
    {
      prop: 'kiAes',
      label: 'KI密文',
    },
    {
      prop: 'opcAes',
      label: 'OPC密文'
    },
    {
      prop: 'details',
      label: '备注'
    },
    {
      prop: 'userName',
      label: '更新用户'
    },
    {
      prop: 'createTime',
      label: '更新时间'
    },
  ],
  page: {
    currentPage: 1,
    pageSize: 20,
    layout: 'total,prev,pager,next',
    total: 0
  },
  data: []
})

const uploadOperate = () => {
  //查询列表
  store.dispatch('getKeyList', taskContent.page);
}

//下载模板
const dayjs = require('dayjs')

function exportModel() {
  downloadTemplateApi({}).then(blob => {
    let b = new Blob([blob]);
    if (!blob) return;
    const url = window.URL.createObjectURL(b);
    const a = document.createElement('a');
    a.href = url;
    a.download = `${new dayjs().format('YYYY_MM_DD HH:mm:ss')}.xlsx`;
    document.body.appendChild(a);
    a.click();
    a.remove();
    window.URL.revokeObjectURL(url);
  }).catch(err => console.log(err));
}

//处理密文
function initCiphertext(str) {
  if (str.length > 4) {
    let firstTwo = str.slice(0, 2);
    let lastTwo = str.slice(-2);
    let middle = '*'.repeat(str.length - 4);
    str = `${firstTwo}${middle}${lastTwo}`;
  }
  return str
}

//查询密钥列表
watch(() => store.state.systemConfig.keyList, function (data) {
  //处理数据
  data = data.map(item => {
    item.kiAes = initCiphertext(item.kiAes);
    item.opcAes = initCiphertext(item.opcAes);
    return item;
  })
  taskContent.data = data;
}, {
  deep: true,
})

//查询密钥列表
function getKeyList() {
  store.dispatch('getKeyList', taskContent.page);
}

getKeyList();
let uploadFile = ref();

//上传密钥
function uploadModel(data) {
  const form = new FormData();
  form.append("file", data.file)

  addKeyListApi(form).then(res => {
    if (res.code != 200) {
      ElMessage.error(res.msg);
    } else {
      ElMessage.success("上传完成");
      //查询列表
      store.dispatch('getKeyList', taskContent.page);
    }
  }).catch(err => {
    ElMessage.error(err.msg);
  });
}


const handleTableData = (data) => {
  data = data || []
  data.forEach((item) => {
    item.taskTypeLabel = ATTACK_TYPE[item.taskTypeId]?.label
    item.svgName = ATTACK_TYPE[item.taskTypeId]?.svgName
    item.statusLabel = ATTACK_STATUS[item.status]
    item.taskTime = `${item.execTime || '--'}-${item.finishTime || '--'}`
    item.deleteFlag = item.deleteFlag === 0 ? '未删除' : '已删除'
    item.lonlat = `${item.slongitude},${item.slatitude}`
  })
  return data;
}


//筛选操作
let search = reactive({
  data: {}
})
const toolOperate = (data) => {
  search.data = data.data;
  taskContent.page = {...taskContent.page, ...data.data};
  //查询列表
  store.dispatch('getKeyList', taskContent.page);
}


//table操作
let checkRow = reactive({
  data: {}
})
//编辑框
let keyUpdateVisible = ref(false)
const tableOperate = (type, content) => {
  if (type == 'delete') {
    delKeyListApi({
      id: content.id
    }).then(res => {
      ElMessage.success("删除完成");
      //查询列表
      store.dispatch('getKeyList', taskContent.page);

    }).catch(err => {
      ElMessage.error(err.msg);
    });
  }
  if (type == 'update') {
    checkRow.data = content;
    keyUpdateVisible.value = true;
  }
}


</script>

<style lang="scss" scoped>
.key-manager {
  height: 100%;
  display: flex;
  flex-direction: column;


  .below-left {
    position: relative;
    height: 100%;

    // :deep(.table-bg) {
    //   .el-table {
    //     margin-top: 40px;
    //     border-top:unset;
    //   }
    // }

  }

  .key-manager-content {
    display: flex;
    flex-direction: column;

  }
}
</style>