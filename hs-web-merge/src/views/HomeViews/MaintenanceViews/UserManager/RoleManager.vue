<template>
  <div class="role-manager">
    <div class="table-option">
      <div class="search-style">
        <el-input v-model="searchData" style="width:320px" @input="search"/>

        <div class="search-btn" type="danger">查询</div>
      </div>
      <p class="table-option-btn" @click="create">添加角色</p>
    </div>
    <RoleTable :tableData="roleTable" @tableOperate="tableOperate"/>
    <template v-if="addRoleVisible">
      <UpdateRole :form="formData" :visible="addRoleVisible" @close="addRoleVisible = false"/>
    </template>

  </div>
</template>
<script setup>

import RoleTable from "@/components/HomeViews/MaintenanceViews/UserManager/RoleTable.vue";
import UpdateRole from "@/components/HomeViews/MaintenanceViews/UserManager/UpdateRole.vue";
import {reactive, ref, computed, watch} from 'vue';
import {useStore} from "vuex";
import {delRoleApi} from '@/api/HomeViews/MaintenanceViews/UserManager'

const store = useStore();
let roleTable = reactive(JSON.parse(JSON.stringify(store.state.userManager.roleTable)));
watch(() => store.state.userManager.roleTable.data, function (val) {
  roleTable.data = val;
}, {
  deep: true
})

//查询role表格
store.dispatch('getRoleList');


//查询条件
let searchData = ref();

function search() {
  let table = JSON.parse(JSON.stringify(store.state.userManager.roleTable.data));
  table = table.filter(v => {
    return v.name.indexOf(searchData.value) > -1
  })
  roleTable.data = table;
}

//form表单
let form = {
  id: '',
  name: '',
  details: '',
  permissionIds: []
}
let formData = reactive(structuredClone(form));

//表格操作
function tableOperate(option, data) {
  switch (option) {
    case 'update':
      formData = reactive(data);
      addRoleVisible.value = true;
      break;
    case 'delete':
      const formD = new FormData();
      formD.append("id", data.id)
      delRoleApi(formD).then(res => {
        store.dispatch('getRoleList');
      }).catch(err => {
        throw err;
      })
      break;
  }
}

//添加角色开关
let addRoleVisible = ref(false);

function create() {
  formData = reactive(structuredClone(form));
  addRoleVisible.value = true;
}

</script>

<style lang="scss" scoped>
.role-manager {
  width: 100%;

  .table-option {
    display: flex;
    justify-content: space-between;
    margin-bottom: 15px;

    .table-option-btn {
      background-color: #015B8D;
      display: inline-block;
      text-align: center;
      height: 30px;
      width: 100px;
      line-height: 30px;
      margin: 0px;
      font-size: 16px;
      cursor: pointer;
    }
  }
}
</style>