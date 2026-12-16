<template>
  <div class="system-config-container">
    <ul class="system-config-tabs">
      <li v-for="(item, key)  in nav" :key="key" @click="toRoute(item)" :class="{ 'active': item.choose }">
        {{ item.label }}
      </li>
    </ul>
    <div class="system-config-content">
      <router-view/>
    </div>
  </div>
</template>
<script setup>
import {reactive, onMounted, computed} from 'vue';
import router from "@/router";


let nav = reactive([{
  label: '参数配置',
  route: '/home/devops/device/config',
  choose: false
}, {
  label: '设备监控',
  route: '/home/devops/device/monitor',
  choose: false
}, {
  label: '调试',
  route: '/home/devops/device/test',
  choose: false
}, {
  label: '数据管理',
  route: '/home/devops/helper/dataManager',
  choose: false
}])

//进入子页面
function toRoute(item) {
  nav.forEach(n => n.choose = false);
  item.choose = true;
  router.push(item.route);
}

onMounted(function () {
  nav.forEach(n => {
    if (n.route == window.location.pathname) {
      n.choose = true;
    }
  })
})


</script>

<style lang="scss" scoped>
.system-config-container {
  height: 100%;
  display: flex;
  flex-direction: column;

  .system-config-tabs {
    height: 40px;
    line-height: 40px;
    display: flex;
    list-style: none;
    margin: 0px;
    padding: 0px;
    margin-bottom: 20px;

    li {
      width: 160px;
      height: 40px;
      text-align: center;
      background-color: #0a243e;
      cursor: pointer;
      font-size: 20px;
      font-weight: bold;

      &:hover {
        background-color: #0b4b8f;
      }

      &.active {
        background-color: #0b4b8f;
      }
    }
  }

  .system-config-content {
    height: calc(100% - 60px);
    display: flex;
  }
}
</style>