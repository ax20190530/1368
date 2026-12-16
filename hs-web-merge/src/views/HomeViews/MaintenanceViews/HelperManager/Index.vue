<template>
  <div class="hepler-manager-container">
    <div class="hepler-manager-menu">
      <div class="view-heard">
        <DivTitle :titleName="'菜单'"/>
      </div>
      <div class="menu-list">
        <p v-for="(item, index) in menuList" :class="{ 'active': routerComputed.indexOf(item.value) > -1 }"
           @click="goRoute(item)">
          <el-icon class="menu-icon">
            <svg-icon :name="item.icon"/>
          </el-icon>
          {{ item.label }}
        </p>
      </div>
    </div>
    <div class="hepler-manager-table">
      <router-view/>
    </div>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {computed, watch} from 'vue';
import router from "@/router";
import store from "@/store";
import {useRouter} from 'vue-router';


//声明路由
const routerModel = useRouter();
let routerComputed = computed(function () {
  return routerModel.currentRoute.value.href
})

// watch(() => routerModel.currentRoute.value, (val) => {
//     console.log(val)
// })


//左侧菜单列表
let menuList = computed(() => store.state.systemConfig.menuList);

//菜单路由事件
function goRoute(item) {
  router.push(`/home/devops/helper/${item.value}`);
}


</script>

<style lang="scss" scoped>
@import url('@/assets/css/vars.css');

.hepler-manager-container {
  box-sizing: border-box;
  display: flex;
  width: 100%;
  height: 100%;
  color: #fff;

  .hepler-manager-menu {
    width: 180px;
    flex-flow: column;
    margin-right: 15px;
    position: relative;

    .view-heard {
      justify-content: start;
      background-color: var(--bgColor1);
    }

    .menu-list {
      list-style: none;
      padding: 10px 0;
      margin-top: 40px;


      .menu-icon {
        width: 100%;
        font-size: 60px;
        margin-top: 25px;
      }

      p {
        background-color: rgba(19, 45, 68, 0.7);
        width: 180px;
        height: 160px;
        // border: 1px solid #fff;
        cursor: pointer;
        font-size: 28px;
        font-weight: bold;
        text-align: center;
        margin: 0px;
        margin-bottom: 20px;

        &:hover {
          background-color: var(--bgColor2)
        }

        &.active {
          background-color: var(--bgColor2)
        }
      }
    }
  }

  .hepler-manager-table {
    flex: 1;
    background-color: #01172e;

  }
}
</style>