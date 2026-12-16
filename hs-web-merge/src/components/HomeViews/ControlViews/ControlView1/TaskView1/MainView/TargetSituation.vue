<template>
  <div class="view-heard">
    <el-icon class="heard-icon" @click="targetContent.player = !targetContent.player">
      <svg-icon v-if="targetContent.player" name="audio-pause" />
      <svg-icon v-else name="audio-play" />
    </el-icon>
    <el-popover v-model:visible="filterToolTarget.model" title="过滤工具" width="auto" :show-arrow="false" trigger="click">
      <template #reference>
        <el-icon class="heard-icon view-table">
          <svg-icon name="search" />
        </el-icon>
      </template>
      <div class="filter-bg">
        <el-form>
          <el-form-item label="IMSI:" label-width="60px">
            <el-input v-model="filterToolTarget.imsi.input" placeholder="请输入关键信息"
              @keydown.enter="targetFilterCondition" />
          </el-form-item>
          <el-form-item label="PTMSI:" label-width="60px">
            <el-input v-model="filterToolTarget.ptmsi.input" placeholder="请输入关键信息"
              @keydown.enter="targetFilterCondition" />
          </el-form-item>
        </el-form>
        <el-button type="primary" class="filter-btn" @click="targetFilterCondition">确认</el-button>
      </div>
    </el-popover>
  </div>
  <PageTable :tableData="targetContent" @tableOperate="tableOperate" />
  <!-- 右键菜单 -->
  <DivTableMenu :option="rightMenu" @close="rightMenu.visible = false">
    <div class="table-menu-line" @click="startAttack">
      <el-icon style="margin-right: 5px;">
        <svg-icon name="kuaijiechuangjian" />
      </el-icon>
      <p>快捷创建任务</p>
    </div>
  </DivTableMenu>
  <ControlDialog :controlDialog="controlDialog" @componentOperate="componentOperate" />
</template>
<script setup>
import { computed, onMounted, reactive, watch } from "vue";
import { convertLatLon, cutComma, deepClone, intTimeToDayjs, strContainList, utcToLocalTime } from "@/utils/commonUtil";
import { getTargetList } from "@/api/HomeViews/SituationalViews/SituationalViews1";
import { getChannelNoApi } from "@/api/HomeViews/ControlViews/ControlViews1";
import { ElMessage } from "element-plus";

import PageTable from "@/components/HomeViews/SituationalViews/PageTable.vue";
import SvgIcon from "@/components/SvgIcon/index.vue";

import ATTACK_TYPE from "/public/json/ATTACK_TYPE.json";
import ATTACK_STATUS from "/public/json/ATTACK_STATUS.json";
import UE_CLASS from "/public/json/UE_CLASS.json";
import SIGNAL_TYPE from "/public/json/SIGNAL_TYPE.json";
import USER_STATUS from "/public/json/USER_STATUS.json";
import DivTableMenu from '@/components/DivTableMenu.vue'

import { useStore } from "vuex";
import ControlDialog from "@/components/HomeViews/ControlViews/ControlView1/TaskView1/DetailsView/ControlDialog.vue";


const dayjs = require('dayjs')

const store = useStore();

const emits = defineEmits(['componentOperate'])

const targetList = computed(() => store.state.websocketData.targetList)

watch(targetList, value => {
  if (filterToolTarget.oData.length === 0) filterToolTarget.oData = value
  if (!targetContent.player) return;
  targetListFilter()
}, { deep: true })

const taskStatusList = computed(() => store.state.controlView1.taskStatusList)
watch(taskStatusList, (value) => {
  value = value || []
  handleTaskStatus(value)
}, { deep: true })

const taskDetails = computed(() => store.state.controlView1.taskDetails)
watch(taskDetails, (value) => {
  value = value || null
  if (!value) return
  let index = taskContent.data.findIndex(t => t?.taskId === value.taskId)
  value.createTime = intTimeToDayjs(value.createTime)
  if (index !== -1) taskContent.data[index] = value
})

const runnerData = computed(() => store.state.controlView1.runnerData)
watch(runnerData, (value) => {
  value = value || null
  const { status } = value
  if (status === 0) taskContent.page.query++
})

const mapData = reactive({
  attackData: [],//任务列表
  id: -1
})

//新建任务弹出框
const controlDialog = reactive({
  title: '新建任务',
  model: false,
  isEdit: true,
  taskDetails: '',
  channelNo: ''
})


const targetContent = reactive({
  tableKey: 'target',
  tableId: 'target1',
  tableName: '目标态势',
  tableTip: '仅展示30min内的目标态势信息(最多展示2000条数据)',
  tableNameVisible: true,
  player: true,
  columns: [
    {
      prop: 'bUserName',
      label: '用户名',
      width: 80,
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
      width: 110,
      prop: 'signalTbcnid',
      label: '信令tBCnid'
    },
    {
      width: 110,
      prop: 'userTbcnid',
      label: '用户tBCnid'
    },
    {
      width: 80,
      prop: 'spotBeamId',
      label: '波束号'
    },
    {
      width: 80,
      prop: 'userStatus',
      label: '状态',
      format: function (row) {
        return `<span>${row?.userStatus ? USER_STATUS[row.userStatus] || '' : ''}</span>`
      }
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
      width: 85,
      prop: 'callerNumber',
      label: '终端号码'
    },
    {
      width: 160,
      prop: 'imei',
      label: 'IMEI'
    },
    {
      width: 85,
      prop: 'ueClass',
      label: '终端类型',
      format: function (row) {
        return `<span>${row?.ueClass ? UE_CLASS[row.ueClass] || '' : ''}</span>`
      }
    },
    {
      prop: 'position',
      label: '位置'
    },
    {
      width: 100,
      prop: 'startTime',
      label: '开始时间',
      format: function (row) {
        return `<span>${row?.startTime ? utcToLocalTime(row.startTime) : ''}</span>`
      }
    },
    {
      width: 85,
      prop: 'calledNumber',
      label: '对端号码'
    },
    {
      prop: 'pdpAddress',
      label: 'IP地址'
    }
  ],
  data: [],
  page: {
    currentPage: 1,
    pageSize: 24,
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
  data: [],
  oData: []
})

const taskContent = reactive({
  tableKey: 'attack',
  tableId: 'attack1',
  tableNameVisible: true,
  tableName: '任务列表',
  columns: [
    {
      width: 80,
      prop: 'taskId',
      label: '任务ID'
    },
    {
      prop: 'name',
      label: '任务名'
    },
    {
      width: 160,
      prop: 'imsi',
      label: 'IMSI'
    },
    {
      width: 160,
      prop: 'imei',
      label: 'IMEI'
    },
    {
      width: 90,
      prop: 'noradId',
      label: '卫星编号'
    },
    {
      width: 80,
      prop: 'spotBeamId',
      label: '波束号'
    },
    {
      width: 73,
      prop: 'tbcnid',
      label: 'tBCnid'
    },
    {
      prop: 'taskTypeLabel',
      label: '类型',
      width: 140
    },
    {
      prop: 'statusLabel',
      label: '执行状态',
      width: 100
    },
    {
      prop: 'resultLabel',
      label: '评估结果',
      width: 100
    },
    {
      prop: 'owner',
      label: '创建人',
      width: 120
    },
    {
      width: 180,
      prop: 'createTime',
      label: '创建时间'
    }
  ],
  page: {
    currentPage: 1,
    pageSize: 12,
    layout: 'total,prev,pager,next',
    total: 0,
    query: 0
  },
  data: []
})

const componentOperate = (type) => {
  targetContent.player = true
  switch (type) {
    case 'save':
      controlDialog.model = false
      ElMessage.success("快捷创建任务成功")
      break;
  }
}

const handleTaskStatus = (data) => {
  data = data || []
  if (data.length === 0) {
    taskContent.data.forEach(item => {
      if (item?.status === 3) {
        item.status = 2
        item.statusLabel = "待执行"
      }
    })
  }
  data.forEach((item) => {
    const index = taskContent.data.findIndex(task => task?.taskId === item.taskId);
    if (index === -1) return;
    let task = taskContent.data[index]
    task.status = item?.status
    task.statusLabel = item?.statusLabel
  })
}

const mapOperate = (id) => {
  const data = taskContent.data || []
  if (id === mapData.id) {
    taskContent.index = -1;
    mapData.id = -1;
    return;
  }
  data.forEach((item, index) => {
    if (item.id === id) {
      taskContent.index = index
      mapData.id = id
    }
    if (!id) {
      taskContent.index = -1;
      mapData.id = -1;
    }
  })
}

const toolOperate = async (data) => {
  const records = handleTableData(data.records)
  taskContent.data = deepClone(records)
  mapData.attackData = deepClone(records)
  mapData.id = -1
  taskContent.page.pageSize = data.size
  taskContent.page.total = data.total
  mapOperate()
  const list = await store.dispatch("getTaskStatusList")
  handleTaskStatus(list)
}

const handleTableData = (data) => {
  data = data || []
  data.forEach((item) => {
    item.taskTypeLabel = ATTACK_TYPE[item.taskTypeId]?.label
    item.svgName = ATTACK_TYPE[item.taskTypeId]?.svgName
    item.statusLabel = ATTACK_STATUS[item.status]
  })
  return data;
}

const getTbcnid = (data) => {
  if (!data) return ''
  let tbcnid = []
  if (data?.signalTbcnid) {
    tbcnid.push(data?.signalTbcnid)
  } else if (data?.userTbcnid) {
    tbcnid.push(data?.userTbcnid)
  }
  return tbcnid.join(',')
}

const startAttack = async () => {
  const res = await getChannelNoApi();
  let channelNO = res?.data
  channelNO = channelNO === 0 ? 0 : channelNO || null
  if (channelNO === null) {
    ElMessage.warning("暂无可用的侦察通道。")
    return
  }
  controlDialog.channelNo = channelNO
  controlDialog.taskDetails = {
    taskTypeId: 1,
    imsi: checkdRow?.imsi,
    tbcnid: getTbcnid(checkdRow),
    spotBeamId: checkdRow?.spotBeamId,
    lDownFreq: checkdRow?.lDownFreq,
    bearType: checkdRow?.bearType

  }

  controlDialog.model = true
}

//右键菜单
let rightMenu = reactive({
  left: 0,
  top: 0,
  visible: false
})
//表格操作
//存放表行数据
let checkdRow;


const tableOperate = (type, content) => {
  if (type === 'tableRow') {
    rightMenu.visible = false;
    const key = content.key
    if (key === 'attack') {
      const data = content.data || ''
      if (data && data.id !== mapData.id) mapOperate(data.id)
      else mapOperate()
    }
  }
  if (type === 'page') {
    let key = content.key
    let data = content.data || 1
    if (key === "target") {
      const list = filterToolTarget.data || []
      const { pageSize } = targetContent.page
      let sid = 0
      if (data > 1) sid = list[(data - 1) * pageSize]?.id || 0
      targetContent.sId = sid
      targetListShow()
    }
  }
  if (type === 'rowContextMenu') {
    targetContent.player = false
    let ev = content[2];
    rightMenu.visible = true;
    rightMenu.left = ev.x - 10 + 'px';
    rightMenu.top = ev.y - 12 + 'px';
    checkdRow = content[0];
  }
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
  filterToolTarget.data = list.filter(item => strContainList(item?.imsi, imsiFilter) && strContainList(item?.ptmsi, ptmsiFilter))
  targetListShow()
}

const targetFilterCondition = () => {
  const imsi = filterToolTarget.imsi.input
  if (imsi) filterToolTarget.imsi.list = cutComma(filterToolTarget.imsi.input)
  else filterToolTarget.imsi.list = []
  const ptmsi = filterToolTarget.ptmsi.input
  if (ptmsi) filterToolTarget.ptmsi.list = cutComma(filterToolTarget.ptmsi.input)
  else filterToolTarget.ptmsi.list = []
  targetContent.page.currentPage = 1
  targetContent.sId = 0
  filterToolTarget.model = false
  targetListFilter()
  ElMessage.success("目标态势过滤生效")
}

const targetListShow = () => {
  const list = deepClone(filterToolTarget.data) || []
  targetContent.page.total = list.length
  
  const { pageSize } = targetContent.page
  let data = []
  if (!targetContent.sId) data = list.splice(0, pageSize)
  else {
    const index = list.findIndex(item => item.id === targetContent.sId)
    targetContent.page.currentPage = Math.floor(index / pageSize) + 1
    data = list.splice(index, pageSize)
  }
  data = data.map(item => {
    if (item.latitude && item.longitude) item.position = convertLatLon(item.latitude, item.longitude)
    return {
      ...item,
      signalType: SIGNAL_TYPE[item.signalType]
    }
  })
  targetContent.data = data
}

onMounted(() => {
  getAllTarget()
})

</script>

<style scoped lang="scss"></style>
