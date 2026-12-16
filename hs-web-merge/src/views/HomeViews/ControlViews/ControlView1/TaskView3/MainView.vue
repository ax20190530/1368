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
        <DivTitle :titleName="'目标列表'" />
        <div class="view-content">
          <div class="view-content-block" :class="{ 'imsi-box-width': imsiBox }">
            <p class="content-block-title">
              <el-text type="primary">[ 在线 ]</el-text>
              <el-icon class="imsi-expand-icon" @click="imsiBox = !imsiBox">
                <svg-icon :name="imsiBox ? 'zhankai' : 'shouqi'" />
              </el-icon>
            </p>
            <ul class="content-block-line">
              <el-scrollbar style="width: 100%;height: 170px;">
                <li v-for="(item, index) in onlineList" :key="index">
                  <el-button type="primary" style="margin:5px;height: 22px;">{{ item.details }}：[{{
                    item.imsi
                  }}]
                  </el-button>
                </li>
              </el-scrollbar>
            </ul>
          </div>

          <div class="view-content-block" :class="{ 'imsi-box-width': !imsiBox }">
            <p class="content-block-title">
              <el-text type="info">
                [ 未连接 ]
              </el-text>
              <el-icon class="imsi-expand-icon" @click="imsiBox = !imsiBox">
                <svg-icon :name="imsiBox ? 'shouqi' : 'zhankai'" />
              </el-icon>
            </p>
            <div class="content-block-line">
              <el-scrollbar style="width: 100%;height: 170px;">
                <div>
                  <span class="content-block-lines"
                    v-elHidden="{ class: ['content-block-lines', 'context-menu-key'], cb: () => { menuPopover.visible = false } }"
                    v-for="(item, index) in offlineList" :key="index"
                    @contextmenu="(ev) => { autoAttackModel(ev, item) }">
                    <el-button type="info" style="margin:5px;height: 22px;">{{ item.details }}：[{{
                      item.imsi
                    }}]</el-button>
                  </span>
                </div>
              </el-scrollbar>
              <ul class="context-menu context-menu-key" v-if="menuPopover.visible"
                :style="{ 'left': menuPopover.left, 'top': menuPopover.top }">
                <li v-for="(mode, modeIndex) in modeData.content" :key="modeIndex"
                  @click.stop="toTaskPage(mode.value, item)">
                  <el-icon style="margin-right: 5px;">
                    <svg-icon :name="mode.svgName" />
                  </el-icon>
                  {{ mode.label }}
                </li>
              </ul>
            </div>

            <ControlDialog :controlDialog="controlDialog" />
          </div>
        </div>

      </div>
      <div class="middle-below">
        <div class="view-heard">

          <el-popover width="auto" placement="bottom-end" :show-arrow="false" trigger="click"
            popper-class="add-task-popover">
            <template #reference>
              <el-icon class="heard-icon view-table" style="margin-right: 0px;">
                <svg-icon name="chuangjian" />
              </el-icon>
            </template>
            <div class="mode-box-list">
              <div class="mode-box" v-for="(item, index) in modeData.content" :key="index"
                @click="toTaskPage1(item.value)"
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

          <el-popover v-model:visible="toolsVisible" width="auto" placement="top-end" :show-arrow="false"
            trigger="click">
            <template #reference>
              <el-icon class="heard-icon view-table" style="margin-right: 30px;">
                <svg-icon name="search" />
              </el-icon>
            </template>
            <div class="search-bg" style="width: 600px;">
              <ControlTool :toolData="taskContent.page" @toolOperate="toolOperate" ref="ControlToolRef" />
            </div>
          </el-popover>
        </div>
        <ControlPageTable :tableData="taskContent" @tableOperate="tableOperate" />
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

import TaskMode from "@/components/HomeViews/ControlViews/ControlView1/TaskView3/MainView/TaskMode.vue";
import ControlPageTable from "@/components/HomeViews/ControlViews/ControlView1/ControlPageTable.vue";
import ControlMap from "@/components/HomeViews/ControlViews/ControlView1/ControlMap.vue";
import ControlTool from "@/components/HomeViews/ControlViews/ControlView1/TaskView3/MainView/ControlTool.vue";
import { computed, reactive, watch, ref, onUnmounted, onMounted } from "vue";
import ATTACK_TYPE from "/public/json/ATTACK_TYPE.json";
import ATTACK_STATUS from "/public/json/ATTACK_STATUS.json";
import AttackDetails from "@/components/HomeViews/ControlViews/ControlView1/TaskView3/MainView/AttackDetails.vue";
import { deepClone, intTimeToDayjs } from "@/utils/commonUtil";
import DivTitle from "@/components/DivTitle.vue";
import ControlDialog from "@/components/HomeViews/ControlViews/ControlView1/TaskView3/DetailsView/ControlDialog.vue";


import { useStore } from "vuex";

const store = useStore();
const ControlToolRef = ref(null)

const taskStatusList = computed(() => store.state.controlView1.taskStatusList)
watch(taskStatusList, (value) => {
  value = value || []
  handleTaskStatus(value)
}, { deep: true })

const taskDetails = computed(() => store.state.controlView1.taskDetails)
const pageView = computed(() => store.state.controlView1.pageView)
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

watch(pageView, (val) => {
  if (val == 'main' && ControlToolRef.value) {
    ControlToolRef.value.getAttackPage()
  }
}, {
  immediate: true,
  deep: true
})


const taskContent = reactive({
  tableKey: 'attack',
  tableId: 'attack3',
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
      prop: 'execTime',
      label: '执行时间',
      width: 180,
    },
    {
      width: 180,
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
  data: [],
  row: null,
  index: -1
})

const mapData = reactive({
  attackData: [],//任务列表
  id: -1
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

//控制工具栏组件的显隐
let toolsVisible = ref(false);
//查询密钥
store.dispatch('getKeyList', taskContent.page);
//查询用户的在线状态
store.dispatch('selectUserStatus');
//imsi框的放大缩小
let imsiBox = ref(false);
let keyList = computed(() => store.state.systemConfig.keyList);
const onlineList = ref([])
const offlineList = ref([])
let selectUserStatus = computed(() => store.state.systemConfig.selectUserStatus);
watch(selectUserStatus, value => {
  value = value || []
  const list = keyList.value || []
  value.forEach(item => {
    const find = list.find(v => v?.imsi === item?.imsi)
    if (item?.status === 1) {
      const onFind = onlineList.value.find(on => on?.imsi === item?.imsi);
      if (!onFind) onlineList.value.push({ ...find, ...item })
    } else {
      const offFind = offlineList.value.find(off => off?.imsi === item?.imsi);
      if (!offFind) offlineList.value.push({ ...find, ...item })
    }
  })
})
//开启自动攻击组件
let checImsi = {};

function autoAttackModel(event, data) {
  event.preventDefault();
  checImsi = data;
  menuPopover.visible = true;

  menuPopover.left = `${event.clientX - 10}px`;
  menuPopover.top = `${event.clientY - 10}px`;
}

//自动攻击组件参数
const controlDialog = reactive({
  title: '新建任务',
  model: false,
  isEdit: true
});
//右键popover显隐
let menuPopover = reactive({
  visible: false,
  left: '0px',
  top: '0px',
});
const modeData = reactive({
  content: [
    {
      label: '注册',
      svgName: 'attack-register',
      intro: '注册介绍',
      src: '',
      value: 5
    },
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
      label: '上网',
      svgName: 'attack-online',
      intro: '上网介绍',
      src: '',
      value: 8
    }
  ]
})


const toTaskPage1 = (data) => {
  store.commit('setTaskTypeId', data)
  store.commit('setTaskDetails', '')
  store.commit('setPageView', 'details')
}

const targetList = computed(() => store.state.websocketData.targetList)

//打开快捷创建
const toTaskPage = (data) => {
  checImsi.taskTypeId = data
  checImsi.name = '快捷创建任务'
  checImsi.callerNumber = checImsi.phoneNumber
  checImsi.iaiVersion = 82
  checImsi.ueClass = 1
  checImsi.txPower = 50

  const imsi = checImsi?.imsi || ''
  const list = targetList.value || []
  if (imsi) {
    const target = list.find(target => target?.imsi === imsi)
    checImsi.imei = target?.target
  }
  store.commit('setTaskDetails', checImsi)
  controlDialog.model = true;
}

const qTimer = ref({})

qTimer.value = setInterval(() => {
  store.dispatch('selectUserStatus');
}, 5000)

onUnmounted(() => {
  if (!qTimer.value) return
  clearInterval(qTimer.value)
  qTimer.value = {}
})
</script>
<style lang="scss" scoped>
@import url('@/assets/css/vars.css');

.view-bg {
  height: 100%;
  width: 100%;
  display: flex;


  .view-left {
    width: 25%;
    height: 100%;
  }

  .view-middle {
    width: calc(59% - 20px);
    margin: 0 10px;


    .middle-upper {
      position: relative;
      height: 270px;
      width: 100%;
      margin-bottom: 10px;
      background: var(--bgColor3);
      display: flex;
      flex-direction: column;

      .view-content {
        flex: 1;
        display: flex;
        padding: 10px;
        border: 2px solid #1a3f72;

        .view-content-block {
          width: 20%;
          height: 100%;
          display: flex;
          flex-direction: column;
          transition: all .5s;

          &.imsi-box-width {
            width: 80%;
          }

          &:nth-child(1) {
            margin-right: 10px;
          }

          .content-block-title {
            margin: 0px;
            display: flex;
            justify-content: space-between;

            .imsi-expand-icon {
              font-size: 16px;
              color: #fff;
              cursor: pointer;
            }

          }

          .content-block-line {
            border: 1px solid var(--bgColor2);
            list-style: none;
            margin: 0px;
            padding: 0px;
            margin-top: 10px;
            display: flex;
            flex-wrap: wrap;
            flex: 1;
            // height: calc(100% - 10px);
            place-content: flex-start;

          }
        }
      }

    }

    .middle-below {
      position: relative;
      height: calc(100% - 280px);
      width: 129%;


      .info-box {
        position: absolute;
        bottom: 0;
        right: 0;
        width: 40%;
        height: 80%;
        border: 2px solid #1a3f72;
        z-index: 999;
        background: #FFFFFF;
        box-sizing: border-box;

        .box-heard-bg {
          height: 30px;
          background: #132D44;
          display: flex;
          align-items: center;
          justify-content: end;
        }

        .box-content-bg {
          height: calc(100% - 82px);
        }

        .box-btn-group {
          position: absolute;
          height: 52px;
          width: 100%;
          padding: 10px;
          box-sizing: border-box;
          display: flex;
          justify-content: space-evenly;
        }
      }
    }
  }

  .view-right {
    width: 16%;
    height: 100%;

    .right-upper {
      position: relative;
      height: 50%;
      width: 100%;
      margin-bottom: 10px;
    }

    .right-below {
      position: relative;
      height: 270px;
      width: 100%;
    }
  }
}
</style>
