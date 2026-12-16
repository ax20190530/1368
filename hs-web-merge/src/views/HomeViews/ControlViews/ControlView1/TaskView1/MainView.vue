<template>
  <div class="view-bg">
    <TaskMode @openDrawer="openDrawer"/>
    <div class="channel-group-bg">
      <div class="channel-bg"
           v-for="item in attackDialog.attackList" :key="item">
        <div class="border-style" :class="item?.taskId ? 'active-style':''">
          <DivTitle :titleName="`攻击通道-${item?.channelNo}`"/>
          <div class="channel-heard">
            <el-button
                v-if="item?.taskDetails?.taskTypeId === 1 || !item?.taskId"
                plain
                size="small"
                @click="editTask(item?.taskDetails,item?.channelNo)">侦察参数
            </el-button>
            <el-button
                v-if="item?.taskId"
                plain
                size="small"
                @click="controlOperate('details',item?.taskId,item?.channelNo)">查看详情
            </el-button>
            <el-button
                v-if="item?.taskId && item?.taskDetails?.taskTypeId === 1"
                plain
                size="small"
                @click="freeChannel(item?.channelNo)">结束侦察
            </el-button>
            <el-button
                v-if="(item?.taskDetails?.status === 4 || item?.taskDetails?.status === 6) && item?.taskDetails?.taskTypeId !== 1"
                plain
                type="danger"
                @click="controlOperate('rest',item?.taskId,item?.channelNo)"
                size="small">复位
            </el-button>
            <el-button
                v-if="item?.taskId && item.taskDetails?.status !== 5 || item?.taskDetails?.taskTypeId === 1"
                :disabled="item.taskDetails?.status === 4 || item.taskDetails?.status === 6"
                plain
                @click="controlOperate('preform',item?.taskId,item?.channelNo)"
                size="small">开启攻击
            </el-button>
            <el-button
                v-if="item?.taskDetails?.status === 5 && item?.taskDetails?.taskTypeId !== 1"
                plain
                type="danger"
                @click="controlOperate('abort',item?.taskId,item?.channelNo)"
                size="small">终止攻击
            </el-button>
          </div>
          <div class="task-info-bg">
            <el-scrollbar>
              <el-descriptions size="small" border :column="2">
                <el-descriptions-item min-width="85">
                  <template #label>
                    <div style="display: flex;align-items: center;justify-content: space-between;">
                      <span>IMSI:</span>
                      <div class="light" :class="showStatus(item?.iLamplight)"/>
                    </div>
                  </template>
                  <DivSpan :spanContent="item.taskDetails?.imsi"/>
                </el-descriptions-item>
                <el-descriptions-item label="波束号:" min-width="85">
                  <DivSpan :spanContent="item.taskDetails?.spotBeamId ? item.taskDetails?.spotBeamId.toString() : null"/>
                </el-descriptions-item>
                <el-descriptions-item min-width="85">
                  <template #label>
                    <div style="display: flex;align-items: center;justify-content: space-between;">
                      <span>tBcnid:</span>
                      <div class="light" :class="showStatus(item?.tLamplight)"/>
                    </div>
                  </template>
                  <DivSpan :spanContent="item.taskDetails?.tbcnid"/>
                </el-descriptions-item>
                <el-descriptions-item label="终端状态:" min-width="85">
                  <DivSpan :spanContent="USER_STATUS[item.targetData?.userStatus]"/>
                </el-descriptions-item>
                <el-descriptions-item label="工作模式:" min-width="85">
                  <!--                TODO:需要动态展示-->
                  <!--                <DivSpan :spanContent="handleShowFreq(item?.taskId)"/>-->
                </el-descriptions-item>
                <el-descriptions-item label="发射频率:" min-width="85">
                  <DivSpan :spanContent="attackList[item?.channelNo]?.frequency || '--'"/>
                </el-descriptions-item>
              </el-descriptions>
            </el-scrollbar>
          </div>
          <div class="process-bg">
            <AttackProcess :processData="item.processData"/>
          </div>
        </div>
      </div>
    </div>
  </div>
  <div>
    <el-drawer class="full-drawer-bg" destroy-on-close v-model="settingDrawer.model" size="60%"
               :close-on-press-escape="false" :show-close="false">
      <div class="drawer-close" @click="settingDrawer.model = false" title="关闭抽屉">
        <el-icon style="transform: rotate(-90deg)">
          <svg-icon name="expand"/>
        </el-icon>
      </div>
      <component :is="settingDrawer.component" @componentOperate="componentOperate"/>
    </el-drawer>
  </div>
  <ControlDialog :controlDialog="controlDialog" @componentOperate="componentOperate"/>
</template>

<script setup>
import TaskMode from "@/components/HomeViews/ControlViews/ControlView1/TaskView1/MainView/TaskMode.vue";
import SvgIcon from "@/components/SvgIcon/index.vue";
import ControlDialog from "@/components/HomeViews/ControlViews/ControlView1/TaskView1/DetailsView/ControlDialog.vue";
import {computed, onMounted, reactive, ref, shallowRef, watch} from "vue";
import AttackDetails from "@/components/HomeViews/ControlViews/ControlView1/TaskView1/MainView/AttackDetails.vue";
import SituationMap from "@/components/HomeViews/ControlViews/ControlView1/TaskView1/MainView/SituationMap.vue";
import TaskList from "@/components/HomeViews/ControlViews/ControlView1/TaskView1/MainView/TaskList.vue";
import USER_STATUS from "../../../../../../public/json/USER_STATUS.json";
import AttackProcess from "@/components/HomeViews/ControlViews/ControlView1/AttackProcess.vue";
import DivTitle from "@/components/DivTitle.vue";
import DivSpan from "@/components/DivSpan.vue";
import {ElButton, ElMessage} from "element-plus";
import {
  executeTask,
  getAttackChannelApi, restTask, suspendTask,
  updateAttackChannelApi
} from "@/api/HomeViews/ControlViews/ControlViews1";
import {deepClone} from "@/utils/commonUtil";
import {isEmpty} from "@/utils/ChecksUtils";

import {useStore} from "vuex";
import {getTargetList} from "@/api/HomeViews/SituationalViews/SituationalViews1";

const store = useStore();

const attackChannel = computed(() => store.state.websocketData.attackChannel)
watch(attackChannel, (value) => {
  value = value || []
  value.forEach(item => {
    handleAttackChannel(item)
  })
  if (value.length !== 0) attackDialog.attackList = deepClone(value)
})

const attackList = computed(() => store.state.controlView1.attackList)

const targetList = computed(() => store.state.websocketData.targetList)
watch(targetList, (value) => {
  value = value || []
  handleTargetData(value)
}, {deep: true})

//新建任务弹出框
const controlDialog = reactive({
  title: '新建任务',
  model: false,
  isEdit: true,
  taskDetails: '',
  channelNo:''
})

const settingDrawer = reactive({
  model: false,
  size: '',
  component: null
})

let taskId = ref('');

const attackDialog = reactive({
  model: false,
  taskIds: [],
  attackList: [
    {
      channelNo: 0,
      taskDetails: '',
      targetData: '',
      processData: {
        taskId: '',
        query: 0
      }
    },
    {
      channelNo: 1,
      taskDetails: '',
      targetData: '',
      processData: {
        taskId: '',
        query: 0
      }
    },
    {
      channelNo: 2,
      taskDetails: '',
      targetData: '',
      processData: {
        taskId: '',
        query: 0
      }
    },
    {
      channelNo: 3,
      taskDetails: '',
      targetData: '',
      processData: {
        taskId: '',
        query: 0
      }
    }
  ]
})

const showStatus = (data) => {
  let str = ''
  if (data) str = 'green'
  return str;
}

const handleTaskStatus = (data) => {
  data = data || []
  let list = attackDialog.attackList || []
  let change = false
  list.forEach(item => {
    const taskId = item?.taskId || ''
    if (!taskId) return
    const obj = data.find(d => d?.taskId === taskId)
    if (!obj) return;
    item.taskDetails.status = obj.status
    change = true
  })
  if (change) attackDialog.attackList = list
}

const getChannelNo = (taskId) => {
  const list = attackDialog.attackList || []
  const find = list.find((item => item?.taskId === taskId))
  if (find) return find?.channelNo
  return null
}

const openDrawer = (type) => {
  switch (type) {
    case 'task':
      settingDrawer.model = true
      settingDrawer.size = '30%'
      settingDrawer.component = shallowRef(AttackDetails)
      break;
    case 'map':
      settingDrawer.model = true
      settingDrawer.size = '30%'
      settingDrawer.component = shallowRef(SituationMap)
      break;
    case 'list':
      settingDrawer.model = true
      settingDrawer.size = '60%'
      settingDrawer.component = shallowRef(TaskList)
      break;
    case 'interdict':
      let list = attackDialog.attackList || []
      list = list.filter(item => item?.taskId);
      if (list.length > 0){
        ElMessage.warning('通道正在被使用，无法进行区域阻断')
        return
      }
      controlDialog.model = true
      controlDialog.taskDetails = { taskTypeId: 3 }
      break;
  }
}

const editTask = (details,channelNo) => {
  if (details)controlDialog.title = '编辑任务'
  controlDialog.taskDetails = details || ''
  controlDialog.channelNo = channelNo === 0 ? 0 : channelNo || ''
  controlDialog.model = true
}

const controlOperate = async (type, taskId, channelNo) => {
  if (isEmpty(taskId) || isEmpty(channelNo)) return
  let obj = {
    taskId: taskId
  }
  switch (type) {
    case 'details':
      store.commit('setTaskId', taskId)
      store.commit('setPageView', 'details')
      break;
    case 'preform':
      obj.taskTypeId = 2
      executeTask(obj).then((res) => {
        attackDialog.attackList[channelNo].taskDetails = res?.data
        ElMessage.success('开始执行任务')
      }).catch(() => {
        ElMessage.error('开始执行任务异常')
      })
      break;
    case 'rest':
      restTask(obj).then((res) => {
        // store.commit('setTaskDetails', res.data)
      }).catch(() => {
        ElMessage.error('复位任务异常')
      })
      break;
    case 'abort':
      suspendTask(obj).then((res) => {
        attackDialog.attackList[channelNo].taskDetails = res?.data
        ElMessage.success('开始终止任务')
      }).catch(() => {
        ElMessage.error('开始终止任务异常')
      })
      break;
  }
}

const handleTargetData = (data) => {
  data = data || []
  const list = attackDialog.attackList || []
  list.forEach((item) => {
    let {imsi,tbcnid} = item?.taskDetails || {}
    tbcnid = tbcnid || ""
    if (!imsi) return
    const tList = data.filter(t => t.imsi === imsi)
    if (tList.length > 0) {
      const targetData = tList[0]
      item.targetData = targetData
      item.iLamplight = true
      item.tLamplight = tbcnid.includes(targetData?.signalTbcnid || targetData?.userTbcnid)
    }else {
      item.iLamplight = false
      item.tLamplight = false
    }
  })
}

const componentOperate = (type, content) => {
  switch (type) {
    case 'list':
      updateAttackChannelApi(content).then(() => {
      }).catch(() => {
        ElMessage.error('载入行动异常')
      })
      break;
    case 'save':
      settingDrawer.model = false
      setTimeout(() => {
        openDrawer('list')
      }, 300)
      break;
  }
}

const freeChannel = (channelNo) => {
  if (isEmpty(channelNo)) return
  updateAttackChannelApi({channelNo}).then(() => {
  }).catch(() => {
    ElMessage.error('结束侦察异常')
  })
}

const handleAttackChannel = (obj) => {
  if (obj?.taskDetails) {
    if (!obj?.taskId) {
      obj.targetData = ''
      obj.taskDetails = ''
      obj.processData = null
    } else {
      obj.processData = {taskId: obj?.taskId}
    }
  }
  return obj;
}

const getAttackChannel = () => {
  getAttackChannelApi().then((res) => {
    const list = res?.data || []
    list.forEach(item => {
      handleAttackChannel(item)
    })
    if (list.length !== 0) attackDialog.attackList = deepClone(list)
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

onMounted(() => {
  getAttackChannel()
  getAllTarget()
})

</script>

<style lang="scss" scoped>
.channel-group-bg {
  display: flex;
  height: 100%;

  .channel-bg {
    width: 25%;
    padding: 3px;
    box-sizing: border-box;
    position: relative;

    .border-style{
      height: calc(100% - 4px);
      border: 2px solid transparent;
    }

    .active-style{
      border: 2px solid #00F7FF;
    }

    .task-info-bg {
      height: 100px;
    }

    .process-bg {
      height: calc(100% - 143px);
      position: relative;
    }
  }
}

.channel-heard {
  position: absolute;
  top: 5px;
  left: 0;
  width: calc(100% - 5px);
  height: 40px;
  display: flex;
  justify-content: end;
  align-items: center;
  padding-right: 12px;
  box-sizing: border-box;
}

.view-bg {
  height: 100%;
  width: 100%;
  position: relative;
  border: 2px solid #1a3f72;
  background: var(--bgColor3);
  box-sizing: border-box;
}

.drawer-close {
  width: 10px;
  height: 100px;
  background: var(--bgColor2);
  display: flex;
  justify-content: center;
  align-items: center;
  position: absolute;
  top: 50%;
  transform: translate(0, -50%);
  cursor: pointer;
  z-index: 999;
}

.drawer-close:hover {
  transition: all 2s;
  background: var(--btnColor1);
}

.drawer-close:active {
  transition: all .3s;
  background: var(--borderBgColor);
}

.light {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  position: relative;
  background: radial-gradient(circle at center, rgba(255, 255, 255, 0.3) 5%, rgba(0, 0, 0, 0.8) 80%);
  box-shadow: inset 0 2px 6px rgba(0, 0, 0, 0.6),
  0 0 10px rgba(255, 255, 255, 0.1);
  z-index: 999;
}

/* 高光效果 */
.light::before {
  content: "";
  position: absolute;
  top: 3px;
  left: 3px;
  width: 3px;
  height: 3px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.6);
  box-shadow: 0 0 8px rgba(255, 255, 255, 0.3);
}

/* 绿色灯光效果 */
.green {
  background: radial-gradient(circle at center, #00ff00 5%, rgba(1, 23, 46, 0.8) 90%);
  box-shadow: 0 0 20px #00ff00, inset 0 2px 6px rgba(1, 23, 46, 0.6);
  animation: breath-green 1.5s infinite alternate ease-in-out;
}

@keyframes breath-green {
  0% {
    box-shadow: 0 0 10px rgba(0, 255, 0, 0.5), inset 0 2px 6px rgba(0, 0, 0, 0.6);
    opacity: 0.8;
  }
  100% {
    box-shadow: 0 0 15px rgba(0, 255, 0, 1), inset 0 2px 6px rgba(0, 0, 0, 0.6);
    opacity: 1;
  }
}
</style>