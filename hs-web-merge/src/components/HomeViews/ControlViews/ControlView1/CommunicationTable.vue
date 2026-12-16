<template>
  <div class="view-heard">
    <el-icon class="heard-icon view-table" @click="communicationContent.player = !communicationContent.player">
      <svg-icon v-if="communicationContent.player" name="audio-pause"/>
      <svg-icon v-else name="audio-play"/>
    </el-icon>
  </div>
  <PageTable :tableData="communicationContent" @tableOperate="tableOperate"/>
</template>
<script setup>
import PageTable from "@/components/HomeViews/PageTable.vue";
import SvgIcon from "@/components/SvgIcon/index.vue";
import {computed, reactive, watch} from "vue";

import {useStore} from "vuex";
import {deepClone, utcToLocalTime} from "@/utils/commonUtil";
import SIGNAL_TYPE from "/public/json/SIGNAL_TYPE.json";
import SIGNAL_DIRECTION from "/public/json/SIGNAL_DIRECTION.json";
import {channelTypeLabel} from "@/utils/bganUtil";
import {getAttackSignalDataByTaskId, getTxSignalListByTaskId} from "@/api/HomeViews/ControlViews/ControlViews1";
import {ElMessage} from "element-plus";
import dayjs from "dayjs";
import {lonLatToDMS} from "@/utils/turfUtil";

const store = useStore();

const props = defineProps({
  processData: Object
})

const txSignalData = computed(() => store.state.controlView1.txSignalData)
watch(txSignalData, value => {
  value = value || ''
  if (!value) return
  const tid = value?.taskId
  if (!tid || tid !== taskId.value) return;
  communicationContent.allData.unshift(value)
}, {deep: true})

const attackSignalData = computed(() => store.state.controlView1.attackSignalData)
watch(attackSignalData, value => {
  value = value || ''
  if (!value) return
  const tid = value?.taskId
  if (!tid || tid !== taskId.value) return;
  communicationContent.allData.unshift(value)
}, {deep: true})

const taskId = computed(() => props.processData?.taskId)
watch(taskId,value => {
  console.log(value)
})

const communicationContent = reactive({
  tableKey: 'communication',
  tableId: 'communication2',
  tableName: '通讯信令',
  player: true,
  columns: [
    {
      width: 192,
      prop: 'startTime',
      label: '时间',
      format: function (row) {
        return `<span class="dateRow">${row?.startTime ? utcToLocalTime(row.startTime) : ''}</span>`
      }
    },
    {
      width: 150,
      prop: 'signalTypeLabel',
      label: '信令',
      format: function (row) {
        return `<span>${SIGNAL_TYPE[row?.signalType] || ''}<span>`
      }
    },
    {
      width: 60,
      prop: 'signalDirection',
      label: '方向',
      format: function (row) {
        return `<span>${SIGNAL_DIRECTION[row?.signalDirection] || ''}<span>`
      }
    },
    {
      width: 73,
      prop: 'signalTbcnid',
      label: 'tBCnid'
    },
    {
      width: 110,
      prop: 'lUpFreq',
      label: '上行频率'
    },
    {
      width: 110,
      prop: 'lDownFreq',
      label: '下行频率'
    },
    {
      width: 67,
      prop: 'spotBeamId',
      label: '波束号'
    },
    {
      width: 90,
      prop: 'bearTypeLabel',
      label: '波束类型',
      format: function (row) {
        return `<span>${channelTypeLabel(row.bearType) || ''}<span>`
      }
    },
    {
      prop: 'position',
      label: '位置',
      format: function (row) {
        return `<span>${lonLatToDMS([row.longitude, row.latitude])}<span>`
      }
    }
  ],
  data: [],//展示数据
  allData: [],//总数据
  page: {
    currentPage: 1,
    pageSize: 10,
    layout: 'total,prev,pager,next',
    total: 0
  },
  sid: 0
})

watch(() => communicationContent.allData, value => {
  if (!communicationContent.player) return;
  communicationListShow()
}, {deep: true})

const communicationListShow = () => {
  const list = deepClone(communicationContent.allData) || []
  if (list.length === 0) return
  communicationContent.page.total = list.length
  const {pageSize} = communicationContent.page
  let data = []
  if (!communicationContent.sid) data = list.splice(0, pageSize)
  else {
    const index = list.findIndex(item => item.id === communicationContent.sid)
    communicationContent.page.currentPage = Math.floor(index / pageSize) + 1
    data = list.splice(index, pageSize)
  }
  communicationContent.data = data
}


const tableOperate = (type, content) => {
  if (type === 'page') {
    let key = content.key
    let data = content.data || 1
    if (key === "communication") {
      const list = communicationContent.allData || []
      const {pageSize} = communicationContent.page
      let sid = 0
      if (data > 1) sid = list[(data - 1) * pageSize]?.id || 0
      communicationContent.sid = sid
      communicationListShow()
    }
  }
}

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

const initCommunicationData = async (taskId) => {
  if (!taskId) return;
  let obj = {
    taskId: taskId
  }
  const tData = await getTxSignalData(obj)
  const aData = await getAttackSignalData(obj)
  communicationContent.allData = startTimeSort(tData.concat(aData))
}

const startTimeSort = (data) => {
  data.sort((a, b) => {
    let timeA = new dayjs(a.startTime).valueOf()
    let timeB = new dayjs(b.startTime).valueOf()
    return timeB - timeA;
  })
  return data;
}

watch(taskId, (value) => {
  value = value || ''
  if (!value) return
  initCommunicationData(value)
}, {deep: true, immediate: true})
</script>
<style scoped lang="scss">
.dateRow {
  position: relative;
  display: inline-block;
  white-space: nowrap;
}
</style>
