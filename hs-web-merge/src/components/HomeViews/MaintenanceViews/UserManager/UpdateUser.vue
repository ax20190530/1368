<template>
  <el-dialog class="dialog-style" :title="`${props.form.userId ? '编辑用户' : '添加用户'}`" width="500" draggable
             @close="emits('close')" v-model="props.visible">
    <el-form :model="props.form" :rules="rulesAddUser" ref="formRef" style="margin-top:20px">
      <el-form-item label="账户:" label-width="120" prop="account">
        <el-input placeholder="请输入账户" v-model="form.account" :disabled="props.form.userId != ''" clearable/>
      </el-form-item>
      <el-form-item label="用户名:" label-width="120" prop="userName">
        <el-input placeholder="请输入用户名" v-model="form.userName" clearable/>
      </el-form-item>
      <el-form-item label="密码:" label-width="120" prop="password" v-if="!props.form.userId">
        <el-input placeholder="请输入密码" v-model="form.password" type="password" clearable/>
      </el-form-item>
      <el-form-item label="确认密码:" label-width="120" prop="confirmPassword" v-if="!props.form.userId">
        <el-input placeholder="请输入确认密码" v-model="form.confirmPassword" type="password" clearable/>
      </el-form-item>
      <el-form-item label="角色:" label-width="120" prop="roleId">
        <el-select v-model="form.roleId" placeholder="选择角色">
          <el-option v-for="item in store.state.userManager.roleTable.data" :label="item.name"
                     :value="item.id">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="详细信息:" label-width="120" prop="details">
        <el-input placeholder="请输入详细信息" v-model="form.details" clearable type="textarea"/>
      </el-form-item>

    </el-form>
    <div class="z-flex-end">
      <el-button class="cancel-btn" @click="emits('close')">取消</el-button>
      <el-button class="confirm-btn" type="primary" @click="confirm(formRef)">确认</el-button>
    </div>
  </el-dialog>
</template>
<script setup>

import {ref, computed, reactive, onMounted, onUnmounted} from 'vue';
import {useStore} from "vuex";
import {addUserApi, updateUserApi} from '@/api/HomeViews/MaintenanceViews/UserManager'
import {md5} from "js-md5"
import {ElMessage} from "element-plus";

const emits = defineEmits(['close'])
const props = defineProps(['visible', 'form']);
const store = useStore();
let form = computed(() => props.form);


function baseForm() {
  if (!store.state.userManager.roleTable.data.length) {
    store.dispatch('getRoleList');
  }
}

//初始化工作
baseForm();

//校验
let rule = {
  account: [
    {required: true, message: '请输入账户', trigger: ['blur', 'change']}
  ],
  userName: [
    {required: true, message: '请输入用户名', trigger: ['blur', 'change']}
  ]
}

let rule1 = {
  password: [
    {required: true, message: '请输入密码', trigger: ['blur', 'change']}
  ],
  confirmPassword: [
    {required: true, message: '请再次输入您的密码', trigger: ['blur', 'change']},
    {
      required: true, validator: (rule, value, callback) => {
        if (value != form.value.password) {
          callback(new Error('两次密码不一致'));
        }
        callback();
      }, trigger: ['blur', 'change']
    },
  ]
}
const rulesAddUser = props.form.userId ? reactive(rule) : reactive({
  ...rule, ...rule1
})


//form的ref
let formRef = ref();

//提交表单
function confirm(formRef) {

  formRef.validate((valid) => {
    if (valid) {
      if (props.form.userId) {
        updateUserApi(form.value).then(res => {
          if (res.code == 200) {
            store.dispatch('getUserList');
            emits('close')
            ElMessage.success("编辑用户成功");
          } else {
            ElMessage.error(res.msg);
          }

        }).catch(err => {
          ElMessage.error("编辑用户失败");
          console.log(err);
        })
      } else {
        form.value.password = md5(form.value.password);
        addUserApi(form.value).then(res => {
          if (res.code == 200) {
            store.dispatch('getUserList');
            emits('close')
            ElMessage.success("添加用户成功");
          } else {
            ElMessage.error(res.msg);
          }
        }).catch(err => {
          ElMessage.error("添加用户失败");
          console.log(err);
        })
      }
    }

  })
}

const keyDown = (e) => {
  if ((e.key === 'Enter' || e.keyCode === 13) && props.visible === true) confirm(formRef.value)
}

onMounted(() => {
  window.addEventListener("keydown", keyDown)
})

onUnmounted(() => {
  window.removeEventListener("keydown", keyDown)
})

</script>

<style lang="scss" scoped></style>
