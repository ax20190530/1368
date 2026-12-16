<template>
  <div class="view-heard">
    <el-icon class="heard-icon" @click="signalContent.player = !signalContent.player">
      <svg-icon v-if="signalContent.player" name="audio-pause" />
      <svg-icon v-else name="audio-play" />
    </el-icon>
    <el-popover v-model:visible="filterToolSignal.model" title="过滤工具" width="auto" :show-arrow="false" trigger="click">
      <template #reference>
        <el-icon title="过滤功能" class="heard-icon view-table">
          <svg-icon name="search" />
        </el-icon>
      </template>
      <div class="filter-bg">
        <el-form>
          <el-form-item label="IMSI:" label-width="60px">
            <el-input v-model="filterToolSignal.imsi.input" placeholder="请输入关键信息"
              @keydown.enter="signalFilterCondition" />
          </el-form-item>
          <el-form-item label="PTMSI:" label-width="60px">
            <el-input v-model="filterToolSignal.ptmsi.input" placeholder="请输入关键信息"
              @keydown.enter="signalFilterCondition" />
          </el-form-item>
          <el-form-item label="方向:" label-width="60px">
            <el-select v-model="filterToolSignal.signalDirectionLabel" placeholder="请选择" multiple :teleported="false">
              <el-option label="前向" :value="0"></el-option>
              <el-option label="返向" :value="1"></el-option>
            </el-select>
          </el-form-item>
        </el-form>
        <el-button type="primary" class="filter-btn" @click="signalFilterCondition">确认</el-button>
      </div>
    </el-popover>
  </div>
  <PageTable :tableData="signalContent" @tableOperate="tableOperate" />
</template>
<script setup>
import { computed, onMounted, reactive, watch, ref } from "vue";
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
import { ElMessage } from "element-plus";
import SvgIcon from "@/components/SvgIcon/index.vue";
import { getMessageList } from "@/api/HomeViews/SituationalViews/SituationalViews1";

import { useStore } from "vuex";

const store = useStore();

const signalList = computed(() => store.state.websocketData.signalList)
const selectSignalDirection = ref([])
store.dispatch("getSatelliteList");
//所有卫星
const satelliteList = computed(() => store.state.systemConfig.satelliteList)

watch(signalList, value => {
  if (filterToolSignal.oData.length === 0) filterToolSignal.oData = value
  if (!signalContent.player) return;
  signalListFilter()
}, { deep: true })

const signalContent = reactive({
  tableKey: 'signal',
  tableName: '实时信令',
  tableNameVisible: false,
  player: true,
  columns: [
    {
      width: 192,
      prop: 'startTime',
      label: '时间',
      format: function (row) {
        return `<span>${row?.startTime ? utcToLocalTime(row.startTime) : ''}</span>`
      }
    },
    {
      width: 180,
      prop: 'signalType',
      label: '信令'
    },
    {
      width: 60,
      prop: 'signalDirectionLabel',
      label: '方向',
      format: (row) => {
        return `<span>${SIGNAL_DIRECTION[row?.signalDirection] || ''}</span>`
      }
    },
    {
      prop: 'signalTbcnid',
      label: '信令tBCnid',
      width: 120,
    },
    {
      prop: 'userTbcnid',
      label: '用户tBCnid',
      width: 120,
    },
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
      width: 100,
      prop: 'callerNumber',
      label: '主叫号码'
    },
    {
      width: 100,
      prop: 'calledNumber',
      label: '被叫号码'
    },
    {
      prop: 'position',
      label: '位置'
    },
    {
      prop: 'pdpAddress',
      label: 'IP地址'
    },
    {
      width: 200,
      prop: 'userId',
      label: '用户ID'
    },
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
  signalDirectionLabel: [],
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


const signalListFilter = () => {
  let list = []
  if (signalContent.player) list = deepClone(signalList.value) || []
  else list = deepClone(filterToolSignal.oData) || []
  const imsiFilter = filterToolSignal.imsi.list || []
  const ptmsiFilter = filterToolSignal.ptmsi.list || []
  const signalDirection = selectSignalDirection.value || []

  filterToolSignal.data = list.filter(item => {
    return (!signalDirection.length || signalDirection.includes(item?.signalDirection)) && strContainList(item?.imsi, imsiFilter) && strContainList(item?.ptmsi, ptmsiFilter)
  })
  signalListShow()
}

const signalFilterCondition = () => {
  const imsi = filterToolSignal.imsi.input
  if (imsi) filterToolSignal.imsi.list = cutComma(filterToolSignal.imsi.input)
  else filterToolSignal.imsi.list = []
  const ptmsi = filterToolSignal.ptmsi.input
  if (ptmsi) filterToolSignal.ptmsi.list = cutComma(filterToolSignal.ptmsi.input)
  else filterToolSignal.ptmsi.list = []
  const signalDirectionLabel = filterToolSignal.signalDirectionLabel
  selectSignalDirection.value = filterToolSignal.signalDirectionLabel
  signalContent.page.currentPage = 1
  signalContent.sid = 0
  filterToolSignal.model = false
  signalListFilter()
  let data = {
    imsi: filterToolSignal.imsi,
    ptmsi: filterToolSignal.ptmsi,
    signalDirectionLabel
  }
  store.commit('setFormFilter', data)
  ElMessage.success("实时信令过滤生效")
}

onMounted(() => {
  const formFilter = store.state.formFilter || {}
  const { imsi, ptmsi, signalDirectionLabel } = formFilter
  if (imsi) filterToolSignal.imsi = imsi
  if (ptmsi) filterToolSignal.ptmsi = ptmsi
  if (signalDirectionLabel) selectSignalDirection.value = signalDirectionLabel
  if (imsi || ptmsi || signalDirectionLabel) signalListFilter()
})

const signalListShow = () => {
  const list = deepClone(filterToolSignal.data) || []
  signalContent.page.total = list.length
  const { pageSize } = signalContent.page
  let data = []
  if (!signalContent.sid) data = list.splice(0, pageSize)
  else {
    const index = list.findIndex(item => item.id === signalContent.sid)
    signalContent.page.currentPage = Math.floor(index / pageSize) + 1
    data = list.splice(index, pageSize)
  }
  data = data.map(item => {
    if (item.latitude && item.longitude) item.position = convertLatLon(item.latitude, item.longitude)
    return {
      ...item,
      signalType: SIGNAL_TYPE[item.signalType]
    }
  })
  signalContent.data = data
}

const tableOperate = (type, content) => {
  if (type === 'page') {
    let key = content.key
    let data = content.data || 1
    if (key === "signal") {
      const list = filterToolSignal.data || []
      const { pageSize } = signalContent.page
      let sid = 0
      if (data > 1) sid = list[(data - 1) * pageSize]?.id || 0
      signalContent.sid = sid
      signalListShow()
    }
  }
}
</script>

<style scoped lang="scss"></style>
