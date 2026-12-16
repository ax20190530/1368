<template>
  <div class="view-heard">
    <el-icon class="heard-icon" @click="messageContent.player = !messageContent.player">
      <svg-icon v-if="messageContent.player" name="audio-pause"/>
      <svg-icon v-else name="audio-play"/>
    </el-icon>
    <el-popover v-model:visible="filterToolMessage.model" title="过滤工具" width="auto" :show-arrow="false"
                trigger="click">
      <template #reference>
        <el-icon title="过滤功能" class="heard-icon view-table">
          <svg-icon name="search"/>
        </el-icon>
      </template>
      <div class="filter-bg">
        <el-form>
          <el-form-item label="IMSI:" label-width="60px">
            <el-input v-model="filterToolMessage.imsi.input" placeholder="请输入关键信息"
                      @keydown.enter="messageFilterCondition"/>
          </el-form-item>
          <el-form-item label="PTMSI:" label-width="60px">
            <el-input v-model="filterToolMessage.ptmsi.input" placeholder="请输入关键信息"
                      @keydown.enter="messageFilterCondition"/>
          </el-form-item>
        </el-form>
        <el-button type="primary" class="filter-btn" @click="messageFilterCondition">确认</el-button>
      </div>
    </el-popover>
  </div>
  <PageTable :tableData="messageContent" @tableOperate="tableOperate"/>
</template>
<script setup>
import {computed, onMounted, reactive, watch} from "vue";
import {
  convertLatLon,
  cutComma,
  deepClone,
  strContainList,
  utcToLocalTime
} from "@/utils/commonUtil";
import SIGNAL_TYPE from "/public/json/SIGNAL_TYPE.json";
import SERVICE_CODE from "/public/json/SERVICE_CODE.json";
import SIGNAL_DIRECTION from "/public/json/SIGNAL_DIRECTION.json";
import PageTable from "@/components/HomeViews/SituationalViews/PageTable.vue";
import {ElMessage} from "element-plus";
import SvgIcon from "@/components/SvgIcon/index.vue";
import {getMessageList} from "@/api/HomeViews/SituationalViews/SituationalViews1";

import {useStore} from "vuex";

const store = useStore();

store.dispatch("getSatelliteList");
//所有卫星
const satelliteList = computed(() => store.state.systemConfig.satelliteList)

const messageList = computed(() => store.state.websocketData.messageList)

watch(messageList, value => {
  if (filterToolMessage.oData.length === 0) filterToolSignal.oData = value
  if (!messageContent.player) return;
  messageListFilter()
}, {deep: true})

const messageContent = reactive({
  tableKey: 'message',
  tableName: '实时报文',
  tableTip: '仅展示30min内的实时报文信息',
  tableNameVisible: false,
  player: true,
  columns: [
    {
      width: 90,
      prop: 'noradId',
      label: '卫星编号',
      format: function (row) {
        let satellite = satelliteList.value.filter(v => v.satelliteId === row.satelliteId);
        return `<span>${satellite.length ? satellite[0].noradId : '--'}</span>`
      }
    },
    {
      width: 240,
      prop: 'fileNo',
      label: '文件编号'
    },
    {
      width: 120,
      prop: 'serviceCode',
      label: '业务类型'
    },
    {
      width: 120,
      prop: 'signalTbcnid',
      label: '信令tBCnid'
    },
    {
      width: 120,
      prop: 'userTbcnid',
      label: '用户tBCnid'
    },
    {
      width: 160,
      prop: 'imsi',
      label: 'IMSI'
    },
    {
      width: 100,
      prop: 'ptmsi',
      label: 'PTMSI'
    },
    {
      width: 160,
      prop: 'imei',
      label: 'IMEI'
    },
    {
      width: 80,
      prop: 'spotBeamId',
      label: '波束号'
    },
    {
      width: 130,
      prop: 'lUpFreq',
      label: '上行频率'
    },
    {
      width: 130,
      prop: 'lDownFreq',
      label: '下行频率'
    },
    {
      prop: 'callerNumber',
      label: '主叫号码',
      width: 100,
    },
    {
      prop: 'calledNumber',
      label: '被叫号码',
      width: 100,
    },
    {
      prop: 'position',
      label: '位置'
    },
    // {
    //   prop: 'longitude',
    //   label: '经度'
    // },
    // {
    //   prop: 'latitude',
    //   label: '纬度'
    // },
    {
      prop: 'pdpAddress',
      label: 'IP地址'
    },
    {
      prop: 'startTime',
      label: '开始时间',
      width: 180,
      format: function (row) {
        return `<span>${row?.startTime ? utcToLocalTime(row.startTime) : ''}</span>`
      }
    },
    {
      prop: 'endTime',
      label: '结束时间',
      width: 180,
      format: function (row) {
        return `<span>${row?.endTime ? utcToLocalTime(row.endTime) : ''}</span>`
      }
    }
  ],
  data: [],
  page: {
    currentPage: 1,
    pageSize: 10,
    layout: 'total,prev,pager,next',
    total: 0
  },
  sid: 0
})

const mapData = reactive({
  mapName: '态势地图',
  fullView: false,
  satelliteLocation: [],
  channelData: [],
  infoData: [],
  targetData: []
})

const filterToolSignal = reactive({
  model: false,
  imsi: {
    input: '',
    list: []
  },
  ptmsi: {
    input: '',
    list: []
  },
  data: [],
  oData: []
})

const filterToolMessage = reactive({
  model: false,
  imsi: {
    input: '',
    list: []
  },
  ptmsi: {
    input: '',
    list: []
  },
  data: [],
  oData: []
})

const getAllMessage = () => {
  getMessageList().then((res) => {
    store.commit('setMessageList', res?.data)
    messageListFilter()
  }).catch((e) => {
    console.log(e)
    ElMessage.error("获取报文数据错误")
  })
}

const messageListFilter = () => {
  let list = []
  if (messageContent.player) list = deepClone(messageList.value) || []
  else list = deepClone(filterToolMessage.oData) || []
  const imsiFilter = filterToolMessage.imsi.list || []
  const ptmsiFilter = filterToolMessage.ptmsi.list || []
  filterToolMessage.data = list.filter(item => strContainList(item?.imsi, imsiFilter) && strContainList(item?.ptmsi, ptmsiFilter))
  messageListShow()
}

const messageFilterCondition = () => {
  const imsi = filterToolMessage.imsi.input
  if (imsi) filterToolMessage.imsi.list = cutComma(filterToolMessage.imsi.input)
  else filterToolMessage.imsi.list = []
  const ptmsi = filterToolMessage.ptmsi.input
  if (ptmsi) filterToolMessage.ptmsi.list = cutComma(filterToolMessage.ptmsi.input)
  else filterToolMessage.ptmsi.list = []
  messageContent.page.currentPage = 1
  messageContent.sid = 0
  filterToolMessage.model = false
  messageListFilter()
  let data = {
    imsi:filterToolMessage.imsi,
    ptmsi:filterToolMessage.ptmsi
  }
  store.commit('setFormFilter',data)
  ElMessage.success("实时报文过滤生效")
}

onMounted(()=>{
  const formFilter = store.state.formFilter || {}
  const {imsi,ptmsi} = formFilter
  if (imsi)filterToolMessage.imsi = imsi
  if (ptmsi)filterToolMessage.ptmsi = ptmsi
  if (imsi || ptmsi)messageListFilter()
})

const messageListShow = () => {
  const list = deepClone(filterToolMessage.data) || []
  messageContent.page.total = list.length
  const {pageSize, currentPage} = messageContent.page
  let data = []
  if (!messageContent.sid) data = list.splice(0, pageSize)
  else {
    const index = list.findIndex(item => item.id === messageContent.sid)
    if (index > -1) {
      messageContent.page.currentPage = Math.floor(index / pageSize) + 1
      data = list.splice(index, pageSize)
    } else {
      data = list.splice((currentPage - 1) * pageSize, pageSize)
    }

  }
  data = data.map(item => {
    if (item.latitude && item.longitude) item.position = convertLatLon(item.latitude, item.longitude)
    return {
      ...item,
      serviceCode: SERVICE_CODE[item.serviceCode]
    }
  })
  messageContent.data = data
}


const tableOperate = (type, content) => {
  if (type === 'page') {
    let key = content.key
    let data = content.data || 1
    if (key === "message") {
      const list = filterToolMessage.data || []
      const {pageSize} = messageContent.page
      let sid = 0
      if (data > 1) sid = list[(data - 1) * pageSize]?.id || 0
      messageContent.sid = sid
      messageListShow()
    }
  }
}

onMounted(() => {
  getAllMessage()
})

</script>
<style scoped lang="scss">

</style>
