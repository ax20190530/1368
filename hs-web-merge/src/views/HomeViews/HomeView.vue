<template>
  <div class="home-heard">
    <div class="heard-title">
      <span>BGAN信号收发一体化系统</span>
    </div>
    <div class="system-state" style="padding: 0px 10px" v-if="trainingMode != null" :class="{ state1: !trainingMode }">
      {{ trainingMode ? "训练模式" : "实战模式" }}
      <!-- (<span
        style="font-size: 16px;">{{ workingModeList[basicConfig.workingMode]?.code }}</span>) -->
      <el-select v-model="topTypeValue" placeholder="Select" class="topTypeStyle" @change="selectChange">
        <el-option v-for="item in options" :key="item.code" :label="item.code" :value="item.value" />
      </el-select>
    </div>
    <el-menu class="home-heard-menu" ref="menu" @select="changeMenu" :default-active="menuData.activeIndex"
      close-on-click-outside unique-opened menu-trigger="click" mode="horizontal" :show-timeout="2000" v-elHidden="{
        class: ['home-heard-menu', 'menu-popper', 'menu-mask'],
        cb: hideEl,
      }" @open="setIndex">
      <el-menu-item index="/home/posture/situational" popper-class="menu-popper" :popper-offset="10"
        style="margin-top: 15px">
        <template #title>态势感知</template>
      </el-menu-item>
      <el-menu-item index="/home/action/makeLaunch" popper-class="menu-popper" class="heard-bg-margin"
        :popper-offset="10" v-if="workingModeList[basicConfig.workingMode]?.code == 'Ⅰ型'" style="margin-top: 15px">
        <template #title>行动控制</template>
      </el-menu-item>
      <el-sub-menu index="2" popper-class="menu-popper" class="heard-bg-padding" :popper-offset="10"
        style="margin-top: 15px" v-else>
        <template #title>行动控制</template>
        <DivCorner />
        <div class="trans-box"></div>
        <el-menu-item index="/home/action/makeLaunch">生成发射</el-menu-item>
        <el-menu-item index="/home/action/reconnoitre">侦察行动</el-menu-item>
        <el-menu-item index="/home/action/strictControl">严控管理</el-menu-item>
        <el-menu-item index="/home/action/train">任务评估</el-menu-item>
        <el-menu-item index="/home/action/keyManager">安全参数</el-menu-item>
      </el-sub-menu>

      <el-sub-menu index="3" popper-class="menu-popper" :popper-offset="10" style="margin-top: 15px">
        <template #title>综合阅览</template>
        <DivCorner />
        <div class="trans-box"></div>
        <el-menu-item index="/home/message/historySignalling">信令阅览</el-menu-item>
        <el-menu-item index="/home/message/historyMessage">报文阅览</el-menu-item>
        <el-menu-item index="/home/message/targetManager">目标阅览</el-menu-item>
        <template v-if="workingModeList[basicConfig.workingMode]?.code == 'Ⅰ型'">
          <el-menu-item index="/home/action/strictControl">严控管理</el-menu-item>
          <el-menu-item index="/home/action/train">任务评估</el-menu-item>
          <el-menu-item index="/home/action/keyManager">安全参数</el-menu-item>
        </template>
      </el-sub-menu>
      <el-sub-menu index="4" popper-class="menu-popper" :popper-offset="10" style="margin-top: 15px">
        <template #title>运控运维</template>
        <DivCorner />
        <div class="trans-box"></div>
        <el-menu-item index="/home/devops/device/config">设备管理</el-menu-item>
        <el-menu-item index="/home/devops/user/userManager">系统管理</el-menu-item>
        <el-menu-item index="/home/action/signalChart">频谱分析</el-menu-item>
        <el-menu-item index="/home/devops/helper/deviceCompose">帮助</el-menu-item>
      </el-sub-menu>
    </el-menu>
    <div class="menu-mask" v-show="showMenuMask"></div>
  </div>
  <TopBar />
  <div class="home-heard-user">
    <div class="home-heard-ref">
      <el-icon class="yonghutouxiang">
        <svg-icon name="yonghutouxiang" />
      </el-icon>
      <div class="heard-ref-text">{{ userDetail && userDetail.userName }}</div>

      <div class="heard-user-content">
        <span class="user-content">
          <span @click="logout">退出</span>
          <el-icon class="tuichu" style="margin-right: 5px; float: left; font-size: 17px">
            <svg-icon name="tuichu" />
          </el-icon>
        </span>
      </div>
    </div>
  </div>
  <div class="home-main">
    <router-view />
  </div>
</template>
<script setup>
import { computed, onMounted, reactive, ref, watch, nextTick } from "vue";
import router from "@/router";
import DivCorner from "@/components/DivCorner.vue";
import TopBar from "@/components/HomeViews/TopBar.vue";
import { useStore } from "vuex";
import {
  setTrainingModeApi,
  updateBasicConfigApi,
} from "@/api/HomeViews/MaintenanceViews/SystemConfig";
import { ElMessage } from "element-plus";

const store = useStore();
let userDetail = computed(() => store.state.userDetail);
store.dispatch("getBasicConfig");
let workingModeList = computed(() => store.state.systemConfig.workingModeList);
let basicConfig = computed(() => store.state.systemConfig.basicConfig);

//训练模式
let trainingMode = computed(() => store.state.systemConfig.trainingMode);
//查询训练模式
store.dispatch("getTrainingMode");

const options = ref([
  {
    code: "Ⅰ型",
    label: "返向链路信号生成模式",
    value: 1,
  },
  {
    code: "Ⅱ型",
    label: "系统信号生成模式",
    value: 2,
  },
  {
    code: "Ⅲ型",
    label: "终端信号生成模式",
    value: 3,
  },
]);

const topTypeValue = ref("Ⅰ型");

watch(
  basicConfig,
  (val) => {
    topTypeValue.value = workingModeList.value[val.workingMode]?.code;
  },
  { immediate: true, deep: true }
);

const selectChange = async (val) => {
  updateBasicConfigApi({
    workingMode: val,
  })
    .then((res) => {
      if (res.code != 200) {
        ElMessage.error(res.msg);
        return;
      }
      store.dispatch("getBasicConfig");
      ElMessage.success("应用成功");
      nextTick(() => {
        router.go(0);
      });
    })
    .catch((err) => {
      ElMessage.error(err);
    });
};

const menu = ref(null);

const menuData = reactive({
  activeIndex: "",
});

//配合指令关闭menu
function hideEl() {
  if (menuIndex > 0) {
    menu.value.close(String(menuIndex));
    menuIndex = 0;
  }
}

let menuIndex = 0;

//菜单遮罩，用于解决用户快速拖入菜单时，菜单为渲染完毕导致的关闭
function setIndex(index) {
  showMenuMask.value = true;
  setTimeout(function () {
    showMenuMask.value = false;
  }, 200);
  menuIndex = index;
}

const changeMenu = (index) => {
  if (
    index === "/home/action/makeLaunch" ||
    index === "/home/action/reconnoitre"
  ) {
    store.commit("setTaskId", "");
    store.commit("setPageView", "main");
  }
  if (menuData.activeIndex === index) return;
  menuData.activeIndex = index;
  router.push(index);
};

let showMenuMask = ref(false);

//用户退出
function logout() {
  sessionStorage.clear();
  router.push(`/login`);
}

onMounted(() => {
  menuData.activeIndex = sessionStorage.getItem("HOME_ACTIVE_MENU") || "";
  store.dispatch('getUser', {
    id: sessionStorage.getItem("SYSTEM_WORK_POINTER")
  })
});
</script>
<style scoped>
.topTypeStyle {
  width: 75px;
}

.home-heard-user {
  position: absolute;
  z-index: 99;
  float: right;
  margin-left: 20px;
  margin-top: 8px;
  color: #00f7ff;

  .heard-user-content {
    display: flex;
    justify-content: center;

    .user-content {
      text-align: center;
      margin: 0px;
      cursor: pointer;
      flex: 1;
      line-height: 18px;
      margin-left: 6px;
    }
  }

  .home-heard-ref {
    display: flex;
    height: 24px;

    .heard-ref-text {
      margin-right: 10px;
      line-height: 18px;
      font-size: 16px;
      padding-right: 13px;
      border-right: 2px solid #ccc;
      height: 18px;
      margin-left: 6px;
    }

    .yonghutouxiang {
      float: left;
      font-size: 18px;
      cursor: pointer;
    }
  }
}

.home-heard {
  height: 64px;
  width: 100%;
  background-image: url("@/assets/images/top2.png");
  background-repeat: no-repeat;
  background-position: bottom;
  background-size: cover;
  position: relative;
  user-select: none !important;

  .heard-title {
    position: absolute;
    top: 0;
    width: 100%;
    height: 90px;
    background: url("@/assets/images/top1.png") center no-repeat;
    background-position-y: top;
    text-align: center;
    line-height: 5.5rem;
    color: #ffffff;
    text-shadow: 0 0 5px #ffffff;
    font-size: 2.8rem;
    float: left;
    z-index: 1;
  }

  .system-state {
    display: flex;
    position: absolute;
    top: 68px;
    left: calc(50% - 80px);
    width: 150px;
    height: 30px;
    text-align: center;
    line-height: 30px;
    background-color: #07fbe7;
    z-index: 2;
    color: #1b2124;
    font-weight: bold;
    font-size: 18px;
    box-shadow: 0 0 15px #07fbe7;
    border-radius: 2px;

    &.state1 {
      background-color: #d9d94a;
      box-shadow: 0 0 15px #d9d94a;
    }

    :deep(.el-select__wrapper) {
      box-shadow: none;
    }

    :deep(.el-select__placeholder) {
      color: #333;
    }
  }

  .home-heard-menu {
    height: 68px;
    background: transparent;
    border-bottom: transparent;
    justify-content: center;
    z-index: 9;

    .heard-bg-padding {
      padding-right: 680px;
    }

    .heard-bg-margin {
      margin-right: 680px;
    }
  }

  .menu-mask {
    width: 100%;
    height: 300px;
    background-color: rgba(0, 0, 0, 0);
    z-index: 100;
    position: absolute;
  }

  :deep(.el-sub-menu__icon-arrow) {
    display: none;
  }

  :deep(.el-sub-menu__title) {
    background: transparent;
    padding: 0 50px;
    font-size: var(--home-heard-menu-font-size);
    font-weight: 600;
    color: #ffffff;
    border-bottom: 6px solid transparent;
  }

  .el-menu-item {
    background: transparent;
    padding: 0 50px;
    font-size: var(--home-heard-menu-font-size);
    font-weight: 600;
    color: #ffffff !important;
    border-bottom: 6px solid transparent;
    height: 53px !important;
  }

  :deep(.el-menu-item.is-active) {
    text-shadow: 0 0 5px #ffffff;
    border-bottom: 6px solid #00f7ff;
    border-radius: 0 0 6px 6px;
    background: linear-gradient(to bottom, #061625, #037c8d);
  }

  :deep(.el-sub-menu.is-active .el-sub-menu__title) {
    text-shadow: 0 0 5px #ffffff;
    border-bottom: 6px solid #00f7ff;
    border-radius: 0 0 6px 6px;
    background: linear-gradient(to bottom, #061625, #037c8d);
  }
}

.home-main {
  height: calc(100% - 64px);
  box-sizing: border-box;
  padding: 4rem 1.5rem 1.5rem 1.5rem;
  color: #ffffff;
}
</style>
