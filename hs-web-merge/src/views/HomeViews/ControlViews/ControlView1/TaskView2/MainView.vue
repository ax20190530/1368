<template>
  <div class="view-bg">
    <div class="view-left">
      <div class="view-heard">

      </div>
      <AttackDetails />
    </div>
    <div class="view-middle">
      <div class="middle-upper">
        <div class="view-heard">

        </div>
        <AdsorbTable />
      </div>
      <div class="middle-below">
        <div class="view-heard">
          <el-popover width="auto" placement="bottom-end" :show-arrow="false" trigger="click"
            popper-class="add-task-popover">
            <template #reference>
              <el-icon class="heard-icon view-table" v-show="tableIndex === 0" style="margin-right: 0px;">
                <svg-icon name="chuangjian" />
              </el-icon>
            </template>
            <div class="mode-box-list">
              <div class="mode-box" v-for="(item, index) in modeData.content" :key="index"
                @click="toTaskPage(item.value)"
                :style="{ 'borderBottom': `${index != modeData.content.length - 1 ? '2px' : '0px'} solid #003165` }">
                <div class="mode-box-icon">
                  <el-popover :title="item.label" placement="bottom">
                    <template #reference>
                      <el-icon class="popover-prompt">
                        <svg-icon name="prompt" />
                      </el-icon>
                    </template>
                    <div>
                      <el-text>{{ item.intro }}</el-text>
                    </div>
                  </el-popover>
                  <svg-icon class="icon-size" :name="item.svgName" />
                </div>
              </div>
            </div>
          </el-popover>
          <el-popover v-model:visible="searchToolTask.model" width="auto" placement="top-end" :show-arrow="false"
            trigger="click">
            <template #reference>
              <el-icon class="heard-icon view-table" v-show="tableIndex === 0">
                <svg-icon name="search" />
              </el-icon>
            </template>
            <div class="search-bg">
              <ControlTool :toolData="taskContent.page" @toolOperate="toolOperate" ref="ControlToolRef" />
            </div>
          </el-popover>
          <el-icon class="heard-icon" v-if="tableIndex === 1" @click="systemContent.player = !systemContent.player">
            <svg-icon v-if="systemContent.player" name="audio-pause" />
            <svg-icon v-else name="audio-play" />
          </el-icon>
          <el-popover v-model:visible="systemFilterTool.model" width="auto" placement="top-end" :show-arrow="false"
            trigger="click">
            <template #reference>
              <el-icon title="过滤功能" v-show="tableIndex === 1" class="heard-icon view-table">
                <svg-icon name="search" />
              </el-icon>
            </template>
            <div class="filter-bg">
              <el-form>
                <el-form-item label="IMSI:" label-width="60px">
                  <el-input v-model="systemFilterTool.imsi.input" placeholder="请输入关键信息" />
                </el-form-item>
                <el-form-item label="PTMSI:" label-width="60px">
                  <el-input v-model="systemFilterTool.ptmsi.input" placeholder="请输入关键信息" />
                </el-form-item>
              </el-form>
              <el-button type="primary" class="filter-btn" @click="systemFilterCondition">确认</el-button>
            </div>
          </el-popover>
        </div>
        <DivTabTitle :titleList="titleList" @titleIndex="setTitleIndex" />
        <ControlPageTable v-if="tableIndex === 0" :tableData="taskContent" @tableOperate="tableOperate" />
        <div style="height: calc(100% - 40px)" v-if="tableIndex === 1">
          <PageTable :tableData="systemContent" @tableOperate="tableOperate" />
        </div>
      </div>
    </div>
    <div class="view-right">
      <div class="right-below">
        <div class="view-heard">

        </div>
        <TaskMode />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from "vue";

import AttackDetails from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/MainView/AttackDetails.vue";
import ControlMap from "@/components/HomeViews/ControlViews/ControlView1/ControlMap.vue";
import TaskMode from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/MainView/TaskMode.vue";
import AdsorbTable from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/MainView/AdsorbTable.vue";
import ControlPageTable from "@/components/HomeViews/ControlViews/ControlView1/ControlPageTable.vue";
import PageTable from "@/components/HomeViews/SituationalViews/PageTable.vue";
import { useStore } from "vuex";
import { ElMessage } from "element-plus";
import {
  cutComma,
  deepClone,
  deepUniqueObjects,
  intTimeToDayjs,
  strContainList,
  utcToLocalTime
} from "@/utils/commonUtil";
import SIGNAL_TYPE from "/public/json/SIGNAL_TYPE.json";
import SvgIcon from "@/components/SvgIcon/index.vue";
import ControlTool from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/MainView/ControlTool.vue";
import ATTACK_TYPE from "/public/json/ATTACK_TYPE.json";
import ATTACK_STATUS from "/public/json/ATTACK_STATUS.json";
import SIGNAL_DIRECTION from "/public/json/SIGNAL_DIRECTION.json";
import DivTabTitle from "@/components/DivTabTitle.vue";
import { lonLatToDMS } from "@/utils/turfUtil";
import dayjs from "dayjs";

const store = useStore();

const ControlToolRef = ref(null)

const systemList = computed(() => store.state.websocketData.systemList)
const pageView = computed(() => store.state.controlView1.pageView)

watch(systemList, value => {
  if (!systemContent.player) return;
  systemListFilter()
}, { deep: true })

watch(pageView, (val) => {
  if (val == 'main' && ControlToolRef.value) {
    ControlToolRef.value.getAttackPage()
  }
}, {
  immediate: true,
  deep: true
})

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
  if (status === 0) {
    taskContent.page.query++
    store.commit('setSystemList', [])
  }
})

const systemFilterTool = reactive({
  model: false,
  imsi: {
    input: '',
    list: []
  },
  ptmsi: {
    input: '',
    list: []
  },
  data: []
})


const modeData = reactive({
  content: [
    {
      label: '短信',
      svgName: 'attack-text',
      intro: '短信介绍',
      src: '',
      value: 6
    },
    {
      label: '电话',
      svgName: 'attack-phone',
      intro: '电话介绍',
      src: '',
      value: 7
    },
    {
      label: '在线干扰',
      svgName: 'attack-disconnect',
      intro: '在线干扰介绍',
      src: '',
      value: 15
    },
    {
      label: '待机干扰',
      svgName: 'shijian',
      intro: '待机干扰介绍',
      src: '',
      value: 16
    }
  ]
})

const titleList = reactive([{
  titleName: '任务列表'
}, {
  titleName: '系统信令'
}])

let tableIndex = ref(0);

const setTitleIndex = (index) => {
  tableIndex.value = index;
}

const toTaskPage = (data) => {
  store.commit('setTaskTypeId', data)
  store.commit('setTaskDetails', '')
  store.commit('setPageView', 'details')
}

const systemContent = reactive({
  tableKey: 'system',
  tableId: 'system2',
  tableName: '系统信令',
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
      width: 150,
      prop: 'signalTypeLabel',
      label: '信令',
      format: function (row) {
        return `<span>${SIGNAL_TYPE[row?.signalType] || ''}<span>`
      }
    },
    {
      width: 60,
      prop: 'directionLabel',
      label: '方向',
      format: function (row) {
        return `<span> ${SIGNAL_DIRECTION[row.signalDirection] || ''} <span>`
      }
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
      prop: 'position',
      label: '位置',
      format: function (row) {
        return `<span>${lonLatToDMS([row.longitude, row.latitude])}<span>`
      }
    }
  ],
  data: [],
  page: {
    currentPage: 1,
    pageSize: 17,
    layout: 'total,prev,pager,next',
    total: 0
  },
  sid: 0
})

const searchToolTask = reactive({
  model: false
})

const mapData = reactive({
  attackData: [],//任务列表
  id: -1
})

const systemListFilter = () => {
  let list = deepClone(systemList.value) || []
  list = startTimeSort(list)
  const imsiFilter = systemFilterTool.imsi.list || []
  const ptmsiFilter = systemFilterTool.ptmsi.list || []
  systemFilterTool.data = list.filter(item => strContainList(item?.imsi, imsiFilter) && strContainList(item?.ptmsi, ptmsiFilter))
  systemListShow()
}

const startTimeSort = (data) => {
  data.sort((a, b) => {
    let timeA = new dayjs(a.startTime).valueOf()
    let timeB = new dayjs(b.startTime).valueOf()
    return timeB - timeA;
  })
  return data;
}

const systemFilterCondition = () => {
  const imsi = systemFilterTool.imsi.input
  if (imsi) systemFilterTool.imsi.list = cutComma(systemFilterTool.imsi.input)
  else systemFilterTool.imsi.list = []
  const ptmsi = systemFilterTool.ptmsi.input
  if (ptmsi) systemFilterTool.ptmsi.list = cutComma(systemFilterTool.ptmsi.input)
  else systemFilterTool.ptmsi.list = []
  systemContent.page.currentPage = 1
  systemContent.sid = 0
  systemFilterTool.model = false
  if (!systemContent.player) return
  systemListFilter()
  ElMessage.success("实时信令过滤生效")
}

const systemListShow = () => {
  const list = deepClone(systemFilterTool.data) || []
  systemContent.page.total = list.length
  const { pageSize } = systemContent.page
  let data = []
  if (!systemContent.sid) data = list.splice(0, pageSize)
  else {
    const index = list.findIndex(item => item.id === systemContent.sid)
    systemContent.page.currentPage = Math.floor(index / pageSize) + 1
    data = list.splice(index, pageSize)
  }
  systemContent.data = data
}


const taskContent = reactive({
  tableKey: 'attack',
  tableId: 'attack2',
  tableNameVisible: false,
  tableName: '任务列表',
  columns: [
    {
      width: 80,
      prop: 'taskId',
      label: '任务ID'
    },
    {
      width: 120,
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
      width: 90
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
      prop: 'execTime',
      label: '执行时间',
    },
    {
      prop: 'createTime',
      label: '创建时间'
    }
  ],
  page: {
    currentPage: 1,
    pageSize: 17,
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
    if (key === "system") {
      const list = systemFilterTool.data || []
      const { pageSize } = systemContent.page
      let sid = 0
      if (data > 1) sid = list[(data - 1) * pageSize]?.id || 0
      systemContent.sid = sid
      systemListShow()
    }
  }
}

const initView = () => {
  store.dispatch("getSystemList")
  systemListFilter()
}

onMounted(() => {
  initView()
})

</script>

<style lang="scss" scoped>
@import url('@/assets/css/vars.css');

.view-bg {
  display: flex;
  height: 100%;
  width: 100%;

  .view-left {
    width: 25%;
    height: 100%;
    position: relative;
  }

  .view-middle {
    width: calc(59% - 20px);
    height: 100%;
    margin: 0 10px;

    .middle-upper {
      height: 270px;
      position: relative;
    }

    .middle-below {
      height: calc(100% - 280px);
      margin-top: 10px;
      position: relative;
      width: 129%;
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
      height: 270px;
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

.tabs-bg {
  justify-content: start !important;
}

.heard-tabs {
  display: flex;

  .tab-margin {
    background-color: var(--bgColor1);


    :deep(.font-bg) {
      .title-font {
        background-color: var(--bgColor3);
      }

      .trilateral {
        border-top: 15px solid transparent;
        border-left: 30px solid var(--bgColor3);
        border-right: 30px solid transparent;
        border-bottom: 16px solid var(--bgColor3);
      }
    }


  }

  .active-tab {
    background-color: var(--bgColor1);

    :deep(.font-bg) {
      .title-font {
        background-color: var(--bgColor2);
      }

    }
  }
}
</style>
