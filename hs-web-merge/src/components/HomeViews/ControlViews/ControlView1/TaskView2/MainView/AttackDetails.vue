<template>
  <DivTitle :titleName="titleName"/>
  <div class="situation-bg">
    <div class="channel-bg">
      <div class="data-heard">
        <span>控守通道</span>
      </div>
      <div class="data-content">
        <el-scrollbar>
          <el-card class="data-card" v-for="(item,index) in detailsData.channelList"
                   :key="index" shadow="always">
            <div class="data-row-bg data-row-margin">
              <div :title="item?.channalNo" class="data-font-bg">
                <el-text>通道号: {{ item?.channalNo }}</el-text>
              </div>
              <div :title="channelTypeLabel(item.bearType)" class="data-font-bg">
                <el-text>波束类型: {{ channelTypeLabel(item.bearType) || '--' }}</el-text>
              </div>
              <div :title="item?.spotBeamId" class="data-font-bg">
                <el-text>波束号: {{ item?.spotBeamId || '--' }}</el-text>
              </div>
            </div>
            <div class="data-row-bg">
              <div :title="item?.frequency" class="data-font-bg">
                <el-text>频率: {{ item?.frequency || 0 }}</el-text>
              </div>
              <div :title="item?.fecNum" class="data-font-bg">
                <el-text>帧计数: {{ item?.fecNum || 0 }}</el-text>
              </div>
              <div title="1.5e-03" class="data-font-bg">
                <el-text>误码率: {{ numToExponential(item?.errBitRate || 0) }}</el-text>
              </div>
            </div>
          </el-card>
          <el-empty v-if="detailsData.channelList.length === 0"/>
        </el-scrollbar>
      </div>
    </div>
    <div class="attack-bg">
      <div class="data-heard">
        <span>攻击通道</span>
      </div>
      <div class="data-content">
        <el-scrollbar>
          <el-card class="data-card" v-for="(item,index) in detailsData.attackList"
                   :key="index" shadow="always">
            <div class="data-row-bg data-row-margin">
              <div :title="item?.channalNo" class="data-font-bg">
                <el-text>通道号: {{ item?.channalNo }}</el-text>
              </div>
              <div :title="item?.frequency" class="data-font-bg">
                <el-text>频率: {{ item?.frequency }}</el-text>
              </div>
              <div :title="item?.fecNum" class="data-font-bg">
                <el-text>帧计数: {{ item?.fecNum }}</el-text>
              </div>
            </div>
            <div class="data-row-bg">
              <div :title="item?.status === 1 ? '执行中' : item?.status" class="data-font-bg">
                <el-text>通道状态: {{ item?.status === 1 ? '发射中' : '空闲中' }}</el-text>
              </div>
              <div :title="item?.bearLabel" class="data-font-bg">
                <el-text>波束类型: {{ channelTypeLabel(item.bearType) || '--' }}</el-text>
              </div>
            </div>
          </el-card>
          <el-empty v-if="detailsData.attackList.length === 0"/>
        </el-scrollbar>
      </div>
    </div>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {computed, onMounted, reactive, ref, watch} from "vue";
import {channelTypeLabel, numToExponential} from "@/utils/bganUtil";

import {useStore} from "vuex";
import {stringToJson} from "@/utils/commonUtil";

const store = useStore();

const titleName = ref('行动态势')

const runnerContent = computed(() => store.state.controlView1.runnerContent)

const runnerData = computed(() => store.state.controlView1.runnerData)
watch(runnerData, (value) => {
  if (value && value?.status === 2) return
  detailsData.channelList = []
  detailsData.attackList = []
})

watch(() => store.state.controlView1.attackChannelList, (value) => {
  if (!runnerData.value || runnerData.value?.status !== 2) return
  detailsData.channelList = value || []
})

watch(() => store.state.controlView1.attackList, (value) => {
  if (!runnerData.value || runnerData.value?.status !== 2) return
  detailsData.attackList = value || []
})

const detailsData = reactive({
  channelList: [],
  attackList: []
})

</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');

.situation-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  //background: rgba(41, 85, 252, .2);
  background: var(--bgColor3);
  box-sizing: border-box;
  padding: 10px;

  .channel-bg {
    height: 45%;
  }

  .attack-bg {
    height: 55%;
  }

  .data-heard {
    background: #132D44;
    color: #FFFFFF;
    font-size: 1.5rem;
    text-align: center;
    padding: 5px;
  }

  .data-content {
    height: calc(100% - 40px);

    .data-row-bg {
      display: flex;
      justify-content: space-between;

      .data-font-bg {
        width: 33%;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
    }

    .data-row-margin {
      margin-bottom: 10px;
    }

    .data-card {
      margin: 10px 0;
    }
  }

  :deep(.data-card .el-card__body) {
    padding: 11px 15px;
  }
}
</style>