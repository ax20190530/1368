<template>
  <div class="system-monitor-view">
    <div class="system-monitor-center">
      <DivTitle :titleName="'芯片'" />
      <el-scrollbar>
        <div class="monitor-center">
          <div
            style="border: 1px solid rgb(0, 249, 0);width: 150px;padding: 10px;box-sizing: border-box;position: absolute;left: 10px;top: 10px;">
            <div style="margin-bottom: 10px;">
              卫星信号AD/DA：{{ addaInfo.data?.ad0da0Status ? "正常" : "故障" }}
            </div>
            <div>
              终端信号AD/DA：{{ addaInfo.data?.ad1da1Status ? "正常" : "故障" }}
            </div>
          </div>
          <svg viewBox="0 0 140 80" class="monitor-center-svg"
            style="width:80%;margin:0 auto;margin-top: -15px;margin-right: 60px;transform: scaleY(1);">
            <polyline v-for="(item, index) in store.state.systemConfig[`svgLineList${workingMode}`]" :key="index"
              :points="item.point" :stroke="item.color || '#0b4b8f'" :style="{ 'marker-end': `url(${item.color})` }"
              style="stroke-width: 0.5; fill:none;">
            </polyline>
            <template v-for="(item, index) in store.state.systemConfig[`svgList${workingMode}`]" :key="index">
              <image v-if="item.value !== 'setting' && item.value !== 'antenna' && item.value !== 12"
                :href="`/svg/${item.value}.svg`" :x="item.x" :y="item.y" :width="item.width" :height="item.height"
                :transform="rotate(item, item.rotate)" filter="url(#shadown)">
              </image>
              <foreignObject v-if="item.value === 11" :width="20.5" :height="15" :x="item.x - 1" :y="item.y - 10">
                <TransServiceContent :model="workingMode" :index="item.id" />
              </foreignObject>
              <foreignObject v-if="item.value === 12" :width="20.5" :height="15" :x="item.x" :y="item.y - 10">
                <AntennaServiceContent :model="workingMode" :index="item.id" />
              </foreignObject>
            </template>

            <image :href="`/img/${item.value}.${item.imgType || 'png'}`"
              v-for="(item, index) in store.state.systemConfig[`imgList${workingMode}`]" :key="index" :x="item.x"
              :y="item.y" :width="item.width" :height="item.height" :style="item.style" />

            <text v-for="(item, index) in store.state.systemConfig[`svgTextList${workingMode}`]" :key="index"
              :x="item.text === '功放' || item.text === '天线' ? item.x - 6 : item.x" :y="item.y" :font-size="item.size"
              :fill="item.fill" :width="item.width" :height="item.height" :transform="rotate(item, item.rotate)">
              {{ item.text === '天线' ? '' : item.text }}
              <template v-if="powerData.data[item.id]">{{
                `${item.text === '功放' ? "（" + powerData.data[item.id].ip +
                  ":" +
                  powerData.data[item.id].port + '）' : ''}`
              }}
              </template>
              <template v-if="antennaData.data[item.id]">{{
                `${item.text === '天线' ? antennaData.data[item.id].ip + ":" + antennaData.data[item.id].port : ''}`
              }}
              </template>
            </text>
            <marker id="ff3939" viewBox="0 0 10 10" refX="5" refY="5" style="fill:#ff3939" orient="auto-start-reverse">
              <path d="M 0 0 L 10 5 L0 10z" />
            </marker>
            <marker id="00f900" viewBox="0 0 10 10" refX="5" refY="5" style="fill:#00f900" orient="auto-start-reverse">
              <path d="M 0 0 L 10 5 L0 10z" />
            </marker>
            <g v-for="(item, index) in workStationDetail" :key="index">
              <text :x="item.x" :y="item.y" font-size="1.5" fill="#fff" v-if="item.value !== 'networkInfoList'">
                {{ item.label }}
              </text>
              <text :x="item.x + 5" font-size="1.5" fill="#fff" :y="item.y" v-if="item.value !== 'networkInfoList'">
                {{
                  item.value === 'networkInfoList' ? '可用' : '剩余'
                }}:{{ item.value === 'cpuInfoList' ? item.unUse : standardByte(item.unUse) }}
              </text>
              <text :x="item.x + 18" font-size="1.5" fill="#fff" :y="item.y"
                v-if="item.value !== 'cpuInfoList' && item.value !== 'networkInfoList'">
                全部:{{ item.value === 'cpuInfoList' ? item.all : standardByte(item.all) }}
              </text>
            </g>
          </svg>
          <div class="monitor-center-status">
            <div class="center-status-data">
              <template v-if="chipStatus && chipStatus.length">
                <div class="center-status-cpu" :class="[`C${item.chipId}`]" v-for="(item, index) in chipStatus"
                  :key="index">
                  <h3>{{ item.chipId }}</h3>
                  <p class="chip-text">
                    <el-icon class="wendu" :style="{
                      'color': item.temperature > 60 ? 'red' : 'green'
                    }">
                      <svg-icon name="wendu" />
                    </el-icon>
                    <span>{{ item.temperature }}℃</span>
                    <el-icon class="dianya" style="color:#f3b41b">
                      <svg-icon name="dianya" />
                    </el-icon>
                    <span>{{ item.voltage.toFixed(2) }}V</span>
                  </p>
                  <div class="status-data-line">
                  </div>
                </div>
              </template>
              <template v-else>
                <h1 class="monitor-center-top" style="margin-top:20px;">
                  加载中...
                </h1>
              </template>
              <img style="transform:matrix3d(1, 0.2, 0, 0, -0.6, 0.5, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1);"
                src="@/assets/images/dianluban.png">

              <div class="status-data-block" style="left:unset;right:-250px;">
                <div class="monitor-center-bottom" style="display: flex;">
                  <template v-if="cpuDetails && cpuDetails.networkInfoList && cpuDetails.networkInfoList.length">
                    <div class="center-bottom1"
                      :style="{ width: cpuDetails.networkInfoList.length > 1 ? '50%' : '100%' }"
                      style="padding: 0px;height: unset" v-for="(item, index) in cpuDetails.networkInfoList"
                      :key="index">

                      <div class="network-tabs">
                        <span @click="chooseNetEv(index)" :class="{ 'active': chooseNet == index }">
                          {{ item.ip || '--' }}
                          {{ item.name || '--' }}
                        </span>

                      </div>
                      <span class="network-content">
                        <span>
                          <p>收：{{ standardByte(item.rxRate) || '--' }}
                            byte/s</p>
                          <p>发：{{ standardByte(item.txRate) || '--' }}
                            byte/s</p>
                        </span>
                        <span style="display: flex;justify-content: center;">
                          <span>IPAddress：</span>{{ item.ip || '--' }}
                        </span>
                        <span style="display: flex;justify-content: center;">
                          <span>MAC：</span>{{ item.mac || '--' }}
                        </span>
                      </span>


                    </div>
                  </template>
                  <template v-else>
                    加载中...
                  </template>
                </div>
              </div>
              <div class="status-data-block">
                <div class="monitor-center-bottom">
                  <div class="center-bottom1">
                    <template v-if="cpuDetails && cpuDetails.cpuInfoList && cpuDetails.cpuInfoList.length">
                      <span class="center-bottom-title">
                        <h4>CPU（平均使用率：{{ cpuDetails.cpuAverage.toFixed(2) }}%）</h4>
                      </span>
                      <div class="center-bottom-cpu">
                        <span class="cpu-list" v-for="(item, index) in cpuDetails.cpuInfoList" :key="index">
                          <el-icon class="cpu"
                            :style="{ 'color': (100 - item.idleRate) > 80 ? 'red' : (100 - item.idleRate) > 60 ? 'yellow' : 'green' }">
                            <svg-icon name="cpu" />
                          </el-icon>
                          {{ (100 - item.idleRate).toFixed(2) }}%
                        </span>
                      </div>
                    </template>
                    <template v-else>
                      <span class="center-bottom-title">
                        <h4>CPU</h4>
                      </span>
                      <span style="margin-top:20px">
                        加载中...
                      </span>
                    </template>
                  </div>
                  <div style="width: 40%;height: 100%;">
                    <div class="center-bottom1" style="height: 50%;width: 100%;">
                      <span class="center-bottom-title">
                        <h4>内存</h4>
                      </span>
                      <div class="center-bottom-common" v-if="cpuDetails && cpuDetails.memInfo">
                        <span class="memory-icon">
                          <el-icon class="neicun">
                            <svg-icon name="neicun" />
                          </el-icon>
                        </span>
                        <span class="memory-text">
                          <p>
                            <span>总值：</span><span>{{
                              standardByte(cpuDetails.memInfo.totalSize)
                            }}</span>
                          </p>
                          <p>
                            <span>剩余：</span><span>{{
                              standardByte(cpuDetails.memInfo.usedSize)
                            }}</span>
                          </p>
                        </span>
                      </div>
                      <div v-else style="margin-top:20px">
                        加载中...
                      </div>
                    </div>
                    <div class="center-bottom1" style="height: 50%;width: 100%;">
                      <span class="center-bottom-title">
                        <h4>磁盘</h4>
                      </span>
                      <div class="center-bottom-common"
                        v-if="cpuDetails && cpuDetails.diskInfoList && cpuDetails.diskInfoList.length">
                        <span class="disk-icon">
                          <el-icon class="cipan">
                            <svg-icon name="cipan" />
                          </el-icon>
                        </span>
                        <span class="disk-text">
                          <p>
                            <span>总值：</span><span>{{
                              standardByte(cpuDetails.diskInfoList[0].diskSize)
                            }}</span>
                          </p>
                          <p>
                            <span>剩余：</span><span>{{
                              standardByte(cpuDetails.diskInfoList[0].availableSize)
                            }}</span>
                          </p>
                        </span>
                      </div>
                      <div v-else style="margin-top:20px">
                        加载中...
                      </div>
                    </div>
                  </div>

                </div>
              </div>
            </div>

          </div>

        </div>
      </el-scrollbar>
    </div>
    <div class="system-monitor-right">
      <div class="monitor-right-top">
        <DivTitle :titleName="'告警日志'" />
        <el-scrollbar style="height: calc(100% - 40px);">
          <div class="default-table">
            <ul class="z-flex default-table-head">
              <li v-for="(item, index) in tableColumn" :key="index">
                {{ item.label }}
              </li>
            </ul>
            <div class="default-table-content">
              <div class="z-flex-direction default-table-content" v-for="(item, index) in warnList" :key="index">
                <ul class="z-flex">
                  <li v-for="(table, tableIndex) in tableColumn" :key="tableIndex">
                    <el-tag v-if="table.prop === 'modular'">{{
                      serviceName(item[table.prop])
                    }}
                    </el-tag>
                    <span v-else>{{ item[table.prop] }}</span>
                  </li>
                </ul>
                <p class="default-table-text">{{ item.message }}</p>
              </div>
            </div>
          </div>
        </el-scrollbar>
      </div>
      <div class="monitor-right-bottom">
        <DivTitle :titleName="'软件信息'" />
        <el-table :data="serviceStatus" class="dark-table">
          <el-table-column prop="label" label="服务名称">
            <template #default="scope">
              {{ serviceName(scope.row.appModular) }}
            </template>
          </el-table-column>
          <el-table-column prop="softStatusType" label="状态">
            <template #default="scope">
              {{ serviceState(scope.row) }}
            </template>
          </el-table-column>
          <el-table-column prop="updateTime" label="运行时长">
            <template #default="scope">
              {{ fromTime(scope) }}
            </template>
          </el-table-column>
          <el-table-column prop="tableOption" label="操作">
            <template #default="scope">
              <p class="dark-table-btn">
                <el-popconfirm title="确认重启？" confirm-button-text="确认" cancel-button-text="取消"
                  @confirm="restartService(scope.row)">
                  <template #reference>
                    <el-button>重启</el-button>
                  </template>
                </el-popconfirm>
                <el-popconfirm title="确认停止？" v-if="scope.row.softStatusType === 'RUN_STATUS'" confirm-button-text="确认"
                  cancel-button-text="取消" @confirm="stopService(scope.row)">
                  <template #reference>
                    <el-button class="danger">停止</el-button>
                  </template>
                </el-popconfirm>
                <el-popconfirm v-else title="确认启动？" confirm-button-text="确认" cancel-button-text="取消"
                  @confirm="startService(scope.row)">
                  <template #reference>

                    <el-button>启动</el-button>
                  </template>
                </el-popconfirm>
              </p>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>
<script setup>
import { reactive, ref, computed, onBeforeUnmount, watch } from "vue";
import DivTitle from "@/components/DivTitle.vue";
import { useStore } from "vuex";
import {
  restartServiceApi,
  stopServiceApi,
  startServiceApi,
  getSysConfigApi
} from '@/api/HomeViews/MaintenanceViews/SystemConfig';
import { ElMessage } from "element-plus";
import { formatMinutesAndSeconds } from "@/utils/commonUtil.js"
import TransServiceContent from "@/components/HomeViews/MaintenanceViews/SystemConfig/TransServiceContent.vue"
import AntennaServiceContent from "@/components/HomeViews/MaintenanceViews/SystemConfig/AntennaServiceContent.vue"

const dayjs = require('dayjs')

let rotate = computed(() => function (item, rotate) {
  return rotate ? `translate(${item.x + item.width / 2},${item.y + item.height / 2}) rotate(${rotate}) translate(-${item.x + item.width / 2},-${item.y + item.height / 2})` : ''
})

let serviceName = computed(() => function (item) {
  return store.state.systemConfig.serviceNameList[item]
})

let serviceState = computed(() => function (item) {
  return store.state.systemConfig.serviceStatusList[item.softStatusType]
})

//工作模式
const workingMode = computed(() => store.state.systemConfig.basicConfig.workingMode)

//多久前
let fromTime = computed(() => function (scope) {
  if (scope.row.softStatusType === 'STOP_STATUS') return '--'
  if (!scope.row.updateTime || !scope.row.startTime) return '--'
  let data = new Date(scope.row.updateTime).getTime() - new Date(scope.row.startTime).getTime();
  if (data < 0) {
    return 0
  }
  return formatMinutesAndSeconds(data / 1000);
});

const store = useStore();

onBeforeUnmount(function () {
  clearInterval(getDeviceStatusTimer);
})
let getDeviceStatusTimer;
let getWarnListTimer;
let timer = function () {

  getDeviceStatusTimer = setInterval(() => {
    //查询工作站情况
    store.dispatch('getDeviceStatus');
    //查询芯片情况
    store.dispatch('getChipStatus');
    //查询服务状态
    store.dispatch('getServiceStatus');
    //查询功放状态
    store.dispatch('getSignalChainStatus');
    //查询ADDA信息
    store.dispatch('getADDAInfo');
    //查询天线状态
    store.dispatch('getFleetAntennaStatus');
  }, 5000);

  getWarnListTimer = setInterval(() => {
    //查询告警列表
    store.dispatch('getwarnList');
  }, 60000);


  //查询工作站情况
  store.dispatch('getDeviceStatus');
  //查询芯片情况
  store.dispatch('getChipStatus');
  //查询告警列表
  store.dispatch('getwarnList');
  //查询服务状态
  store.dispatch('getServiceStatus');
  //查询功放状态
  store.dispatch('getSignalChainStatus');
  //查询ADDA信息
  store.dispatch('getADDAInfo');
  //查询天线状态
  store.dispatch('getFleetAntennaStatus');
}
timer();

let signalChainStatus = computed(() => store.state.systemConfig.signalChainStatus);
watch(signalChainStatus, value => {
  value = value || []
  powerData.data = value
})

//查询功放
let powerData = reactive({
  data: []
})

let fleetAntennaStatus = computed(() => store.state.systemConfig.fleetAntennaStatus);
watch(fleetAntennaStatus, value => {
  value = value || []
  antennaData.data = value
})

let ADDAInfo = computed(() => store.state.systemConfig.ADDAInfo);
watch(ADDAInfo, value => {
  value = value || []
  console.log(value)
  addaInfo.data = value
})

let addaInfo = reactive({
  data: ''
})

//查询功放
let antennaData = reactive({
  data: []
})

async function getBaseData() {
  await store.dispatch('getBasicConfig');
}

getBaseData();

//工作站使用情况
let workStationDetail = computed(() => store.state.systemConfig.deviceStatus.workStationDetail);
let standardByte = computed(() => function (value) {
  if (value > (1024 ** 4)) return `${(value / (1024 ** 4)).toFixed(2)}PB`
  else if (value > (1024 ** 3)) return `${(value / (1024 ** 3)).toFixed(2)}TB`
  else if (value > (1024 ** 2)) return `${(value / (1024 ** 2)).toFixed(2)}GB`
  else if (value > (1024 ** 1)) return `${(value / (1024 ** 1)).toFixed(2)}MB`
  else return value ? `${value}KB` : ''
})

//查询当前模式的设备配置情况
// store.dispatch('getSysConfig');


//cpu使用情况
let cpuDetails = computed(() => {
  return store.state.systemConfig.deviceStatus.cpuDetails
});
//更新时间
let updateTime = computed(() => dayjs(store.state.systemConfig.updateTime).format('YYYY-MM-DD HH:mm:ss'));
//芯片使用情况
let chipStatus = computed(() => store.state.systemConfig.chipStatus.filter(v => v.chipId != 'Total'));
//告警列表
let warnList = computed(() => store.state.systemConfig.warnList);
//服务列表
let serviceStatus = computed(() => store.state.systemConfig.serviceStatus);
let chooseNet = ref(0);

//选择网口
function chooseNetEv(index) {
  chooseNet.value = index;
}

//天线列表
let antennaList = reactive([{
  label: '天线A',
  number: 80,
  power: false,
  gain: 152,
  state: true
}, {
  label: '天线B',
  number: 100,
  power: true,
  gain: 25,
  state: false
}, {
  label: '天线C',
  number: 10,
  power: false,
  gain: 12,
  state: true
}])

//table格式化
let tableColumn = reactive([{
  label: '时间',
  prop: 'createTime'
}, {
  label: '模块',
  prop: 'modular'
}])

//重启服务
function restartService(row) {
  restartServiceApi(row).then(res => {
    ElMessage.success('重启任务成功')
    store.dispatch('getServiceStatus');
  }).catch(err => {
    ElMessage.error('重启任务异常')
  })
}

//停止服务
function stopService(row) {
  stopServiceApi(row).then(res => {
    ElMessage.success('停止任务成功')
    store.dispatch('getServiceStatus');
  }).catch(err => {
    ElMessage.error('停止任务异常')
  })
}

//启动服务
function startService(row) {
  startServiceApi(row).then(res => {
    ElMessage.success('启动任务成功')
    store.dispatch('getServiceStatus');
  }).catch(err => {
    ElMessage.error('启动任务异常')
  })
}

</script>

<style lang="scss">
.system-monitor-view {
  display: flex;
  flex: 1;

  ul,
  p,
  h1,
  h2,
  h3,
  h4 {
    list-style: none;
    padding: 0px;
    margin: 0px;
  }

  .z-transform {
    margin: 1px;
    width: 55%;
    height: 55%;
  }

  .system-monitor-left,
  .system-monitor-center,
  .system-monitor-right {
    display: flex;
    flex-direction: column;
    width: 400px;
    height: 100%;
  }


  .system-monitor-center {
    flex: 1;
    display: flex;
    background-color: #01172e;
    flex-direction: column;

    .monitor-center {
      flex: 1;
      display: flex;
      flex-direction: column;

      // .monitor-center-top {

      //     li {
      //         flex: 1;
      //         display: flex;
      //         flex-direction: column;
      //         align-items: center;
      //         justify-content: center;

      //         h1 {
      //             margin-bottom: 40px;
      //         }

      //         .cpu1 {
      //             font-size: 80px;
      //             margin-bottom: -80px;
      //             color: #0b4b8f;
      //         }

      //         .chip-text {
      //             font-size: 22px;
      //             line-height: 22px;
      //             margin-top: 10px;

      //             .el-icon {
      //                 margin-right: 5px;
      //             }

      //             .dianya {
      //                 color: #f3b41b;
      //             }
      //         }
      //     }
      // }

      .monitor-center-status {
        width: 100%;
        display: flex;
        justify-content: center;
        margin-top: -200px;
        position: relative;


        .center-status-data {
          width: 46%;
          position: relative;

          .status-data-line {
            height: 80px;
            width: 1px;
            border-right: 2px solid #01172e;
            position: absolute;
            right: 31px;
            top: 4px;
            z-index: -1;
          }

          .status-data-block {
            width: 450px;
            height: 200px;
            position: absolute;
            display: flex;
            left: -280px;
            bottom: -30px;
            border: 1px solid #00f900;

            .monitor-center-bottom {
              flex: 1;
              display: flex;
              flex-wrap: wrap;

              .center-bottom1 {
                padding: 6px;
                box-sizing: border-box;
                width: 60%;
                height: 50%;
                background-color: rgb(11, 75, 143, 0.7);
                display: flex;
                flex-direction: column;

                &:nth-child(1) {
                  height: 100%;
                }

                .network-tabs {
                  display: flex;
                  border-bottom: 1px solid #ccc;

                  span {
                    padding: 5px 10px;
                    background-color: #01172e;
                    cursor: pointer;

                    &:hover {
                      background-color: #132D44;
                    }

                    &.active {
                      background-color: #132D44;
                    }
                  }

                }

                .network-content {
                  display: flex;
                  flex-direction: column;
                  align-items: center;
                  justify-content: center;
                  flex: 1;

                  span {
                    &:nth-child(1) {
                      font-size: 12px;
                      font-weight: bold;
                      margin-bottom: 2px;
                    }

                    &:nth-child(2) {
                      width: 100%;
                      color: #ccc;
                      text-align: right;
                      padding-right: 2px;
                      margin-bottom: 2px;
                    }

                    &:nth-child(3),
                    &:nth-child(4) {
                      font-size: 12px;
                      width: 100%;
                      display: flex;
                      justify-content: space-between;
                    }
                  }
                }

                .center-bottom-title {
                  display: flex;
                  justify-content: space-between;
                  line-height: 12px;

                  h4 {
                    white-space: pre;
                  }

                  .update-time {
                    font-size: 12px;
                    color: #ccc;
                    font-weight: 100;
                    text-align: right;
                  }


                }

                .center-bottom-cpu {
                  flex: 1;
                  background-color: #01172e;
                  display: flex;
                  flex-wrap: wrap;
                  margin-top: 10px;

                  .cpu-list {
                    display: flex;
                    flex-direction: column;
                    align-items: center;
                    justify-content: center;
                    width: 25%;

                    .cpu {
                      font-size: 18px;
                      margin-bottom: 2px;
                    }
                  }
                }

                .center-bottom-common {
                  flex: 1;
                  display: flex;
                  align-items: center;

                  .memory-icon,
                  .disk-icon {
                    width: 50px;
                    height: 50px;
                    border-radius: 50%;
                    display: inline-block;
                    background-color: #01172e;
                    display: flex;
                    justify-content: center;
                    align-items: center;
                    margin: 0px 5px;

                    .el-icon {
                      font-size: 18px;
                      color: #0b4b8f;
                    }
                  }

                  .memory-text,
                  .disk-text {
                    font-size: 12px;

                    p {
                      width: 100%;
                      display: flex;
                      justify-content: space-between;

                      &:nth-child(1) {
                        margin-bottom: 20px;
                      }
                    }
                  }
                }
              }
            }
          }


          .center-status-cpu {
            position: absolute;
            color: #0070ff;
            background-color: rgb(1, 23, 46, 1);
            border: 1px solid #00f900;
            z-index: 1;

            .chip-text {
              white-space: nowrap;
            }

            h3 {
              text-align: center;
              margin-left: 14px;
            }

            &.CVU13P {
              top: 9%;
              left: 49%;

            }

            &.CD2000 {
              top: 19%;
              left: 20%;
            }

            &.C7045 {
              top: 32%;
              left: 83%;
            }
          }

          img {
            width: 100%;
          }


        }


      }


    }
  }

  .system-monitor-left,
  .system-monitor-center {
    margin-right: 20px;
  }

  .system-monitor-left {

    .monitor-left-top,
    .monitor-left-bottom {
      display: flex;
      flex: 1;
      background-color: #01172e;
      flex-direction: column;
    }

    .monitor-left-bottom {
      display: flex;

      .left-bottom-content {
        display: flex;
        justify-content: center;
        align-items: center;
        flex: 1;

        .left-bottom-icon {

          background-color: #132D44;
          border-radius: 50%;
          width: 150px;
          height: 150px;
          display: flex;
          justify-content: center;
          align-items: center;

          position: relative;

          .left-bottom-text {
            position: absolute;
            display: flex;
            padding-bottom: 5px;
            border-bottom: 2px solid #002e5e;


            .el-icon {
              font-size: 32px;
              margin-right: 10px;
              color: #0b4b8f;
              background-color: #132D44;
            }
          }


          .left-bottom-line {
            width: 255px;
            border-bottom: 2px solid #002e5e;
            position: absolute;
            transform: rotate(65deg);
            top: calc(50% + 17px);
          }

          .left-bottom-line1 {
            width: 255px;
            border-bottom: 2px solid #002e5e;
            position: absolute;
            transform: rotate(115deg);
            top: calc(50% + 18px);
          }
        }

        .gongzuozhan {
          color: #0b4b8f;
          font-size: 100px;
        }
      }
    }

    .monitor-left-top {
      margin-bottom: 20px;

      .monitor-config {
        display: inline-block;
        flex-direction: column;
        padding: 10px;
        flex: 1;

        li {
          display: flex;
          margin-bottom: 15px;

          .antenna-icon {
            display: flex;
            background-color: #0b4b8f;
            padding: 15px;
            margin-right: 10px;

            .el-icon {
              font-size: 62px;
            }
          }

          .antenna-line {
            display: flex;
            flex: 1;
            flex-direction: column;

            .antenna-block {
              width: 100%;
              display: flex;
              height: 32px;
              line-height: 32px;
              justify-content: space-between;

              .tianxian1 {
                font-size: 25px;
              }

              .antenna-speed {
                flex: 1;
                display: flex;
                margin: 0px 10px;

                .antenna-speed-inline {
                  background-color: aqua;
                }
              }

              .antenna-name {
                font-size: 20px;
              }
            }


          }
        }

      }

    }
  }

  .system-monitor-right {
    width: 600px;
    height: 100%;

    .monitor-right-top,
    .monitor-right-bottom {
      background-color: #01172e;
      height: 50%;
    }

    .monitor-right-top {
      margin-bottom: 20px;
      height: 50%;
    }
  }

}

@media screen and (max-width: 1680px) {
  .system-monitor-view {
    .system-monitor-right {
      width: 400px;
    }
  }

  .z-transform {
    margin: 1px;
    width: 80%;
    height: 60%;
  }
}
</style>
