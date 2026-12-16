<template>
  <div class="view-bg">
    <div class="view-left">
      <div class="view-heard">
        <el-icon class="heard-icon view-table" @click="exportTableData">
          <svg-icon name="daochu"/>
        </el-icon>
      </div>
      <PageTable :loading="loading" :tableData="dataContent" @tableOperate="tableOperate"/>
      <DivTableMenu :option="tableMenuOption" @close="tableMenuOption.visible = false">
        <div class="table-menu-line" @click="openFootMap">
          <el-icon>
            <svg-icon name="zuji"/>
          </el-icon>
          <p>足迹</p>
        </div>
        <div class="table-menu-line" @click="openAddControl" :class="{'disabled':!checkRow.imsi && !checkRow.imei }">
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
        <addControl :visible="addControlOption.visible" @reloadTable="MsgToolViewRef.queryPageList()"
                    @close="addControlOption.visible = false"
                    :data="addControlOption.data"/>
      </template>


    </div>
    <div class="view-right">
      <div class="right-upper">
        <div class="upper-left">
          <div class="view-heard">

          </div>
          <MsgToolView :pageInfo="dataContent.page" @tableData="tableData" ref="MsgToolViewRef"/>
        </div>
        <div class="upper-right">
          <div class="view-heard">

          </div>
          <MsgAttribute :loading="rowLoading" :tableRow="dataContent.tableRow"/>
        </div>
      </div>
      <div class="right-below">
        <div class="view-heard">

        </div>
        <MsgContentView :loading="rowLoading" :tableRow="dataContent.tableRow" @setLoading="(l) => rowLoading = l"/>
      </div>
    </div>
  </div>
</template>
<script setup>
import PageTable from "@/components/HomeViews/PageTable.vue"
import MsgToolView from "@/components/HomeViews/NewspaperViews/MsgTool.vue"
import MsgAttribute from "@/components/HomeViews/NewspaperViews/MsgAttribute.vue"
import MsgContentView from "@/components/HomeViews/NewspaperViews/MsgContent.vue"
import SIGNAL_TYPE from "/public/json/SERVICE_CODE.json"
import {reactive, ref, computed} from "vue";
import {convertLatLon, utcToLocalTime1} from "@/utils/commonUtil";
import {downloadMessage} from '@/api/HomeViews/NewspaperViews/NewspaperViews.js'
import {ElMessage} from "element-plus";
import dayjs from "dayjs";
import {useStore} from "vuex";
import DivTableMenu from '@/components/DivTableMenu.vue'
import footprintMap from '@/components/HomeViews/SituationalViews/footprintMap.vue'
import addControl from '@/components/HomeViews/ControlViews/ControlView2/addControl.vue'
import {lonLatToDMS} from "@/utils/turfUtil";

const store = useStore();
store.dispatch("getSatelliteList");
//所有卫星
const satelliteList = computed(() => store.state.systemConfig.satelliteList)
let loading = ref(false);
let rowLoading = ref(false);

const dataContent = reactive({
  tableKey: 'message',
  tableName: '报文阅览',
  selectable: true,
  columns: [
    {
      width: 180,
      prop: 'startTime',
      label: '开始时间',
      format: function (row) {
        return `<span>${row?.startTime ? utcToLocalTime1(row.startTime) : ''}</span>`
      }
    },
    {
      width: 120,
      prop: 'serviceLabel',
      label: '业务类型'
    },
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
      width: 80,
      prop: 'spotBeamId',
      label: '波束号'
    },
    {
      width: 240,
      prop: 'fileNo',
      label: '文件编号',
      dataType: 'link'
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
      prop: 'endTime',
      label: '结束时间',
      width: 180,
      format: function (row) {
        return `<span>${row?.endTime ? utcToLocalTime1(row.endTime) : ''}</span>`
      }
    },
    {
      prop: 'voiceDuration',
      label: '持续时间',
      width: 110
    },
    {
      width: 180,
      prop: 'createTime',
      label: '创建时间'
    }
  ],
  data: [],
  tableRow: null,
  page: {
    currentPage: 1,
    pageSize: 23,
    layout: 'total,prev,pager,next',
    total: 0
  }
})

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
let MsgToolViewRef = ref();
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


//导出日志
function exportTableData() {
  if (!checkTableData.length) {
    ElMessage.info("请选择要导出的报文");
    return;
  }
  downloadMessage(checkTableData.map(v => {
    return {
      serviceCode: v.serviceCode,
      id: v.id
    }
  })).then(res => {
    let blob = res;
    if (!blob) return;
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `${dayjs(new Date()).format('YYYY-MM-DD HH:mm:ss')}.zip`;
    document.body.appendChild(a);
    a.click();
    a.remove();
    window.URL.revokeObjectURL(url);

  })
}

let checkTableData = [];
let checkRow = reactive({});
const tableOperate = (type, content) => {
  if (content.co) {
    if (type === 'tableRow') {
      let key = content.key
      let data = content.data
      if (key === 'message') {
        dataContent.tableRow = data
        rowLoading.value = true
        setTimeout(() => {
          rowLoading.value = false
        }, 500)
      }
      if (content.co.property == "fileNo") {
        //下载单个文件
        checkTableData = [data];
        exportTableData();
      }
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


  if (type == 'tableSelection') {
    checkTableData = content;
  }
}

const handleTableData = (data) => {
  data = data || []
  data.forEach(item => {
    item.serviceLabel = SIGNAL_TYPE[item.serviceCode]
    if (item.latitude && item.longitude) item.position = convertLatLon(item.latitude, item.longitude)
  })
  return data
}

const tableData = (data) => {
  dataContent.data = handleTableData(data.records)
  dataContent.page.pageSize = data.size
  dataContent.page.total = data.total
}

</script>

<style lang="scss" scoped>
@import url('@/assets/css/vars.css');

.view-bg {
  width: 100%;
  height: 100%;
  display: flex;

  .view-left {
    width: calc(60% - 10px);
    height: 100%;
    margin-right: 10px;
    position: relative;
  }

  .view-right {
    width: 40%;

    .right-upper {
      width: 100%;
      height: 60%;
      display: flex;

      .upper-left {
        width: 50%;
        height: 100%;
        background: var(--bgColor3);
        position: relative;
      }

      .upper-right {
        width: calc(50% - 10px);
        height: 100%;
        margin-left: 10px;
        background: var(--bgColor3);
        position: relative;
      }
    }

    .right-below {
      width: 100%;
      height: calc(40% - 10px);
      background: var(--bgColor3);
      margin-top: 10px;
      position: relative;
    }
  }
}
</style>