<template>
  <DivTitle :titleName="titleName"/>
  <div class="situation-bg">
    <div class="channel-bg">
      <div class="data-heard">
        <span>控守通道</span>
      </div>
      <div class="data-content">
        <el-scrollbar>
          <el-card class="data-card" v-for="(item,index) in filterData.channelList"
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
          <el-empty v-if="filterData.channelList.length === 0"/>
        </el-scrollbar>
      </div>
    </div>
    <div class="attack-bg">
      <div class="data-heard">
        <span>攻击通道</span>
      </div>
      <div class="data-content">
        <el-scrollbar>
          <el-card class="data-card" v-for="(item,index) in filterData.attackList"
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
          <el-empty v-if="filterData.attackList.length === 0"/>
        </el-scrollbar>
      </div>
    </div>
    <div class="status-bg">
      <div class="data-heard">
        <span>状态</span>
      </div>
      <div class="data-content">
        <el-scrollbar>
          <el-descriptions style="margin-top: 10px;" border :column="2">
            <el-descriptions-item label="终端状态:" min-width="85">
              <el-text>{{ ADSORB_STATUS[getUserStatus()] || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="波束号:" min-width="85">
              <el-text>{{ targetInfo?.spotBeamId || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="下行频率:" min-width="85">
              <el-text>{{ targetInfo?.lDownFreq || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="上行频率:" min-width="85">
              <el-text>{{ targetInfo?.lUpFreq || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="IMEI:" min-width="85">
              <el-text>{{ targetInfo?.imei || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="终端号码:" min-width="85">
              <el-text>{{ targetInfo?.callerNumber || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="终端类型:" min-width="85">
              <el-text>{{ UE_CLASS[targetInfo?.ueClass] || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="对端号码:" min-width="85">
              <el-text>{{ targetInfo?.calledNumber || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="PTMSI:" min-width="85">
              <el-text>{{ targetInfo?.ptmsi || '--' }}</el-text>
            </el-descriptions-item>
            <el-descriptions-item label="IP地址:" min-width="85">
              <el-text>{{ targetInfo?.pdpAddress || '--' }}</el-text>
            </el-descriptions-item>
          </el-descriptions>
        </el-scrollbar>
      </div>
    </div>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {computed, onMounted, reactive, ref, watch} from "vue";
import {channelTypeLabel, numToExponential} from "@/utils/bganUtil";
import {intToStr, stringToJson} from "@/utils/commonUtil";

import {useStore} from "vuex";
import {getTargetList} from "@/api/HomeViews/SituationalViews/SituationalViews1";
import {ElMessage} from "element-plus";
import UE_CLASS from "/public/json/UE_CLASS.json";
import USER_STATUS from "/public/json/USER_STATUS.json";
import {
  getAdsorbListApi,
  getAttackSignalDataByTaskId,
  getTxSignalListByTaskId
} from "@/api/HomeViews/ControlViews/ControlViews1";
import ADSORB_STATUS from "../../../../../../../public/json/ADSORB_STATUS.json";

const store = useStore();

const titleName = ref('行动态势')

const runnerContent = computed(() => store.state.controlView1.runnerContent)

const runnerData = computed(() => store.state.controlView1.runnerData)
watch(runnerData, (value) => {
  if (value && value?.status === 2) return
  filterData.channelList = []
  filterData.attackList = []
})

watch(() => store.state.controlView1.attackChannelList, (value) => {
  if (!runnerData.value || runnerData.value?.status !== 2) return
  filterData.channelList = value || []
})

watch(() => store.state.controlView1.attackList, (value) => {
  if (!runnerData.value || runnerData.value?.status !== 2) return
  filterData.attackList = value || []
})

const txSignalData = computed(() => store.state.controlView1.txSignalData)
watch(txSignalData, value => {
  value = value || ''
  if (!value) return
  const tid = value?.taskId
  if (!tid || tid !== filterData.taskId) return;
  allData.value.push(value)
}, {deep: true})

const attackSignalData = computed(() => store.state.controlView1.attackSignalData)
watch(attackSignalData, value => {
  value = value || ''
  if (!value) return
  const tid = value?.taskId
  if (!tid || tid !== filterData.taskId) return;
  allData.value.push(value)
}, {deep: true})

const targetInfo = ref(null)

const allData = ref([])

watch(allData, (value) => {
  if (!filterData.imsi) return;
  value = value || []
  const list = value.filter(item => item.imsi === filterData.imsi)
  const freqs = list.flatMap(item => [item.lDownFreq, item.lUpFreq]).filter(freq => freq !== undefined && freq != null)
  filterData.freqList = [...new Set(freqs)]
  if (list.length > 0) targetInfo.value = list[0]
}, {deep: true})

const filterData = reactive({
  imsi: '',
  taskId: '',
  channelList: [],
  attackList: [],
  freqList: []
})
const getTxSignalData = (obj) => {
  return new Promise((resolve) => {
    getTxSignalListByTaskId(obj).then((res) => {
      resolve(res.data)
    }).catch((e) => {
      console.log(e)
      ElMessage.error("根据任务ID获取TxSignalData异常")
      resolve([])
    })
  })
}

const adsorbList = ref([])

const getAdsorbList = () => {
  getAdsorbListApi().then((res) => {
    adsorbList.value = res?.data || []
  })
}

const adsorbData = computed(() => store.state.controlView1.adsorbData)
watch(adsorbData, (value) => {
  adsorbList.value = value || []
})

const getUserStatus = () => {
  if (!filterData.imsi) return ''
  const list = adsorbList.value || []
  const target = list.find(item => item?.imsi === filterData.imsi)
  return target?.status
}

const getAttackSignalData = (obj) => {
  return new Promise((resolve) => {
    getAttackSignalDataByTaskId(obj).then((res) => {
      resolve(res.data)
    }).catch((e) => {
      console.log(e)
      ElMessage.error("根据任务ID获取AttackSignalData异常")
      resolve([])
    })
  })
}

const initView = async () => {
  const taskId = await store.dispatch('getTaskId')
  if (!taskId) return
  const taskDetails = await store.dispatch('getTaskDetails', taskId)
  const {imsi} = taskDetails
  filterData.imsi = imsi
  filterData.taskId = taskId
  let obj = {
    taskId: taskId
  }
  const tData = await getTxSignalData(obj)
  const aData = await getAttackSignalData(obj)
  allData.value = tData.concat(aData);
}

onMounted(() => {
  initView()
  getAdsorbList()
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
    height: 40%;
  }

  .attack-bg {
    height: 35%;
  }

  .status-bg {
    height: 25%;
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
</style>