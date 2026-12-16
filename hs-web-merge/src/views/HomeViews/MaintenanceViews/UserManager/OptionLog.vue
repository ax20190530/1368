<template>
  <div class="log-manager">
    <el-tabs v-model="logModel" type="border-card" class="log-manager-content">
      <el-tab-pane name="user" label="操作日志">
        <userLog :tableData="store.state.userManager.userLogTable" @tableOperate="userLogOperate"/>
      </el-tab-pane>
      <el-tab-pane name="system" label="系统日志">
        <systemLog :tableData="store.state.userManager.systemLogTable" @tableOperate="systemLogOperate"/>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script setup>
import userLog from '@/components/HomeViews/MaintenanceViews/UserManager/userLogTable.vue'
import systemLog from '@/components/HomeViews/MaintenanceViews/UserManager/systemLogTable.vue'
import {ref, computed} from 'vue';
import {useStore} from "vuex";
import {exportLogApi} from '@/api/HomeViews/MaintenanceViews/UserManager'


const store = useStore();
//查询枚举条件
store.dispatch('getlogEnum');

//tabs切换
let logModel = ref('user');
//表格数据


//表格操作
function userLogOperate(index, row) {
  if (index == 'export') {
    exportLogApi(row).then(res => {
    }).catch(err => console.log(err));
  }

}

function systemLogOperate(index, row) {
  if (index == 'export') {
    exportLogApi(row).then(res => {
    }).catch(err => console.log(err));
  }
}
</script>

<style lang="scss" scoped>
.log-manager {
  height: 100%;
  display: flex;
}
</style>