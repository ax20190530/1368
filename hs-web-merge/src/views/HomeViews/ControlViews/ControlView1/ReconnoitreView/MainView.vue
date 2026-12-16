<template>
  <div class="view-bg">
    <div class="view-left">
      <div class="view-heard">

      </div>
      <AttackDetails/>
    </div>
    <div class="view-middle">
      <div class="middle-upper">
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
        <DivTableMenu :option="rightMenu" @close="rightMenu.visible = false">
          <div class="table-menu-line" @click="startAttack">
            <el-icon style="margin-right: 5px;">
              <svg-icon name="kuaijiechuangjian"/>
            </el-icon>
            <p>快捷创建任务</p>
          </div>
        </DivTableMenu>
        <!-- 自动攻击弹窗 -->
        <AutoAttack :visible="autoAttackVisible" :form="autoAttackForm" @controlOperate="handleTaskDetails"
                    @close="autoAttackVisible = false"/>
      </div>
      <div class="middle-below">
        <div class="view-heard">

          <el-popover width="auto" placement="bottom-end" :show-arrow="false" trigger="click"
                      popper-class="add-task-popover">
            <template #reference>
              <el-icon class="heard-icon view-table" style="margin-right: 0;">
                <svg-icon name="chuangjian"/>
              </el-icon>
            </template>
            <div class="mode-box-list">
              <div class="mode-box" v-for="(item, index) in modeData.content" :key="index"
                   @click="toTaskPage(item.value)" style="border:none">
                <div class="mode-box-icon">
                  <el-popover :title="item.label" placement="bottom">
                    <template #reference>
                      <el-icon class="popover-prompt">
                        <svg-icon name="prompt"/>
                      </el-icon>
                    </template>
                    <div>
                      <el-text>{{ item.intro }}</el-text>
                    </div>
                  </el-popover>
                  <svg-icon class="icon-size" :name="item.svgName"/>
                </div>
              </div>
            </div>
          </el-popover>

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
      </div>
    </div>
    <div class="view-right">
      <div class="right-upper">
        <div class="view-heard">

        </div>
        <ControlMap :mapData="mapData" @mapOperate="mapOperate"/>
      </div>
      <div class="right-below">
        <div class="view-heard">

        </div>
        <StatisticInfo/>
        <!--          <StatisticalInformation />-->
      </div>
    </div>
  </div>
</template>

<script setup>
import {computed, onMounted, reactive, watch, ref} from "vue";
import {convertLatLon, cutComma, deepClone, intTimeToDayjs, strContainList, utcToLocalTime} from "@/utils/commonUtil";
import {getTargetList} from "@/api/HomeViews/SituationalViews/SituationalViews1";
import {saveOrEditTask} from "@/api/HomeViews/ControlViews/ControlViews1";

const dayjs = require('dayjs')
import {ElMessage} from "element-plus";

import AttackDetails from "@/components/HomeViews/ControlViews/ControlView1/ReconnoitreView/MainView/AttackDetails.vue";
import PageTable from "@/components/HomeViews/SituationalViews/PageTable.vue";
import ControlPageTable from "@/components/HomeViews/ControlViews/ControlView1/ControlPageTable.vue";
import SvgIcon from "@/components/SvgIcon/index.vue";
import ControlTool from "@/components/HomeViews/ControlViews/ControlView1/ReconnoitreView/MainView/ControlTool.vue";
import ControlMap from "@/components/HomeViews/ControlViews/ControlView1/ControlMap.vue";
import AutoAttack from '@/components/HomeViews/ControlViews/ControlView1/ReconnoitreView/MainView/AutoAttack.vue'

import ATTACK_TYPE from "/public/json/ATTACK_TYPE.json";
import ATTACK_STATUS from "/public/json/ATTACK_STATUS.json";
import UE_CLASS from "/public/json/UE_CLASS.json";
import SIGNAL_TYPE from "/public/json/SIGNAL_TYPE.json";
import USER_STATUS from "/public/json/USER_STATUS.json";
import DivTableMenu from '@/components/DivTableMenu.vue'

import {useStore} from "vuex";
import StatisticInfo from "@/components/HomeViews/SituationalViews/StatisticInfo.vue";

const store = useStore();
store.dispatch("getSatelliteList");
//所有卫星
const satelliteList = computed(() => store.state.systemConfig.satelliteList)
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
  taskContent.page.query++
})

const searchToolTask = reactive({
  model: false
})

const mapData = reactive({
  attackData: [],//任务列表
  id: -1
})

const modeData = reactive({
  content: [
    {
      label: '侦察',
      svgName: 'attack-reconnoitre',
      intro: '侦察介绍',
      value: 14
    }
  ]
})
const toTaskPage = (data) => {
  store.commit('setTaskTypeId', data)
  store.commit('setPageView', 'details')
}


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
      prop: 'taskTypeLabel',
      label: '类型',
      width: 120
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
    pageSize: 10,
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
  const list = await store.dispatch("getTaskStatusList", true)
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
      taskTypeId: 14,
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
  if (type === 'tableRow') {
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
    taskTypeId: fromTask.taskTypeId || null,
    imsi: fromTask.imsi || null,
    imei: fromTask.imei || null,
    spotBeamId: fromTask.spotBeamId || null,
    satelliteId: fromTask.satelliteId || null,
    workingMode: 4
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

<style lang="scss" scoped>
.view-bg {
  display: flex;
  height: 100%;
  width: 100%;

  .view-left {
    width: 25%;
    position: relative;
  }

  .view-middle {
    width: calc(59% - 20px);
    height: 100%;
    margin: 0 10px;

    .middle-upper {
      height: 50%;
      position: relative;
    }

    .middle-below {
      height: calc(50% - 10px);
      margin-top: 10px;
      position: relative;
    }

    .right-menu {
      padding: 0px;
      z-index: 99;
      position: fixed;
      list-style: none;
      border: 2px solid #207d81;
      border-bottom: 1px solid #207d81;

      li {
        padding: 10px 30px;
        border-bottom: 1px solid #207d81;
        font-size: 14px;
        // width: 120px;
        // height: 40px;
        // line-height: 40px;
        transition: all .8s;
        cursor: pointer;
        background-color: var(--bgColor2);

        &:hover {
          background-color: var(--bgColor3);
        }
      }
    }

  }

  .view-right {
    width: 16%;
    height: 100%;

    .right-upper {
      height: 50%;
      margin-bottom: 10px;
    }

    .right-below {
      height: calc(50% - 10px);
    }
  }
}

.filter-bg {
  width: 300px;

  .filter-btn {
    float: right;
  }
}

.search-bg {
  width: 850px;
  color: #FFFFFF;
}

</style>
