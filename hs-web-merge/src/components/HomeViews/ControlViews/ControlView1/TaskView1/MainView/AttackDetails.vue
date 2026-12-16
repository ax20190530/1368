<template>
  <DivTitle :titleName="titleName"/>
  <div class="situation-bg">
    <div class="channel-bg">
      <div class="data-heard">
        <span>控守通道</span>
      </div>
      <div class="data-content">
        <el-scrollbar>
          <el-card class="data-card" v-for="(item,index) in channelList"
                   :key="index" shadow="always">
            <div class="data-row-bg data-row-margin">
              <div :title="item?.channalNo" class="data-font-bg">
                <el-text>通道号: {{ item?.channalNo }}</el-text>
              </div>
              <div :title="channelTypeLabel(item.bearType)" class="data-font-bg">
                <el-text>波束类型: {{ channelTypeLabel(item.bearType) || '--' }}</el-text>
              </div>
              <div :title="item?.spotBeamId" class="data-font-bg">
                <el-text>波束号: {{ item?.spotBeamId || 0 }}</el-text>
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
          <el-empty v-if="channelList.length === 0"/>
        </el-scrollbar>
      </div>
    </div>
    <div class="attack-bg">
      <div class="data-heard">
        <span>攻击通道</span>
        <!--        <el-icon title="全屏展示" class="heard-icon heard-svg" @click="handleAttackDialog">-->
        <!--          <svg-icon name="full-screen"/>-->
        <!--        </el-icon>-->
      </div>
      <div class="data-content">
        <el-scrollbar>
          <el-card class="data-card" v-for="(item,index) in attackList"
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
            <div class="data-row-bg data-row-margin">
              <div :title="item?.status === 1 ? '执行中' : item?.status" class="data-font-bg">
                <el-text>通道状态: {{ item?.status === 1 ? '发射中' : '空闲中' }}</el-text>
              </div>
            </div>
            <div class="data-row-bg">
              <div :title="item?.taskId" class="data-font-all-bg">
                <el-text>任务ID: {{ item?.taskId }}</el-text>
              </div>
            </div>
          </el-card>
          <el-empty v-if="attackList.length === 0"/>
        </el-scrollbar>
      </div>
    </div>
  </div>
  <div>
    <el-dialog
        destroy-on-close
        class="attack-dialog"
        v-model="attackDialog.model"
        title="攻击通道">
      <el-empty v-if="attackDialog.attackList.length === 0"/>
      <div v-else style="display: flex;height: 100%;">
        <div :style="{'width':100 / attackDialog.attackList.length + '%',margin: '0px 5px'}"
             v-for="item in attackDialog.attackList" :key="item">
          <DivTitle :titleName="`攻击通道-${item?.channalNo}`"/>
          <div style="height: 130px;">
            <el-descriptions border :column="2">
              <el-descriptions-item label="任务名称:" min-width="85">
                <el-text>{{ item?.name || '--' }}</el-text>
              </el-descriptions-item>
              <el-descriptions-item label="IMSI:" min-width="85">
                <el-text>{{ item?.imsi || '--' }}</el-text>
              </el-descriptions-item>
              <el-descriptions-item label="tBcnid:" min-width="85">
                <el-text>{{ item.targetData?.signalTbcnid || '--' }}</el-text>
              </el-descriptions-item>
              <el-descriptions-item label="终端状态:" min-width="85">
                <el-text>{{ USER_STATUS[item.targetData?.userStatus] || '--' }}</el-text>
              </el-descriptions-item>
              <el-descriptions-item label="上行频率:" min-width="85">
                <el-text>{{ handleShowFreq(item.targetData?.lUpFreq) || '--' }}</el-text>
              </el-descriptions-item>
              <el-descriptions-item label="下行频率:" min-width="85">
                <el-text>{{ item.targetData?.lDownFreq || '--' }}</el-text>
              </el-descriptions-item>
            </el-descriptions>
          </div>
          <div style="height: calc(100% - 230px);position: relative;">
            <AttackProcess :processData="item.processData"/>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {computed, reactive, ref, watch} from "vue";
import {channelTypeLabel, numToExponential} from "@/utils/bganUtil";

import SvgIcon from "@/components/SvgIcon/index.vue";
import {isEqualList} from "@/utils/commonUtil";
import {getListByTaskIds} from "@/api/HomeViews/ControlViews/ControlViews1";
import AttackProcess from "@/components/HomeViews/ControlViews/ControlView1/AttackProcess.vue";
import USER_STATUS from "/public/json/USER_STATUS.json";

import {useStore} from "vuex";

const store = useStore();

const emits = defineEmits(['componentOperate'])

const titleName = ref('行动态势')

const channelList = computed(() => store.state.websocketData.channelList)

const attackList = computed(() => store.state.controlView1.attackList)

watch(attackList, (value) => {
  value = value || []
  if (!attackDialog.model) return
  handleAttackData(value)
}, {deep: true})


const targetList = computed(() => store.state.websocketData.targetList)

watch(targetList, (value) => {
  value = value || []
  if (!attackDialog.model) return
  handleTargetData(value)
}, {deep: true})

const attackDialog = reactive({
  model: false,
  taskIds: [],
  attackList: []
})

const handleAttackData = (data) => {
  data = data || []
  const ids = attackDialog.taskIds || []
  const taskIdList = data.map(item => item.taskId)
  if (!isEqualList(ids, taskIdList)) getTaskDetailsList(taskIdList)
}

const handleShowFreq = (freqs) => {
  if (!freqs) return
  var list = freqs.split(',');
  return list[list.length - 1]
}

const stepOperate = (data) => {
  // console.log(data)
}

const handleTargetData = (data) => {
  data = data || []
  const list = attackDialog.attackList || []
  list.forEach((item) => {
    const {imsi} = item
    const tList = data.filter(t => t.imsi === imsi)
    if (tList.length > 0) item.targetData = tList[0]
  })
}

const handleAttackDialog = () => {
  attackDialog.model = !attackDialog.model
  if (!attackDialog.model) return
  handleAttackData(attackList.value)
}

const getTaskDetailsList = (taskIds) => {
  if (taskIds.length === 0) return;
  let obj = {
    taskIds: taskIds
  }
  getListByTaskIds(obj).then((res) => {
    const data = res.data || []
    const list = attackList.value || []
    attackDialog.attackList = list.map(item1 => {
      const item2 = data.find(item => item.taskId === item1.taskId)
      item2.processData = {
        taskId: item1.taskId
      }
      item2.stepsData = {
        taskId: item1.taskId
      }
      return {...item1, ...item2}
    })
    attackDialog.taskIds = taskIds
    handleTargetData(targetList.value)
  })
}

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
    height: 55%;
  }

  .attack-bg {
    height: 45%;
  }

  .data-heard {
    background: #132D44;
    color: #FFFFFF;
    font-size: 1.5rem;
    text-align: center;
    padding: 5px;
    position: relative;

    .heard-svg {
      position: absolute;
      right: 0;
      top: 0;
    }
  }

  .data-content {
    height: calc(100% - 40px);

    .data-row-bg {
      display: flex;
      //justify-content: space-between;

      .data-font-bg {
        width: 33%;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }

      .data-font-all-bg {
        width: 77%;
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

:deep(.attack-dialog) {
  width: 100vw;
  height: 100vh;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  margin: 0;

  .el-dialog__body {
    height: calc(100% - 52px);
    width: 100%;
    box-sizing: border-box;
    color: #FFFFFF;
  }
}
</style>