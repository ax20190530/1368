<template>
  <div class="view-heard">
    <el-icon class="heard-icon" @click="targetContent.player = !targetContent.player">
      <svg-icon v-if="targetContent.player" name="audio-pause"/>
      <svg-icon v-else name="audio-play"/>
    </el-icon>
    <el-popover v-model:visible="filterToolTarget.model" title="过滤工具" width="auto" :show-arrow="false"
                trigger="click">
      <template #reference>
        <el-icon class="heard-icon view-table">
          <svg-icon name="search"/>
        </el-icon>
      </template>
      <div class="filter-bg">
        <el-form>
          <el-form-item label="IMSI:" label-width="60px">
            <el-input v-model="filterToolTarget.imsi.input" placeholder="请输入关键信息"
                      @keydown.enter="targetFilterCondition"/>
          </el-form-item>
          <el-form-item label="用户名:" label-width="60px">
            <el-input v-model="filterToolTarget.bUserName.input" placeholder="请输入关键信息"
                      @keydown.enter="targetFilterCondition"/>
          </el-form-item>
          <el-form-item label="PTMSI:" label-width="60px">
            <el-input v-model="filterToolTarget.ptmsi.input" placeholder="请输入关键信息"
                      @keydown.enter="targetFilterCondition"/>
          </el-form-item>
        </el-form>
        <el-button type="primary" class="filter-btn" @click="targetFilterCondition">确认</el-button>
      </div>
    </el-popover>
  </div>
  <PageTable :tableData="targetContent" @tableOperate="tableOperate"/>
  <DivTableMenu :option="tableMenuOption" @close="tableMenuOption.visible = false">
    <div class="table-menu-line" @click="openFootMap">
      <el-icon>
        <svg-icon name="zuji"/>
      </el-icon>
      <p>足迹</p>
    </div>
    <div class="table-menu-line" @click="openAddControl" :class="{ 'disabled': !checkRow.imsi && !checkRow.imei }">
      <el-icon>
        <svg-icon name="yankong"/>
      </el-icon>
      <p>添加严控</p>
    </div>
  </DivTableMenu>
  <template v-if="footprintMapOption.visible">
    <footprintMap :visible="footprintMapOption.visible" @close="footprintMapOption.visible = false"
                  :data="footprintMapOption.data"/>
  </template>

  <template v-if="addControlOption.visible">
    <addControl :visible="addControlOption.visible" @reloadTable=""
                @close="addControlOption.visible = false" :data="addControlOption.data"/>
  </template>
</template>
<script setup>
import {computed, onMounted, reactive, watch} from "vue";
import {convertLatLon, cutComma, deepClone, strContainList, utcToLocalTime} from "@/utils/commonUtil";
import PageTable from "@/components/HomeViews/SituationalViews/PageTable.vue";
import SvgIcon from "@/components/SvgIcon/index.vue";
import {getMessageList, getTargetList} from "@/api/HomeViews/SituationalViews/SituationalViews1";
import {ElMessage} from "element-plus";
import UE_CLASS from "/public/json/UE_CLASS.json";
import USER_STATUS from "/public/json/USER_STATUS.json";
import SIGNAL_TYPE from "/public/json/SIGNAL_TYPE.json";
import DivTableMenu from '@/components/DivTableMenu.vue'
import footprintMap from '@/components/HomeViews/SituationalViews/footprintMap.vue'
import addControl from '@/components/HomeViews/ControlViews/ControlView2/addControl.vue'

import {useStore} from "vuex";

const store = useStore();

const targetList = computed(() => store.state.websocketData.targetList)
store.dispatch("getSatelliteList");
//所有卫星
const satelliteList = computed(() => store.state.systemConfig.satelliteList)
watch(targetList, value => {
  if (filterToolTarget.oData.length === 0) filterToolTarget.oData = value
  if (!targetContent.player) return;
  targetListFilter()
}, {deep: true})

const targetContent = reactive({
  tableKey: 'target',
  tableName: '目标态势',
  tableTip: '仅展示30min内的目标态势信息(最多展示2000条数据)',
  tableNameVisible: false,
  player: true,
  columns: [
    {
      prop: 'bUserName',
      label: '用户名',
      width: 80,
    },
    {
      prop: 'cipherFlag',
      label: '明密类型',
      width: 100,
      format: function (row) {
        return `<span>${row.cipherFlag === 0 ? '明' : row.cipherFlag === 1 ? '密' : '未知'}</span>`
      }
    },
    {
      prop: 'noradId',
      label: '卫星编号',
      width: 90,
      format: function (row) {
        let satellite = satelliteList.value.filter(v => v.satelliteId === row.satelliteId);
        return `<span>${satellite.length ? satellite[0].noradId : '--'}</span>`
      }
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
      width: 120,
      prop: 'callerNumber',
      label: '终端号码'
    },
    {
      width: 120,
      prop: 'ueClass',
      label: '终端类型'
    },
    {
      prop: 'statusLabel',
      label: '状态',
      width: 100
    },
    {
      prop: 'position',
      label: '位置'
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
      width: 220,
      prop: 'startTime',
      label: '开始时间',
      format: function (row) {
        return `<span>${row?.startTime ? utcToLocalTime(row.startTime) : ''}</span>`
      }
    },
    {
      width: 120,
      prop: 'calledNumber',
      label: '对端号码'
    },
    {
      prop: 'pdpAddress',
      label: 'IP地址'
    },
    {
      width: 200,
      prop: 'userId',
      label: '用户ID'
    }
  ],
  data: [],
  page: {
    currentPage: 1,
    pageSize: 10,
    layout: 'total,prev,pager,next',
    total: 0
  },
  sId: 0
})

const filterToolTarget = reactive({
  model: false,
  imsi: {
    input: '',
    list: []
  },
  ptmsi: {
    input: '',
    list: []
  },
  bUserName: {
    input: '',
    list: []
  },
  data: [],
  oData: []
})

const mapData = reactive({
  mapName: '态势地图',
  fullView: false
})
let checkRow = reactive({});
const tableOperate = (type, content) => {
  if (type === 'page') {
    let key = content.key
    let data = content.data || 1
    if (key === "target") {
      const list = filterToolTarget.data || []
      const {pageSize} = targetContent.page
      let sid = 0
      if (data > 1) sid = list[(data - 1) * pageSize]?.id || 0
      targetContent.sid = sid
      targetListShow()
    }
  }
  if (type == 'rowContextMenu') {
    checkRow = content[0];
    checkRow.imsiList = checkRow.imsi ? [checkRow.imsi] : [];
    checkRow.imeiList = checkRow.imei ? [checkRow.imei] : [];
    tableMenuOption.visible = true;
    tableMenuOption.left = content[2].x + 'px';
    tableMenuOption.top = content[2].y + 'px';
  }
}

const getAllMessage = () => {
  getMessageList().then((res) => {
    store.commit('setMessageList', res?.data)
  }).catch((e) => {
    console.log(e)
    ElMessage.error("获取报文数据错误")
  })
}

const getAllTarget = () => {
  getTargetList().then((res) => {
    store.commit('setTargetList', res?.data)
  }).catch((e) => {
    console.log(e)
    ElMessage.error("获取目标数据错误")
  })
}

const targetListFilter = () => {
  let list = []
  if (targetContent.player) list = deepClone(targetList.value) || []
  else list = deepClone(filterToolTarget.oData) || []
  const imsiFilter = filterToolTarget.imsi.list || []
  const ptmsiFilter = filterToolTarget.ptmsi.list || []
  const bUserNameFilter = filterToolTarget.bUserName.list || []
  filterToolTarget.data = list.filter(item => strContainList(item?.imsi, imsiFilter) && strContainList(item?.ptmsi, ptmsiFilter) && strContainList(item?.bUserName, bUserNameFilter))
  targetListShow()
}

const targetFilterCondition = () => {
  const imsi = filterToolTarget.imsi.input
  if (imsi) filterToolTarget.imsi.list = cutComma(filterToolTarget.imsi.input)
  else filterToolTarget.imsi.list = []

  const bUserName = filterToolTarget.bUserName.input
  if (bUserName) filterToolTarget.bUserName.list = cutComma(filterToolTarget.bUserName.input)
  else filterToolTarget.bUserName.list = []


  const ptmsi = filterToolTarget.ptmsi.input
  if (ptmsi) filterToolTarget.ptmsi.list = cutComma(filterToolTarget.ptmsi.input)
  else filterToolTarget.ptmsi.list = []
  targetContent.page.currentPage = 1
  targetContent.sid = 0
  filterToolTarget.model = false
  targetListFilter()
  let data = {
    imsi:filterToolTarget.imsi,
    ptmsi:filterToolTarget.ptmsi,
    bUserName:filterToolTarget.bUserName
  }
  store.commit('setFormFilter',data)
  ElMessage.success("目标态势过滤生效")
}

onMounted(()=>{
  const formFilter = store.state.formFilter || {}
  const {imsi,ptmsi,bUserName} = formFilter
  if (imsi)filterToolTarget.imsi = imsi
  if (ptmsi)filterToolTarget.ptmsi = ptmsi
  if (bUserName)filterToolTarget.bUserName = bUserName
  if (imsi || ptmsi ||bUserName)targetListFilter()
})

const targetListShow = () => {
  const list = deepClone(filterToolTarget.data) || []
  targetContent.page.total = list.length
  const {pageSize} = targetContent.page
  let data = []
  if (!targetContent.sid) data = list.splice(0, pageSize)
  else {
    const index = list.findIndex(item => item.id === targetContent.sid)
    targetContent.page.currentPage = Math.floor(index / pageSize) + 1
    data = list.splice(index, pageSize)
  }
  data = data.map(item => {
    if (item.latitude && item.longitude) item.position = convertLatLon(item.latitude, item.longitude)
    return {
      ...item,
      ueClass: UE_CLASS[item.ueClass],
      statusLabel: USER_STATUS[item.userStatus],
      signalType: SIGNAL_TYPE[item.signalType]
    }
  })
  targetContent.data = data
}

/**************************************右键菜单**************************************/
//展示足迹
let footprintMapOption = reactive({
  data: {},
  visible: false,
})

function openFootMap() {
  footprintMapOption.data = checkRow;
  footprintMapOption.visible = true
}

//添加严控
let addControlOption = reactive({
  visible: false,
  data: {}
})
let openAddControl = function () {
  if (!checkRow.imsi && !checkRow.imei) {
    return;
  }
  addControlOption.data = checkRow;
  addControlOption.visible = true
}
//表格右键操作
let tableMenuOption = reactive({
  visible: false,
  left: 0,
  top: 0
})
/**************************************右键菜单**************************************/


onMounted(() => {
  getAllTarget()
  getAllMessage()
})

</script>

<style scoped lang="scss">

</style>
