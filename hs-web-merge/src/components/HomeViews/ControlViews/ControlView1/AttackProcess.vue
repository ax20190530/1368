<template>
  <DivTitle :titleName="titleName" />
  <el-switch class="lang-switch-size" size="small" v-model="langSwitch" active-text="中文" inactive-text="EN" />
  <div class="process-bg">
    <div class="process-heard">
      <div class="icon-group-bg">
        <div v-for="(item, index) in process.heardData" :key="index">
          <svg-icon class="icon-size" :name="item.icon" />
        </div>
      </div>
    </div>
    <recycle-scroller class="scrollbar-bg" ref="scrollbar" :id="`scrollbar-${taskId}`" @scroll="handleScroll"
      :items="process.sequentialData" :item-size="60" :buffer="200" :prerender="20" key-field="id" v-slot="{ item }">
      <div class="process-group">
        <div class="sequential-bg">
          <div class="sequential-item"
            :class="item.spotBeamType === 1 ? 'sequential-item-wide' : 'sequential-item-narrow'">
            <div class="sequential-line-bg" v-for="item in process.heardData" :key="item">
              <div class="sequential-line" />
            </div>
            <div class="sequential-arrow">
              <div :style="'width:' + process.intervalWidth" class="sequential-row"
                v-for="(interval, indexInterval) in process.intervalSize" :key="interval">
                <div class="sequential-col" v-if="indexInterval === item.interval">
                  <div class="line-arrow-bg">
                    <svg-icon :class="arrowClass(item.lineType, item.direction)" name="arrow-left"
                      v-if="item.direction === 0" />
                    <div class="line-arrow" :class="lineArrowClass(item.lineType, item.direction, item)" />
                    <svg-icon :class="arrowClass(item.lineType, item.direction, item)" name="arrow-right"
                      v-if="item.direction === 1" />
                    <div class="line-label">
                      <a :title="langSwitch ? item.zhMessage : item.enMessage">{{
                        langSwitch ? item.zhMessage : item.enMessage
                      }}</a>
                    </div>
                    <div class="line-step" :class="stepClass(item?.evalType)">
                      <el-icon style="margin-right: 3px;" v-if="item.step">
                        <svg-icon name="step" />
                      </el-icon>
                      <a :title="item.step">{{ item.step }} <span style="font-size: 10px;color: #d9d94a;">波束:{{ item.spotBeamId
                          }}</span></a>
                    </div>
                    <div class="line-date">
                      <a :title="item.date">{{ item.date }}</a>
                    </div>
                    <div class="line-time">
                      <a :title="item.time">{{ item.time }}</a>
                    </div>
                    <div class="line-interval">
                      <a v-if="item.signalType !== 254" :title="item.timeIntervalNum">{{
                        item.timeIntervalNum || 0
                      }}ms</a>
                      <a v-else :title="item.signalNum">X{{ item.signalNum || 0 }}</a>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </recycle-scroller>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import { computed, nextTick, onMounted, reactive, ref, watch } from "vue";
import SvgIcon from "@/components/SvgIcon/index.vue";
import { RecycleScroller } from "vue-virtual-scroller";
import {
  getAttackSignalDataByTaskId,
  getStepData,
  getTxSignalListByTaskId
} from "@/api/HomeViews/ControlViews/ControlViews1";
import { ElMessage } from "element-plus";
import { deepClone, strTimeToDayjs, utcToLocalTime } from "@/utils/commonUtil";
import SIGNAL_TYPE from "/public/json/SIGNAL_TYPE.json";
import dayjs from "dayjs";

import { useStore } from "vuex";

const store = useStore();

const props = defineProps({
  processData: Object
})
watch(() => props.processData?.query, () => {
  const tid = taskId.value || ''
  if (!tid) return
  initProcessData(tid)
}, { deep: true })

const langSwitch = ref(false)

const taskId = computed(() => props.processData?.taskId)

const txSignalData = computed(() => store.state.controlView1.txSignalData)
watch(txSignalData, value => {
  value = value || ''
  if (!value) return
  const tid = value?.taskId
  if (!tid || tid !== taskId.value) return;
  handleProcessData(0, value)
}, { deep: true })

const attackSignalData = computed(() => store.state.controlView1.attackSignalData)
watch(attackSignalData, value => {
  value = value || ''
  if (!value) return
  const tid = value?.taskId
  if (!tid || tid !== taskId.value) return;
  if (value?.signalType === 254) handleInterference(1, value)
  else handleProcessData(1, value)
}, { deep: true })

const wsStep = computed(() => store.state.controlView1.stepData)

watch(wsStep, (data) => {
  data = data || null
  if (!data) return
  const tid = data?.taskId
  if (!tid || tid !== taskId.value) return;
  process.stepData.push(data)
})

/**
 * 模式启停时候查询通道内内状态
 * @type {ComputedRef<string|*>}
 */
const runnerData = computed(() => store.state.controlView1.runnerData)
watch(runnerData, (value) => {

})

const titleName = ref('行动过程')

const scrollbar = ref()

const process = reactive({
  lock: false,
  autoRoll: true,
  intervalSize: 0,
  intervalWidth: '',
  heardData: [
    {
      name: 'terminal',
      icon: 'process-terminal'
    },
    {
      name: 'satellite',
      icon: 'process-satellite'
    }
  ],//头部样式图标
  signalData: [],
  sequentialData: [],//时序图数据
  stepData: [] //节点数据
})

//自动滚动到底部
watch(() => process.sequentialData, (value, oldValue) => {
  value = value || []
  oldValue = oldValue || []
  if (!taskId.value) return
  if (process.lock) return
  if (value.length === oldValue.length) return
  if (scrollbar.value) {
    const msgDom = document.getElementById(`scrollbar-${taskId.value}`) || {}
    if (msgDom) {
      scrollbar.value.updateVisibleItems(true)
      nextTick(() => {
        msgDom.scrollTop = msgDom.scrollHeight
      })
    }
  }
}, { deep: true })

const handleScroll = () => {
  const msgDom = document.getElementById(`scrollbar-${taskId.value}`) || {}
  const { scrollHeight, scrollTop, clientHeight } = msgDom
  const scrollBottom = scrollHeight - scrollTop - clientHeight
  if (scrollBottom > 50) process.lock = true
  else process.lock = false
}

const arrowClass = (type, direction, item) => {
  if (type === 0 && direction === 0) return 'signal-arrow-size signal-icon';
  if (type === 0 && direction === 1) return 'signal-arrow-size signal-icon';
  if (type === 1 && direction === 0) return 'attack-arrow-size attack-icon';
  if (type === 1 && direction === 1) return 'attack-arrow-size attack-icon';

}

const lineArrowClass = (type, direction, item) => {
  // console.log(item);

  if (type === 0) return 'signal-line';
  if (type === 1) return 'attack-line';
}

const stepClass = (evalType) => {
  if (evalType === 22) return 'warning-step';
  if (evalType === 23) return 'error-step';
}

const initProcessStyle = () => {
  const data = process.heardData || []
  process.intervalSize = data.length - 1
  process.intervalWidth = 100 / data.length + '%'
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

/**
 * @param type 0 SignalData 1 AttackSignalData
 * @param data
 * @returns {*[]}
 */
const generateSignalList = (type, data) => {
  data = data || []
  return data.map(item => generateSignalData(type, item))
}

const generateSignalData = (type, data) => {

  const startTime = utcToLocalTime(data.startTime)
  const dayjs = strTimeToDayjs(startTime) || null
  return {
    ...getStep(type, data?.id),
    interval: 0,
    signalType: data.signalType,
    lineType: type,
    spotBeamId: data.spotBeamId,
    direction: data?.signalDirection,
    zhMessage: SIGNAL_TYPE[data.signalType],
    enMessage: data?.signalName,
    date: dayjs ? dayjs.format('YYYY-MM-DD') : '',
    time: dayjs ? dayjs.format('HH:mm:ss.SSS') : '',
    timeIntervalNum: '',
    timeIntervalStr: '',
    spotBeamType: getSpotBeamType(data.bearType),
    timestamp: dayjs ? dayjs.valueOf() : '',
    content: ''
  };
}

const getSpotBeamType = (id) => {
  if (id === -1 || id === undefined || id === null) return null;
  if (id === 0) return 1
  if (id > 0 && id < 12) return 2
  if (id === 12) return 0
  if (id === 13 || id === 14) return 1
  if (id === 15) return 2
  return null;
}

const getStep = (type, id) => {
  const list = process.stepData || []
  const find = list.find((item) => {
    if (type === 0) return item?.signalDataId === id
    if (type === 1) return item?.attackSignalDataId === id
  })
  if (!find) return {
    step: '',
    evalType: ''
  }
  return {
    step: find?.title,
    evalType: find?.evalType
  }
}

const handleSignalData = (data) => {
  data = data || []
  let oDate = ''
  let oType = ''
  let oTimestamp = ''
  let list = []
  let num = 1
  data.forEach((item) => {
    item.id = list.length
    if (item.date && item.date === oDate) item.date = ''
    if (item.timestamp && oTimestamp) item.timeIntervalNum = item.timestamp - oTimestamp
    if (item.timestamp && oTimestamp) item.timeIntervalStr = sNumToStr(item.timestamp - oTimestamp)
    if (item.signalType === 254) item.signalNum = num++
    else num = 1
    if (item.signalType === oType && oType === 254) {
      const length = list.length - 1
      list[length].signalNum = num
      list[length].time = item.time
      list[length].timestamp = item.timestamp
    } else {
      list.push(item)
    }
    if (item.date) oDate = item.date
    if (item.signalType) oType = item.signalType
    if (item.timestamp) oTimestamp = item.timestamp
  })
  return list
}

const handleInterference = (type, data) => {
  const obj = generateSignalData(type, data);
  process.signalData.push(obj)
  const index = process.sequentialData.length - 1
  let pro = process.sequentialData[index]
  if (pro) {
    pro.signalNum++
    pro.time = obj.time
    pro.timestamp = obj.timestamp
  }
}

const handleProcessData = (type, data) => {
  const obj = generateSignalData(type, data);
  process.signalData.push(obj)
  process.sequentialData = handleSignalData(startTimeSort(process.signalData))
}

const sNumToStr = (num) => {
  if (!num) return ''
  return num / 1000
}

const startTimeSort = (data) => {
  data.sort((a, b) => {
    let timeA = new dayjs(a.timestamp).valueOf()
    let timeB = new dayjs(b.timestamp).valueOf()
    return timeA - timeB;
  })
  return data;
}

const getStepsData = (obj) => {
  obj = {
    ...obj,
    source: 0
  }
  return new Promise((resolve) => {
    getStepData(obj).then((res) => {
      process.stepData = res.data || []
    }).catch((e) => {
      console.log(e)
      ElMessage.error("根据任务ID获取结点异常")
    }).finally(() => {
      resolve()
    })
  })
}

const initProcessData = async (taskId) => {
  if (!taskId) return;
  let obj = {
    taskId: taskId
  }
  await getStepsData(obj)
  const tData = await getTxSignalData(obj)
  const aData = await getAttackSignalData(obj)

  const tgData = generateSignalList(0, deepClone(tData))
  const agData = generateSignalList(1, deepClone(aData))
  const signalData = tgData.concat(agData);
  process.signalData = signalData
  process.sequentialData = handleSignalData(startTimeSort(signalData))
  // console.log(process.sequentialData);

}

onMounted(() => {
  nextTick(() => {
    initProcessStyle()
  })
})

watch(taskId, (value) => {
  value = value || ''
  if (!value) return
  initProcessData(value)
}, { deep: true, immediate: true })

</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');

.lang-switch-size {
  position: absolute;
  right: 10px;
  top: 8px;
  z-index: 999;
}

.process-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  background: var(--bgColor3);
  box-sizing: border-box;
  padding: 10px;
  color: var(--txColor);

  .process-heard {
    display: flex;
    padding-bottom: 10px;

    .icon-group-bg {
      height: 60px;
      width: 100%;
      display: flex;
      justify-content: space-around;
    }
  }

  .scrollbar-bg {
    height: calc(100% - 70px);
  }

  .scrollbar-bg::-webkit-scrollbar {
    width: 6px;
  }

  .scrollbar-bg::-webkit-scrollbar-thumb {
    position: relative;
    display: block;
    background: rgba(144, 147, 153, 0.3);
    border-radius: inherit;
    cursor: pointer;
  }

  .scrollbar-bg::-webkit-scrollbar-thumb:hover {
    background: rgba(144, 147, 153, 0.5);
  }


  .icon-size {
    height: 60px;
    width: 60px;
    max-height: 60px;
  }

  .clock-drift {
    padding-left: 4rem;
  }

  .process-group {
    display: flex;
    height: 100%;

    .sequential-bg {
      width: 100%;
      height: 100%;

      .sequential-item-wide {
        background: rgba(0, 3, 245, 0.2);
      }

      .sequential-item-narrow {
        background: rgba(3, 124, 4, 0.2);
      }

      .sequential-item {
        height: 60px;
        display: flex;
        position: relative;
        justify-content: center;
        align-items: center;

        .sequential-line-bg {
          height: 100%;
          width: 50%;
          display: flex;
          justify-content: center;
          align-items: center;

          .sequential-line {
            height: 100%;
            width: 2px;
            background: #a8abb2;
          }
        }

        .sequential-arrow {
          position: absolute;
          width: 100%;
          height: 100%;
          display: flex;
          justify-content: center;

          .sequential-row {
            display: flex;
            justify-content: center;
            align-items: start;
          }

          .sequential-col {
            width: 95%;
            height: 60%;
          }

          .line-arrow-bg {
            position: relative;
            height: 100%;
            width: 100%;
            display: flex;
            justify-content: center;
            align-items: center;

            .line-arrow {
              width: 100%;
            }

            .signal-arrow-size {
              width: 8px;
              height: 100%;
              color: #a8abb2;
            }

            .attack-arrow-size {
              width: 10px;
              height: 100%;
              color: #a8abb2;
            }

            .signal-icon {
              color: #C55C2D;
            }

            .attack-icon {
              color: red;
            }

            .signal-line {
              border-bottom: 2px solid #C55C2D;
            }

            .attack-line {
              border-bottom: 4px solid red;
            }

          }

          .line-label {
            position: absolute;
            width: 75%;
            left: 50%;
            top: 20%;
            text-align: center;
            transform: translate(-50%, -50%);
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
          }

          .line-step {
            position: absolute;
            width: 75%;
            left: 50%;
            bottom: -25%;
            text-align: center;
            transform: translate(-50%, -50%);
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            color: #67C23A;
            display: flex;
            justify-content: center;
            align-items: center;
            font-weight: 600;
          }

          .line-date {
            position: absolute;
            width: 50%;
            left: 0;
            top: 40%;
            transform: translate(-110%, -100%);
            text-align: right;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
          }

          .line-time {
            position: absolute;
            width: 50%;
            left: 0;
            top: 50%;
            transform: translate(-110%, -20%);
            text-align: right;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
          }

          .line-interval {
            position: absolute;
            width: 30%;
            right: 0;
            top: 50%;
            transform: translate(115%, -50%);
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
          }
        }
      }
    }
  }

  :deep(.el-scrollbar__view) {
    height: inherit;
  }

  :deep(.el-timeline-item) {
    height: 40px;
  }

  :deep(.el-timeline-item__content) {
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}

.warning-step {
  color: #E6A23C !important;
}

.error-step {
  color: #f30202 !important;
}
</style>
