<template>
  <div class="loading">
    <div id="nest3"></div>
    <p>loading</p>
  </div>
</template>
<script setup>
import router from "@/router";
import {useStore} from "vuex";
import {ElMessage} from "element-plus";
import {onMounted} from "vue";

const store = useStore();

const initPage = async () => {
  try {
    await store.dispatch('getUser', {
      id: sessionStorage.getItem("SYSTEM_WORK_POINTER")
    })
    await store.dispatch('getUserPermission', {
      id: sessionStorage.getItem("SYSTEM_POINTER")
    })
    await store.dispatch('getPermissionRoute');
    await
        setTimeout(function () {
          if (store.state.userManager.permissionRoute) {
            let route = store.state.userManager.permissionRoute.filter(v => v.split('/').length > 3);
            if (route.length) {
              router.push(sessionStorage.getItem("HOME_ACTIVE_MENU") || route[0]);
            } else {
              ElMessage.error("当前用户没有任何权限,请联系系统管理员")
            }
          }

        }, 500)
  } catch (e) {
    setTimeout(function () {
      initPage()
    }, 1000)
  }
}

onMounted(() => {
  initPage()
})

</script>
<style lang="scss" scoped>
.loading {
  color: #fff;
  font-size: 50px;
  display: flex;
  justify-content: center;
  align-items: center;
  flex-direction: column;
  flex: 1;
  position: absolute;
  top: calc(50% - 200px);
  left: calc(50% - 150px);

  p {
    font-size: 38px;
    margin: 30px 0px 0px -19px;
    color: rgb(2, 175, 181, 0.25);
  }
}
</style>