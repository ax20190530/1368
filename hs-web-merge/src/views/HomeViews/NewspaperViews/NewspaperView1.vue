<template>
  <div class="view-bg">
    <div class="view-left">
      <div class="view-left-top" :class="{ 'open': searchVisible }">
        <SignalTool :pageInfo="serachOption.data" :searchVisible="searchVisible" @openDetail="searchVisible = true"
                    @tableData="tableData" :tableIndex="tableIndex"/>
        <span class="search-open-btn" @click="searchVisible = !searchVisible">
          <el-icon :style="{ 'transform': searchVisible ? 'rotate(180deg)' : 'rotate(0deg)' }">
            <svg-icon name="expand"/>
          </el-icon>
        </span>
      </div>
      <div class="view-left-bottom" :class="{ 'open': searchVisible }">
        <DivTabTitle :titleList="titleList" @titleIndex="setTitleIndex"/>
        <PageTable v-if="tableIndex === 0" :tableData="dataContent" @tableOperate="tableOperate"/>
        <PageTable v-if="tableIndex === 1" :tableData="passagewaySignal" @tableOperate="passagewaySignalOperate"/>
      </div>
      <DivTableMenu :option="tableMenuOption" @close="tableMenuOption.visible = false">
        <div class="table-menu-line" @click="openFootMap">
          <el-icon style="margin-right: 5px;">
            <svg-icon name="zuji"/>
          </el-icon>
          <p>足迹</p>
        </div>
      </DivTableMenu>
      <template v-if="footprintMapOption.visible">
        <footprintMap :visible="footprintMapOption.visible" @close="footprintMapOption.visible = false"
                      :data="footprintMapOption.data"/>
      </template>
    </div>
    <div class="view-right-drawer" :class="{ 'open': openDrawer }">
      <DivTitle :titleName="'详细信息'"/>
      <el-icon class="icon-close"
               @click="()=>{openDrawer = false;detailData.data = '';if(tableIndex === 0)dataContent.tableRow = '';if(tableIndex === 1)passagewaySignal.tableRow = '';}">
        <svg-icon name="close"/>
      </el-icon>
      <div class="table-data-detail">
        <el-scrollbar>
          <template v-for="(value, key) in detailData.data">
            <p v-if="excludeDetailKeys.list.indexOf(key) < 0">
              <span>{{ detailKeys(key) }}：</span>
              <span v-if="key == 'signalDirection'">
                {{ value === 0 ? "前向" : "返向" }}
              </span>
              <span v-else-if="key == 'startTime'">
                {{ value ? utcToLocalTime(value) : '--' }}
              </span>
              <span v-else-if="key == 'uwType'">
                {{ value == 0 ? 'FBB/LBB' : value == 1 ? 'SBB' : '' }}
              </span>
              <span v-else-if="key == 'bearType'">
                {{ loadValueList(detailData.data) }}
              </span>
              <span v-else-if="key == 'importanceLevel'">
                {{ importantLevelFormat(value) }}
              </span>
              <span v-else-if="key == 'callDirection'">
                {{ callDirectionFormat(value) }}
              </span>
              <span v-else-if="key == 'userStatus'">
                {{ userStatusFormat(value) }}
              </span>
              <span v-else-if="key == 'ueClass'">
                {{ ueClassFormat(value) }}
              </span>
              <span v-else-if="key == 'cipherFlag'">
                {{ cipherFlagFormat(value) }}
              </span>
              <span v-else-if="key == 'csCallType'">
                {{ csCallTypeFormat(value) }}
              </span>
              <span v-else-if="key == 'satelliteId'">
                {{ satelliteFormat(value) }}
              </span>

              <span v-else>
                {{ value }}
              </span>
            </p>
          </template>
        </el-scrollbar>
      </div>
    </div>
  </div>
</template>
<script setup>
import {onMounted, reactive, ref, computed} from "vue";
import PageTable from "@/components/HomeViews/PageTable.vue";
import SignalTool from "@/components/HomeViews/NewspaperViews/SignalTool.vue";
import SIGNAL_TYPE from "/public/json/SIGNAL_TYPE.json";
import {utcToLocalTime} from "@/utils/commonUtil";
import DivTabTitle from "@/components/DivTabTitle.vue";
import DivTitle from "@/components/DivTitle.vue";
import {useStore} from "vuex";
import {lonLatToDMS} from "@/utils/turfUtil";
import SIGNAL_DIRECTION from "../../../../public/json/SIGNAL_DIRECTION.json";
import UE_CLASS from "/public/json/UE_CLASS.json";
import IMPORTANT_LEVEL from "/public/json/IMPORTANT_LEVEL.json"
import CALL_DIRECTION from "/public/json/CALL_DIRECTION.json"
import USER_STATUS from "/public/json/USER_STATUS.json";
import DivTableMenu from '@/components/DivTableMenu.vue'
import footprintMap from '@/components/HomeViews/SituationalViews/footprintMap.vue'

const store = useStore();

store.dispatch("getSatelliteList");
//所有卫星
const satelliteList = computed(() => store.state.systemConfig.satelliteList)

let ueClassFormat = computed(() => (ueClass) => {
  return ueClass != undefined ? UE_CLASS[ueClass] : '--'
})

let importantLevelFormat = computed(() => (importantLevel) => {
  return importantLevel != undefined ? IMPORTANT_LEVEL[importantLevel] : '--'
})

let callDirectionFormat = computed(() => (callDirection) => {
  return callDirection != undefined ? CALL_DIRECTION[callDirection] : '--'
})

let userStatusFormat = computed(() => (userStatus) => {
  return userStatus != undefined ? USER_STATUS[userStatus] || '--' : '--'
})

let cipherFlagFormat = computed(() => (cipherFlag) => {
  return cipherFlag == 0 ? '明终端' : cipherFlag === 1 ? '密终端' : '未知'
})

let csCallTypeMenu = ['4kbits-speech', '3pt1khz-audio', 'udi-isdn', 'rdi-isdn'];
let csCallTypeFormat = computed(() => (cipherFlag) => {
  if (cipherFlag < 0) {
    return '';
  }
  return csCallTypeMenu[Number(cipherFlag)]
})

let satelliteFormat = computed(() => (satelliteId) => {
  let satellite = satelliteList.value.filter(v => v.satelliteId === satelliteId);
  return `${satellite.length ? satellite[0].noradId : '--'}`
})

const titleList = reactive([{
  titleName: '侦察信令'
}, {
  titleName: '通讯信令'
}])

let searchVisible = ref(false);

//表格tab
let tableIndex = ref(0);

function setTitleIndex(index) {
  if (tableIndex.value == index) {
    return;
  }
  openDrawer.value = false;
  tableIndex.value = index;
  tableData(index);
}

//detail映射key
let detailKeys = computed(() => function (key) {
  return detailKeysData[key] || key;
})

//排除detail的key
let excludeDetailKeys = reactive({
  list: ["signalType", "signalName", "imeisv", "uwEncodeType", "dataLen", "systemType", "modemNo", "serialnum", "cpolarity", "cnDomainId", "publicKeyIndex", "publicKey", "registerCause", "callerSubAddr", "calledSubAddr", "pdcpHeaderComp", "startValue", "activationTime", "protInitNum", "integrityProtAlgo", "cipheringAlgo", "authParaRand", "authParaAutn", "authParaAutn", "authParaAutn", "authParaAutn", "authParaAutn", "cipherKeySn", "authRespPara", "ciphKeySeqNum", "receiveNum", "readFlag", "readUserId", "cdownFreq"]
})

let openDrawer = ref(false);

let detailKeysData = reactive({
  id: "ID",
  taskId: "任务ID",
  startTime: "时间",
  signalTypeLabel: "信令",
  signalDirection: "方向",
  imsi: "IMSI",
  ptmsi: "PTMSI",
  tbcnid: "tBCnid",
  imei: "IMEI",
  spotBeamId: "波束号",
  lupFreq: "上行频率",
  ldownFreq: "下行频率",
  callerNumber: "主叫号码",
  calledNumber: "被叫号码",
  position: "位置",
  pdpAddress: "IP地址",
  userId: "用户ID",
  tmsi: 'TMSI',
  spotBeamType: '波束类型',
  bearType: '载荷类型',
  uwType: 'UW类型',
  data: "数据",
  createTime: "创建时间",
  satelliteId: '卫星编号',
  registerRef: '注册参考号',
  signalBcnid: '信令BCnid',
  signalTbcnid: '信令TBCnid',
  userBcnid: '用户BCnid',
  newSignalTbcnid: '新信令TBCnid',
  newFwdFreq: '新前向频点',
  newFwdBearType: '新前向载荷类型',
  newRetBearType: '新返向载荷类型',
  newSpotBeamType: '新波束类型',
  newSpotBeamId: '新波束号',
  ueClass: '终端类型',
  callDirection: '呼叫方向',
  csCallType: '呼叫类型',
  longitude: '经度',
  latitude: '纬度',
  importanceLevel: '严控等级',
  userStatus: '用户状态',
  bUserName: '用户名',
  lDownFreq: '下行频率',
  lUpFreq: '上行频率',
  lai: 'LAI',
  rai: 'RAI',
  cipherFlag: '明密终端',
  userTbcnid: '用户tBCnid',
  originalData: '原始信息',
  buserDescription: '目标描述'
})


const dataContent = reactive({
  tableKey: 'signalling',
  tableName: '',
  tableNameVisible: false,
  columns: [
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
      prop: 'signalDirectionLabel',
      label: '方向',
      format: function (row) {
        return `<span>${SIGNAL_DIRECTION[row?.signalDirection] || ''}<span>`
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
      width: 110,
      prop: 'signalTbcnid',
      label: '信令tBCnid',
      format: (row) => {
        return `<span>${row?.signalTbcnid || ''}<span>`
      }
    },
    {
      width: 110,
      prop: 'userTbcnid',
      label: '用户tBCnid',
      format: (row) => {
        return `<span>${row?.userTbcnid || ''}<span>`
      }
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
      label: '位置',
      format: function (row) {
        return `<span>${lonLatToDMS([row.longitude, row.latitude])}<span>`
      }
    },
    {
      prop: 'pdpAddress',
      label: 'IP地址'
    },
    {
      width: 80,
      prop: 'userId',
      label: '用户ID'
    },
    {
      width: 80,
      prop: 'taskId',
      label: '任务ID'
    }
  ],
  data: [],
  tableRow: '',
  page: {
    pageIndex: 0,
    currentPage: 1,
    pageSize: 20,
    layout: 'total,prev,pager,next',
    total: 0
  }
})

//格式化载荷
store.dispatch('getBearTypeList');
let loadValueList = computed(() => function (row) {
  if (!row.signalDirection && row.signalDirection != 0) {
    return '';
  }
  let list = row.signalDirection == 0 ? store.state.systemConfig.bearForward : store.state.systemConfig.bearReverse;
  list = list.filter(v => row.bearType == v.bearId);
  let str = list.length > 0 ? list[0].bearName : '';
  return str;
})

//格式化SpotBeamType
const getSpotBeamType = (id) => {
  if (id === -1 || id === undefined || id === null) return null;
  if (id === 0) return 1
  if (id > 0 && id < 12) return 2
  if (id === 12) return 0
  if (id === 13 || id === 14) return 1
  if (id === 15) return 2
  return null;
}


//通道信令
const passagewaySignal = reactive({
  tableKey: 'passagewaySignal',
  tableName: '',
  tableNameVisible: false,
  columns: [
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
      prop: 'signalDirectionLabel',
      label: '方向',
      format: function (row) {
        return `<span>${SIGNAL_DIRECTION[row?.signalDirection] || ''}<span>`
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
      width: 110,
      prop: 'signalTbcnid',
      label: '信令tBCnid',
      format: (row) => {
        return `<span>${row?.signalTbcnid || ''}<span>`
      }
    },
    {
      width: 110,
      prop: 'userTbcnid',
      label: '用户tBCnid',
      format: (row) => {
        return `<span>${row?.userTbcnid || ''}<span>`
      }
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
      label: '上行频点'
    },
    {
      width: 130,
      prop: 'lDownFreq',
      label: '下行频点'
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
      label: '位置',
      format: function (row) {
        return `<span>${lonLatToDMS([row.longitude, row.latitude])}<span>`
      }
    },
    // {
    //   prop: 'longitude',
    //   label: '经度'
    // },
    // {
    //   prop: 'latitude',
    //   label: '纬度'
    // },
    {
      prop: 'pdpAddress',
      label: 'IP地址'
    },
    {
      width: 80,
      prop: 'userId',
      label: '用户ID'
    },
    {
      width: 80,
      prop: 'taskId',
      label: '任务ID'
    }
  ],
  data: [],
  tableRow: '',
  page: {
    pageIndex: 1,
    currentPage: 1,
    pageSize: 20,
    layout: 'total,prev,pager,next',
    total: 0
  }
})

let detailData = reactive({
  data: {}
})

//表格右键操作
let tableMenuOption = reactive({
  visible: false,
  left: 0,
  top: 0
})

//展示足迹
let footprintMapOption = reactive({
  data: {},
  visible: false,
})
let checkRow;

function openFootMap() {
  footprintMapOption.data = checkRow;
  footprintMapOption.visible = true
}


const tableOperate = (type, content) => {
  if (type === 'tableRow') {
    if (detailData.data.id && content.data.id === detailData.data.id) {
      detailData.data = {}
      openDrawer.value = false;
      dataContent.tableRow = '';
      return;
    }
    openDrawer.value = true;
    detailData.data = content.data;
    let key = content.key
    let data = content.data
    if (key === 'signalling') {
      dataContent.tableRow = data
    }
  }

  if (type == "rowContextMenu") {
    checkRow = content[0];
    checkRow.imsiList = checkRow.imsi ? [checkRow.imsi] : [];
    checkRow.imeiList = checkRow.imei ? [checkRow.imei] : [];
    tableMenuOption.visible = true;
    tableMenuOption.left = content[2].x + 'px';
    tableMenuOption.top = content[2].y + 'px';
  }
}

//通道信令操作
const passagewaySignalOperate = (type, content) => {
  if (type === 'tableRow') {
    if (detailData.data.id && content.data.id === detailData.data.id) {
      detailData.data = {}
      openDrawer.value = false;
      passagewaySignal.tableRow = '';
      return;
    }
    openDrawer.value = true;
    detailData.data = content.data;
    let key = content.key
    let data = content.data
    if (key === 'passagewaySignal') {
      passagewaySignal.tableRow = data
    }
  }
  if (type == "rowContextMenu") {
    checkRow = content[0];
    checkRow.imsiList = checkRow.imsi ? [checkRow.imsi] : [];
    checkRow.imeiList = checkRow.imei ? [checkRow.imei] : [];
    tableMenuOption.visible = true;
    tableMenuOption.left = content[2].x + 'px';
    tableMenuOption.top = content[2].y + 'px';
  }
}

//查询条件
let serachOption = reactive({
  data: {}
});

function getTable() {
  serachOption.data = dataContent.page;

}

const tableData = (data) => {
  if (tableIndex.value == 0) {
    dataContent.data = data.records
    dataContent.page.total = data.total
    serachOption.data = dataContent.page;
  } else {
    passagewaySignal.data = data.records
    passagewaySignal.page.total = data.total
    serachOption.data = passagewaySignal.page;
  }
}

onMounted(function () {
  getTable();
})

</script>

<style lang="scss" scoped>
@import url('@/assets/css/vars.css');

.view-bg {
  width: 100%;
  height: 100%;
  display: flex;
  position: relative;
  overflow: hidden;

  .view-right-drawer {
    height: calc(100% + 10px);
    width: 300px;
    background-color: var(--bgColor3);
    position: absolute;
    top: 0px;
    right: -320px;
    // right: 0px;
    z-index: 99;
    border-left: 1px solid var(--borderBgColor);
    transition: all .2s;

    .icon-close {
      font-size: 22px;
      font-weight: bold;
      position: absolute;
      right: 0px;
      top: 0px;
      padding: 5px;

      &:hover {
        background-color: var(--bgColor2);
        cursor: pointer;
      }
    }

    &.open {
      right: 0px;
    }

    .table-data-detail {
      width: 100%;
      height: calc(100% - 40px);
      padding: 10px 20px;
      font-size: 14px;
      box-sizing: border-box;

      p {
        span {
          &:nth-child(1) {
            width: 120px;
            font-weight: bold;
            color: var(--bgColor2);
          }
        }
      }
    }
  }

  .view-left {
    width: calc(100%);

    .view-left-top {

      height: 85px;
      background: var(--bgColor3);
      position: relative;
      transition: all 0.1s;

      .search-open-btn {
        width: 30px;
        background-color: var(--bgColor2);
        position: absolute;
        bottom: -7px;
        left: calc(50% - 55px);
        padding: 1px 40px;
        display: flex;
        justify-content: center;
        z-index: 99;
        cursor: pointer;
      }

      &.open {
        height: 240px;
      }
    }

    .view-left-bottom {
      margin-top: 7px;
      height: calc(100% - 85px);
      position: relative;
      transition: all 0.1s;

      &.open {
        height: calc(100% - 240px);
      }

      .view-heard {
        position: absolute;
        top: 0;
        right: 0;
        left: unset;
        width: 50%;
        height: 30px;
        display: flex;
        justify-content: end;

        .view-heard-search {
          padding-top: 1px;
        }

        .el-icon {
          height: 30px;
          width: 30px;
          right: 30px;
          cursor: pointer;

          &:hover {
            background-color: #1a3f72;
          }
        }
      }
    }
  }

  .view-right {
    width: 25%;

    .right-upper {
      height: 520px;
      background: var(--bgColor3);
    }

    .right-below {
      height: calc(100% - 530px);
      margin-top: 10px;
      background: var(--bgColor3);
    }
  }
}
</style>