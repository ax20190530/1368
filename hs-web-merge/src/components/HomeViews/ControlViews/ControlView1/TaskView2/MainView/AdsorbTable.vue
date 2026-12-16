<template>
  <CommonTable :tableData="adsorbContent" @tableOperate="tableOperate" />
  <div class="mode-box-list1" v-show="modeData.visible"
    v-elHidden="{ class: ['mode-box-list1'], cb: () => { modeData.visible = false } }"
    :style="{ 'left': modeData.x + 'px', 'top': modeData.y + 'px' }">
    <div class="mode-box" v-for="(item, index) in modeData.content" :key="index" @click="toTaskPage(item.value)"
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
        <span class="mode-box-label">{{ item.label }}</span>
      </div>
    </div>
  </div>
  <ControlDialog :controlDialog="controlDialog" />
</template>
<script setup>
import { computed, onMounted, reactive, watch } from "vue";
import { getPoint, getPointsBearing, getPointsDistance, lonLatToDMS } from "@/utils/turfUtil";
import CommonTable from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/MainView/CommonTable.vue"

import ADSORB_STATUS from "/public/json/ADSORB_STATUS.json"
import IMPORTANT_LEVEL from "/public/json/IMPORTANT_LEVEL.json"
import UE_CLASS from "/public/json/UE_CLASS.json"

import { useStore } from "vuex";
import dayjs from "dayjs";
import { getAdsorbListApi } from "@/api/HomeViews/ControlViews/ControlViews1";
import ControlDialog from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/DetailsView/ControlDialog.vue";
import { getDeviceLocation } from "@/api/HomeViews/SituationalViews/SituationalViews1";
import { ElMessage } from "element-plus";

const store = useStore();

const runnerData = computed(() => store.state.controlView1.runnerData)
watch(runnerData, (value) => {
  value = value || null
  const { status } = value
  if (status === 0) adsorbContent.data = []
})

const adsorbData = computed(() => store.state.controlView1.adsorbData)
watch(adsorbData, (value) => {
  adsorbContent.data = value || []
})

const targetList = computed(() => store.state.websocketData.targetList)

//新建任务弹出框
const controlDialog = reactive({
  title: '新建任务',
  model: false,
  isEdit: true
})

const deviceLocation = reactive({
  longitude: '',
  latitude: ''
})

const modeData = reactive({
  visible: false,
  x: 0,
  y: 0,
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
      svgName: 'attack-disconnect',
      intro: '待机干扰介绍',
      src: '',
      value: 16
    }
  ]
})

const toTaskPage = (data) => {
  checkRow.taskTypeId = data;
  checkRow.name = '快捷创建任务';
  checkRow.txPower = 50;
  checkRow.taskTypeId = data;
  const imsi = checkRow?.imsi || ''
  const list = targetList.value || []
  if (imsi) {
    const target = list.find(target => target?.imsi === imsi)
    checkRow.bearType = bearToBeam(target?.bearType)
    checkRow.lDownFreq = target?.lDownFreq
  }
  store.commit('setTaskDetails', checkRow)
  controlDialog.model = true;
}

const bearToBeam = (type) => {
  if (type === '') return ""
  if (type === 0) return 13
  if (type > 0 && type < 12) return 15
  if (type === 12) return ""
  if (type === 13 || type === 14) return "13"
  if (type === 15) return 15
  if (type > 15) return ""
}

//表格操作
let checkRow;

function tableOperate(type, data) {
  switch (type) {
    case "contextMenu":
      // store.commit('setTaskTypeId', data)
      checkRow = data.row;
      modeData.visible = true;
      modeData.x = data.x - 10;
      modeData.y = data.y - 10;
      // controlDialog.model = true;
      break;

  }

}

const adsorbContent = reactive({
  tableKey: 'adsorb',
  tableName: '目标态势',
  _noCheckRowMenu: true,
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
      width: 160,
      prop: 'imei',
      label: 'IMEI'
    },
    {
      width: 110,
      prop: 'ueClassLabel',
      label: '终端类型',
      format: (row) => {
        return `<span>${UE_CLASS[row?.ueClass] || ''}<span>`
      }
    },
    {
      width: 110,
      prop: 'position',
      label: '位置',
      format: (row) => {
        return `<span>${lonLatToDMS([row.longitude, row.latitude]) || ''}<span>`
      }
    },
    {
      width: 110,
      prop: 'distance',
      label: '距离（km）',
      format: (row) => {
        return `<span>${adsorbDistance(row.longitude, row.latitude) || ''}<span>`
      }
    },
    {
      width: 90,
      prop: 'azimuth',
      label: '方位角',
      format: (row) => {
        return `<span>${adsorbAzimuth(row.longitude, row.latitude) || ''}<span>`
      }
    },
    {
      width: 110,
      prop: 'reportStatusLabel',
      label: '通讯状态',
      format: (row) => {
        return `<span>${ADSORB_STATUS[row?.status] || ''}<span>`
      }
    },
    {
      width: 90,
      prop: 'time',
      label: '通讯时长',//添加通信时长
      // format: (row) => {
      //   return `<span>${ADSORB_STATUS[row?.status] || ''}<span>`
      // }
    },
    {
      prop: 'statusLabel',
      label: '状态',
      format: (row) => {
        return `<span>${row?.status === 0 || row?.status === 8 ? '未吸附' : row?.status === 1 ? '吸附中' : '已吸附'}<span>`
      }
    },
    {
      width: 80,
      prop: 'spotBeamId',
      label: '波束号'
    },
    {
      width: 110,
      prop: 'importantLeveLabel',
      label: '严控等级',
      format: (row) => {
        return `<span>${IMPORTANT_LEVEL[row?.importantLevel]}<span>`
      }
    },
    {
      width: 180,
      prop: 'updateTime',
      label: '更新时间',
      format: function (row) {
        return `<span>${row?.updateTime ? dayjs(new Date(row.updateTime)).format('YYYY-MM-DD HH:mm:ss') : ''}</span>`
      }
    }
  ],
  data: []
})

const getLocation = () => {
  getDeviceLocation().then((res) => {
    const data = res.data || null
    if (!data) ElMessage.error("暂无设备位置信息：getDeviceLocation")
    deviceLocation.longitude = data?.longitude || ''
    deviceLocation.latitude = data?.latitude || ''
  }).catch((e) => {
    console.log(e)
    ElMessage.error("获取设备位置信息异常：getDeviceLocation")
  })
}

const getAdsorbList = () => {
  getAdsorbListApi().then((res) => {
    adsorbContent.data = res?.data || []
  })
}

const adsorbDistance = (longitude, latitude) => {
  if (!longitude || !latitude || !deviceLocation.latitude || !deviceLocation.latitude) return;
  return getPointsDistance([deviceLocation.longitude, deviceLocation.latitude], [longitude, latitude], 'kilometers')
}

const adsorbAzimuth = (longitude, latitude) => {
  if (!longitude || !latitude || !deviceLocation.latitude || !deviceLocation.latitude) return;
  return getPointsBearing([deviceLocation.longitude, deviceLocation.latitude], [longitude, latitude], true);
}

const initView = () => {
  getAdsorbList()
  getLocation()
}


onMounted(() => {
  initView()
})
</script>
<style scoped lang="scss"></style>