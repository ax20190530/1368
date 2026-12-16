<template>
  <div class="view-upper" :class="mapData.fullView ? 'full-screen' : ''">
    <div class="view-heard">
      <el-icon class="heard-icon view-table" @click="mapData.fullView = !mapData.fullView">
        <svg-icon name="full-screen"/>
      </el-icon>
    </div>
    <SituationMap :mapData="mapData"/>
  </div>
  <div class="view-below">
    <el-tabs v-model="situationalPage.name" type="border-card" @tab-click="tabClick">
      <el-tab-pane label="控守通道" name="ControlChannel"/>
      <el-tab-pane label="实时信令" name="RealTimeSignaling"/>
      <el-tab-pane label="实时报文" name="RealTimeMessage"/>
      <el-tab-pane label="统计信息" name="StatisticInfo"/>
      <el-tab-pane label="目标态势" name="TargetSituation"/>
    </el-tabs>
    <div style="height: calc(100% - 40px);">
      <KeepAlive>
        <component :is="situationalPage.component"/>
      </KeepAlive>
    </div>
  </div>
</template>
<script setup>
import SvgIcon from "@/components/SvgIcon/index.vue";
import SituationMap from "@/components/HomeViews/SituationalViews/SituationMap.vue";
import {onMounted, reactive, shallowRef} from "vue";
import ControlChannel from "@/components/HomeViews/SituationalViews/ControlChannel.vue";
import RealTimeSignaling from "@/components/HomeViews/SituationalViews/RealTimeSignaling.vue";
import RealTimeMessage from "@/components/HomeViews/SituationalViews/RealTimeMessage.vue";
import StatisticInfo from "@/components/HomeViews/SituationalViews/StatisticInfo1.vue";
import TargetSituation from "@/components/HomeViews/SituationalViews/TargetSituation.vue";

import {useStore} from "vuex";
const store = useStore();

const mapData = reactive({
  mapName: '态势地图',
  satelliteLocation: [],
  channelData: [],
  infoData: [],
  targetData: []
})

//查询控守模式
store.dispatch('getSpotBeamControlMode');

const situationalPage = reactive({
  name: '',
  component: null
})
const tabClick = (tab) => {
  const {paneName} = tab || {}
  if (!paneName) return
  situationalPage.name = paneName
  sessionStorage.setItem("TAB_PANE_NAME", paneName)
  switch (paneName) {
    case "ControlChannel":
      situationalPage.component = shallowRef(ControlChannel)
      break;
    case "RealTimeSignaling":
      situationalPage.component = shallowRef(RealTimeSignaling)
      break;
    case "RealTimeMessage":
      situationalPage.component = shallowRef(RealTimeMessage)
      break;
    case "StatisticInfo":
      situationalPage.component = shallowRef(StatisticInfo)
      break;
    case "TargetSituation":
      situationalPage.component = shallowRef(TargetSituation)
      break;
  }
}

const initTabComponent = () => {
  const paneName = sessionStorage.getItem("TAB_PANE_NAME") || 'ControlChannel'
  tabClick({paneName})
}

onMounted(() => {
  initTabComponent()
})
</script>
<style lang="scss" scoped>
.view-upper {
  height: calc(50% - 10px);
  width: 100%;
  margin-bottom: 10px;
  position: relative;
}

.view-below {
  height: 50%;
  width: 100%;
  position: relative;
}
</style>
