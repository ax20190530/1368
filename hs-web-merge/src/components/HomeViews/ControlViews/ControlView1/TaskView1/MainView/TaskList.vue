<template>
  <div class="view-heard">
    <el-popover v-model:visible="searchToolTask.model" width="auto" placement="top-end" :show-arrow="false"
                trigger="click">
      <template #reference>
        <el-icon class="heard-icon view-table">
          <svg-icon name="search"/>
        </el-icon>
      </template>
      <div class="search-bg">
        <ControlTool :toolData="taskContent.page" @toolOperate="toolOperate"/>
      </div>
    </el-popover>
  </div>
  <ControlPageTable :tableData="taskContent" @tableOperate="tableOperate"/>
</template>
<script setup>
import {computed, onMounted, reactive, watch, ref} from "vue";
import {convertLatLon, cutComma, deepClone, intTimeToDayjs, strContainList, utcToLocalTime} from "@/utils/commonUtil";
import {getTargetList} from "@/api/HomeViews/SituationalViews/SituationalViews1";
import {copyTask, saveOrEditTask} from "@/api/HomeViews/ControlViews/ControlViews1";

const dayjs = require('dayjs')
import {ElMessage} from "element-plus";

import ControlPageTable from "@/components/HomeViews/ControlViews/ControlView1/TaskView1/ControlPageTable.vue";
import SvgIcon from "@/components/SvgIcon/index.vue";
import ControlTool from "@/components/HomeViews/ControlViews/ControlView1/TaskView1/MainView/ControlTool.vue";

import ATTACK_TYPE from "/public/json/ATTACK_TYPE.json";
import ATTACK_STATUS from "/public/json/ATTACK_STATUS.json";
import UE_CLASS from "/public/json/UE_CLASS.json";
import SIGNAL_TYPE from "/public/json/SIGNAL_TYPE.json";
import USER_STATUS from "/public/json/USER_STATUS.json";

import {useStore} from "vuex";

const store = useStore();


const emits = defineEmits(['componentOperate'])

const targetList = computed(() => store.state.websocketData.targetList)

watch(targetList, value => {
  if (filterToolTarget.oData.length === 0) filterToolTarget.oData = value
  if (!targetContent.player) return;
  targetListFilter()
}, {deep: true})

const taskStatusList = computed(() => store.state.controlView1.taskStatusList)
watch(taskStatusList, (value) => {
  value = value || []
  handleTaskStatus(value)
}, {deep: true})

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
  const {status} = value
  if (status === 0) taskContent.page.query++
})

const searchToolTask = reactive({
  model: false
})

const mapData = reactive({
  attackData: [],//任务列表
  id: -1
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
      width: 220,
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
    },
    {
      width: 180,
      prop: 'taskId',
      label: '任务ID'
    },
  ],
  page: {
    currentPage: 1,
    pageSize: 20,
    layout: 'total,prev,pager,next',
    total: 0,
    query: 0
  },
  data: []
})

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

//快捷创建任务操作
let autoAttackForm = reactive({
  value: {}
})

function startAttack() {
  rightMenu.visible = false;
  autoAttackVisible.value = true;
  autoAttackForm.value = {
    ...checkdRow, ...{
      taskTypeId: 10,
      name: '快捷创建任务'
    }
  };
}

//快捷创建任务菜单
let autoAttackVisible = ref(false);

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
  if (type === 'confirm') {
    //确认
    console.log("确认")
  }
  if (type === 'channel') {
    emits('componentOperate', 'list', content)
  }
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
  switch (type) {
    case 'rowContextMenu':
      let ev = content[2];
      rightMenu.visible = true;
      rightMenu.left = ev.x - 10 + 'px';
      rightMenu.top = ev.y - 12 + 'px';
      checkdRow = content[0];
      break;
    case 'tableRow':
      rightMenu.visible = false;
      break;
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

//快捷创建任务
const handleTaskDetails = (fromTask) => {
  let obj = {
    name: fromTask.name || null,
    sid: fromTask.sid === 0 ? 0 : fromTask.sid || null,
    txPower: fromTask.txPower === 0 ? 0 : fromTask.txPower || null,
    imsi: fromTask.imsi || null,
    tbcnid: fromTask.tBCnid || null,
    lDownFreq: fromTask.lDownFreq === 0 ? 0 : fromTask.lDownFreq || null,
    spotBeamId: fromTask.spotBeamId || null,
    taskTypeId: fromTask.taskTypeId || null
  }
  saveOrEditTask(obj).then((res) => {
    if (res.code !== 200) {
      ElMessage.error(res.msg)
      return;
    }
    let data = res.data || ''
    toInfoPage(data)
    ElMessage.success('快捷创建任务成功')
    autoAttackVisible.value = false
  }).catch(() => {
    ElMessage.success('快捷创建任务异常')
  })
}

const toInfoPage = async ({taskId}) => {
  store.commit('setTaskId', taskId)
  await store.commit('setPageView', 'details')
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
  targetContent.sid = 0
  filterToolTarget.model = false
  targetListFilter()
  ElMessage.success("目标态势过滤生效")
}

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
      signalType: SIGNAL_TYPE[item.signalType]
    }
  })
  targetContent.data = data
}

onMounted(() => {
  getAllTarget()
})

</script>

<style scoped lang="scss">

</style>