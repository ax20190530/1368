<template>
  <div class="user-manager">
    <div class="table-option">
      <div class="search-style">
        <el-input v-model="searchData" style="width:320px" @input="search"/>

        <div class="search-btn" type="danger">查询</div>
      </div>
      <p class="table-option-btn" @click="create">添加用户</p>
    </div>
    <UserTable :tableData="userTable" @tableOperate="tableOperate"/>
    <template v-if="addUserVisible">
      <UpdateUser :form="formData" :visible="addUserVisible" @close="addUserVisible = false"/>
    </template>
    <template v-if="addUserPasswordVisible">
      <UpdateUserPassword :form="updatePasswordFormData" :visible="addUserPasswordVisible"
                          @close="addUserPasswordVisible = false"/>
    </template>
  </div>
</template>
<script setup>
import UserTable from "@/components/HomeViews/MaintenanceViews/UserManager/UserTable.vue";
import UpdateUser from "@/components/HomeViews/MaintenanceViews/UserManager/UpdateUser.vue";
import UpdateUserPassword from "@/components/HomeViews/MaintenanceViews/UserManager/UpdateUserPassword.vue";
import {reactive, ref, watch} from 'vue';
import {useStore} from "vuex";
import {delUserApi} from '@/api/HomeViews/MaintenanceViews/UserManager'

const store = useStore();
let userTable = reactive(JSON.parse(JSON.stringify(store.state.userManager.userTable)));
watch(() => store.state.userManager.userTable.data, function (val) {
  userTable.data = val;
}, {
  deep: true
})

//查询role表格
store.dispatch('getUserList');

//查询条件
let searchData = ref();

function search() {
  let table = JSON.parse(JSON.stringify(store.state.userManager.userTable.data));
  table = table.filter(v => {
    return v.userName.indexOf(searchData.value) > -1 || v.account.indexOf(searchData.value) > -1;
  })
  userTable.data = table;
}


//form表单
let form = {
  account: '',
  details: '',
  password: '',
  confirmPassword: '',
  roleId: '',
  userId: '',
  userName: ''
}
let formData = reactive(structuredClone(form));

//表格操作
function tableOperate(option, data) {
  let formD = new FormData();
  switch (option) {
    case 'update':
      addUserVisible.value = true;
      formData = reactive(data);
      break;
    case 'delete':

      formD.append("id", data.userId)
      delUserApi(formD).then(res => {
        store.dispatch('getUserList');
      }).catch(err => {
        throw err;
      })
      break;
    case 'updatePassword':
      updatePasswordFormData = reactive(structuredClone({
        ...updatePasswordForm, ...{
          userId: data.userId
        }
      }));
      addUserPasswordVisible.value = true;
      break;
  }
}

//添加用户开关
let addUserVisible = ref(false);

function create() {
  addUserVisible.value = true;
  formData = reactive(structuredClone(form));
}

let updatePasswordForm = {
  password: '',
  confirmPassword: '',
}
let updatePasswordFormData = reactive(structuredClone(updatePasswordForm));
//重置密码开关
let addUserPasswordVisible = ref(false);

</script>

<style lang="scss" scoped>
.user-manager {
  flex: 1;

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