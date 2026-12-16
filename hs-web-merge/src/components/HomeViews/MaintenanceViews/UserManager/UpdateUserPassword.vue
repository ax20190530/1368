<template>
  <el-dialog class="dialog-style" title="重置密码" width="500" draggable @close="emits('close')"
             v-model="props.visible">
    <el-form :model="props.form" :rules="rules" ref="formRef" style="margin-top:20px">
      <el-form-item label="密码:" label-width="120" prop="password">
        <el-input placeholder="请输入密码" v-model="form.password" type="password" clearable/>
      </el-form-item>
      <el-form-item label="确认密码:" label-width="120" prop="confirmPassword">
        <el-input placeholder="请输入确认密码" v-model="form.confirmPassword" type="password" clearable/>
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
import {updateUserPasswordApi} from '@/api/HomeViews/MaintenanceViews/UserManager'
import {md5} from "js-md5"

const emits = defineEmits(['close'])
const props = defineProps(['visible', 'form']);
const store = useStore();
let form = computed(() => props.form);


//校验
let rules = {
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


//form的ref
let formRef = ref();

//提交表单
function confirm(formRef) {
  formRef.validate((valid) => {
    if (valid) {
      form.value.password = md5(form.value.password);
      updateUserPasswordApi({
        ...form.value, ...{
          adminId: sessionStorage.getItem('SYSTEM_WORK_POINTER')
        }
      }).then(res => {
        store.dispatch('getUserList');
        emits('close')
      }).catch(err => {
        console.log(err);
      })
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
