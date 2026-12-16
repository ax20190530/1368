<template>
  <div class="system-data-manager">
    <DivTitle :titleName="'数据管理'"/>
    <div class="system-data-content">
      <ul class="data-content-box">
        <li style="display: flex;justify-content: space-between;flex-direction: row;">
          <h2>数据老化</h2>
          <el-switch :title="isUse ? '启动' : '禁用'" v-model="isUse" @change="startDataM()"/>
        </li>
        <el-text type="warning">每日凌晨1：00进行数据老化处理。</el-text>
        <div class="mask-bg">
          <div class="mask-div" v-if="!isUse"></div>
          <li>
            <p class="manager-content-line">
              <el-icon class="sanjiao">
                <svg-icon name="sanjiao"/>
              </el-icon>
              <span>报文数据保留时间：</span>
              <el-input-number v-model="dataManageTimeConfig.messageSaveTime" :step="1" :max="10000"/>
              <span> / 天</span>
            </p>
          </li>
          <li>
            <p class="manager-content-line">
              <el-icon class="sanjiao">
                <svg-icon name="sanjiao"/>
              </el-icon>
              <span>信令数据保留时间：</span>
              <el-input-number v-model="dataManageTimeConfig.signalSaveTime" :step="1" :max="10000"/>
              <span> / 天</span>
            </p>
          </li>
          <li>
            <p class="manager-content-line">
              <el-icon class="sanjiao">
                <svg-icon name="sanjiao"/>
              </el-icon>
              <span>攻击数据保留时间：</span>
              <el-input-number v-model="dataManageTimeConfig.attackSaveTime" :step="1" :max="10000"/>
              <span> / 天</span>
            </p>
          </li>
          <li>
            <p class="manager-content-line">
              <el-icon class="sanjiao">
                <svg-icon name="sanjiao"/>
              </el-icon>
              <span>日志数据保留时间：</span>
              <el-input-number v-model="dataManageTimeConfig.logSaveTime" :step="1" :min="0" :max="10000"/>
              <span> / 天</span>
            </p>
          </li>

          <li>
            <p class="manager-content-line">
              <el-popconfirm title="确认修改？" confirm-button-text="确认" cancel-button-text="取消" @confirm="set()">
                <template #reference>
                  <el-button type="primary">应用</el-button>
                </template>
              </el-popconfirm>
              <el-button type="info" @click="callback">恢复为默认</el-button>
            </p>
          </li>
        </div>
      </ul>

      <div class="data-content-box" style="width: 65%;">
        <div class="manager-content-title">
          <h2>数据备份</h2>
          <el-button type="primary" @click="createDataTaskFn">创建</el-button>
        </div>

        <el-table class="manager-content-table" :data="backupsTaskData">
          <el-table-column prop="name" label="任务名称">
          </el-table-column>
          <el-table-column prop="databaseName" label="数据类型">
            <template #default="scope">
              {{ types[scope.row.databaseName] }}
            </template>
          </el-table-column>
          <el-table-column prop="dateRange" label="数据区间" width="340">
            <template #default="scope">
              {{
                `${new dayjs(scope.row.taskBeginTime).format('YYYY-MM-DD HH:mm:ss') || ''}- ${new
                dayjs(scope.row.taskEndTime).format('YYYY-MM-DD HH:mm:ss') ||
                ''}`
              }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态">
            <template #default="scope">
              <span
                  :style="{ 'color': scope.row.status == 1 ? '#67c23a' : scope.row.status == 3 ? '#909399' : 'unset' }">{{
                  taskStatusList[scope.row.status - 1]
                }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="执行时间" width="180">

          </el-table-column>
          <el-table-column prop="tableOption" label="操作">
            <template #default="scope">
              <el-popconfirm title="确认删除任务？" v-if="scope.row.status == 2 || scope.row.status == 3"
                             confirm-button-text="确认" cancel-button-text="取消" @confirm="delTask(scope.row)">
                <template #reference>
                  <el-text style="cursor:pointer;margin-right: 10px" type="danger">删除</el-text>
                </template>
              </el-popconfirm>


              <el-text v-if="scope.row.status == 2 || scope.row.status == 3" style="cursor:pointer;margin-right: 10px"
                       @click="downloadTask(scope.row)" type="primary">下载
              </el-text>


              <el-popconfirm title="确认开启任务？" v-if="scope.row.status == 3" confirm-button-text="确认"
                             cancel-button-text="取消" @confirm="startTask(scope.row)">
                <template #reference>
                  <el-text style="cursor:pointer;margin-right: 10px" type="primary">开启任务</el-text>
                </template>
              </el-popconfirm>
              <el-popconfirm title="确认停止任务？" v-if="scope.row.status == 1" confirm-button-text="确认"
                             cancel-button-text="取消" @confirm="stopTask(scope.row)">
                <template #reference>
                  <el-text style="cursor:pointer;margin-right: 10px" type="info">停止任务</el-text>
                </template>
              </el-popconfirm>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination style="margin:0 auto" hide-on-single-page v-model:current-page="backupsTaskNav.pageNum"
                       v-model:page-size="backupsTaskNav.pageSize" :layout="backupsTaskNav.layout"
                       :total="backupsTaskNav.total"
                       @current-change="currentChange"/>

        <CreateDataTask :visible="dataTaskVisible" @sendMessage="sendMessage" @close="dataTaskVisible = false"/>
      </div>
    </div>
  </div>
</template>
<script setup>
import {reactive, ref, computed, onUnmounted, onMounted, watch} from "vue";
import {useStore} from "vuex";
import DivTitle from "@/components/DivTitle.vue";
import {ElMessage} from "element-plus";
import {
  setDataManageTimeConfigApi,
  startBackupTaskApi,
  callOffBackupTaskApi,
  delBackupTaskApi,
  downloadBackupTaskApi
} from '@/api/HomeViews/MaintenanceViews/SystemConfig';
import CreateDataTask from "@/components/HomeViews/MaintenanceViews/SystemConfig/CreateDataTask.vue"

const store = useStore();
const dayjs = require('dayjs')

//查询配置
store.dispatch('getDataManageTimeConfig');
let dataManageTimeConfig = computed(() => store.state.systemConfig.dataManageTimeConfig);

const backupsTaskStatus = computed(() => store.state.systemConfig.backupsTaskStatus);
watch(backupsTaskStatus, (value) => {
  sendMessage()
})

let defaultConf = {
  messageSaveTime: 30,
  signalSaveTime: 7,
  attackSaveTime: 30,
  logSaveTime: 30,
}

let taskStatusList = reactive(['执行中', '执行完成', '已取消'])

function callback() {
  store.commit('setDataManageTimeConfig', {...defaultConf, ...{isUse: store.state.systemConfig.dataManageTimeConfig.isUse}});
}

let isUse = computed(() => store.state.systemConfig.dataManageTimeConfig.isUse == 1);

//启用配置
function startDataM() {
  setDataManageTimeConfigApi({
    ...dataManageTimeConfig.value,
    ...{isUse: isUse.value ? 0 : 1}
  }).then(res => {
    ElMessage.success('修改成功')
    store.dispatch('getDataManageTimeConfig');
  }).catch(err => {
    ElMessage.error('修改失败')
  })
}

//修改配置
function set() {
  setDataManageTimeConfigApi({
    ...dataManageTimeConfig.value
  }).then(res => {
    ElMessage.success('修改成功')
    store.dispatch('getDataManageTimeConfig');
  }).catch(err => {
    ElMessage.error('修改失败')
  })
}


//数据类型
let types = reactive({
  bgan: '态势数据',
  bgan_attack: '任务数据',
  sys_user: '日志',
})

//下载备份任务
function downloadTask(data) {
  downloadBackupTaskApi({
    id: data.id
  }).then((blob) => {
    if (!blob) return;
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `${new dayjs().format('YYYY_MM_DD HH:mm:ss')}.zip`;
    document.body.appendChild(a);
    a.click();
    a.remove();
    window.URL.revokeObjectURL(url);
    ElMessage.success("备份任务数据下载成功")
  }).catch((e) => {
    console.log(e)
    ElMessage.error("备份任务数据下载异常")
  })
}


//启动备份任务
function startTask(data) {
  startBackupTaskApi({
    id: data.id
  }).then(res => {
    store.dispatch('getBackupsTaskList', store.state.systemConfig.backupsTaskNav);
    ElMessage.success('任务启用成功')
  }).catch(err => {
    ElMessage.error('任务启用失败')
  })
}

//停止备份任务
function stopTask(data) {
  callOffBackupTaskApi({
    id: data.id
  }).then(res => {
    store.dispatch('getBackupsTaskList', store.state.systemConfig.backupsTaskNav);
    ElMessage.success('任务停止成功')
  }).catch(err => {
    ElMessage.error('任务停止失败')
  })
}

//删除备份任务
function delTask(data) {
  delBackupTaskApi({
    id: data.id
  }).then(res => {
    store.dispatch('getBackupsTaskList', store.state.systemConfig.backupsTaskNav);
    ElMessage.success('任务停止成功')
  }).catch(err => {
    ElMessage.error('任务停止失败')
  })
}


//数据备份列表
let backupsTaskData = computed(() => {
  return store.state.systemConfig.backupsTaskData;
});

let backupsTaskNav = computed(() => {
  return store.state.systemConfig.backupsTaskNav;
});

store.dispatch('getBackupsTaskList', store.state.systemConfig.backupsTaskNav);

function currentChange() {
  store.dispatch('getBackupsTaskList', store.state.systemConfig.backupsTaskNav);
}

//创建数据备份
let dataTaskVisible = ref(false);

function createDataTaskFn() {
  dataTaskVisible.value = true;
}

function sendMessage() {
  store.dispatch('getBackupsTaskList', store.state.systemConfig.backupsTaskNav);
  // dataTaskVisible.value = false;
}


</script>

<style lang="scss" scoped>
.system-data-manager {
  width: 100%;
  height: 100%;
  background-color: #01172e;
  display: flex;
  flex-direction: column;

  h2 {
    margin: 0px;
  }

  .system-data-content {
    height: calc(100% - 80px);
    flex: 1;
    margin: 20px;
    display: flex;

    .data-content-box {
      list-style: none;
      margin: 0px;
      padding: 0px;
      font-size: 16px;
      width: 35%;
      padding: 20px;
      box-sizing: border-box;
      background-color: #0b4b8f;

      .mask-bg {
        position: relative;
        padding: 20px;

        .mask-div {
          position: absolute;
          width: 100%;
          // top: -20px;
          left: 0px;
          height: 100%;
          background-color: rgba(0, 0, 0, 0.5);
          z-index: 22;
        }
      }

      .manager-content-title {
        display: flex;
        justify-content: space-between;
      }

      .manager-content-table {
        height: calc(100% - 100px);
        margin-top: 20px;
      }

      &:nth-child(1) {
        margin-right: 20px;
      }

      li {
        display: flex;
        // align-items: center;
        flex-direction: column;

        .manager-content-line {
          display: flex;
          align-items: center;
        }

        .el-input-number {
          width: 120px;
          margin-left: 15px;
          margin-right: 5px;
        }
      }

      .sanjiao {
        font-size: 18px;
        margin-right: 15px;
      }

      .shijian {
        font-size: 18px;
        margin-right: 5px;
      }

      // .el-icon {
      //   font-size: 24px;
      // }
    }
  }
}
</style>