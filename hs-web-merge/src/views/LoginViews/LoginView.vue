<template>
  <div class="login-bg">
    <div class="login-box">
      <DivCorner/>
      <div class="box-heard">
        <span>BGAN信号系统</span>
      </div>
      <el-form ref="formLoginRef" :model="formLogin" :rules="rulesLogin">
        <el-form-item prop="account">
          <el-input v-model="formLogin.account" ref="formAccount" placeholder="请输入账号"></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="formLogin.password" type="password" show-password placeholder="请输入密码"></el-input>
        </el-form-item>
      </el-form>
      <div class="box-footer">
        <div class="checkbox">
          <!--          <el-checkbox v-model="clock.check">记住密码</el-checkbox>-->
        </div>
      </div>
      <el-button class="login-btn" type="primary" @click="toLogin(formLoginRef)" :loading="loading">登录</el-button>
    </div>
  </div>
</template>
<script setup>

import router from "@/router";
import {md5} from "js-md5"
import {onMounted, onUnmounted, reactive, ref} from "vue";
import {deepClone, stringToJson} from "@/utils/commonUtil"
import {rulesLogin} from "@/utils/formRuleUtil";
import {login} from "@/api/LoginViews/LoginViews";
import DivCorner from "@/components/DivCorner.vue";
import {ElMessage} from "element-plus";
import {useStore} from "vuex";

const store = useStore();

const formLoginRef = ref()

const formLogin = reactive({
  account: '',
  password: ''
})

//账号输入框
let formAccount = ref();
const loading = ref(false)

const clock = reactive({
  check: false,
  initValue: false
})

const toLogin = (formRef) => {
  if (!formRef) return;
  formRef.validate((valid) => {
    if (valid) {
      if (loading.value === true) return;
      loading.value = true
      let form = deepClone(formLogin)
      form.password = clock.initValue ? form.password : md5(form.password)
      login(form).then((res) => {
        if (res.code !== 200) {
          ElMessage.error(res.msg)
          return;
        }
        if (clock.check) localStorage.setItem(process.env.VUE_APP_LOGIN_FORM, JSON.stringify(form))
        else localStorage.removeItem(process.env.VUE_APP_LOGIN_FORM)
        sessionStorage.setItem("SYSTEM_POINTER", res.data.roleId);
        sessionStorage.setItem("SYSTEM_WORK_POINTER", res.data.userId);
        let token = res.token
        sessionStorage.setItem('USER_TOKEN', token)
        router.push('/loading')
        ElMessage.success("登录成功")
      }).catch((e) => {
        console.log(e)
        ElMessage.error("登录异常")
      }).finally(() => {
        loading.value = false
      })
    }
  })
}

const initView = () => {
  const logins = localStorage.getItem(process.env.VUE_APP_LOGIN_FORM_LIST)
  if (logins) {
    const list = stringToJson(logins)
    const login = list[0]
    formLogin.account = login?.account
    formLogin.password = login?.password
    clock.check = true
    clock.initValue = true
  }
}

const keyDown = (e) => {
  if (e.key === 'Enter' || e.keyCode === 13) toLogin(formLoginRef.value)
}

onMounted(() => {
  initView()
  formAccount.value.focus();
  window.addEventListener("keydown", keyDown)
})

onUnmounted(() => {
  window.removeEventListener("keydown", keyDown)
})
</script>
<style lang="scss" scoped>
.login-bg {
  height: 100vh;
  width: 100vw;

  .login-box {
    position: relative;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    width: 450px;
    padding: 40px;
    background: var(--login-box-bg);
    text-align: center;
    border: var(--login-box-border);
    box-sizing: border-box;

    .box-heard {
      font-size: var(--login-box-heard-font-size);
      color: var(--login-box-color);
      margin-bottom: 2.2rem;
    }

    .box-footer {
      color: var(--login-box-color);
      display: flex;
      align-items: center;

      .checkbox {
        display: flex;
        align-items: center;
      }
    }

    .login-btn {
      width: 100%;
      //border-radius: 0;
      //background: #47EBEA;
    }
  }
}
</style>