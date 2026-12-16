<template>
  <div class="main-dark-table" style="height: 100%;" v-loading="commonTableLoading">
    <CommonTable :tableData="dataContent" @tableOperate="tableOperate" />
  </div>
  <ul v-if="dataContent.show" class="context-menu context-menu-key"
    :style="{ top: `${dataContent.y - 5}px`, left: `${dataContent.x - 5}px` }">
    <li @click="editTableRow">
      <el-icon style="margin-top:-3px;margin-right:14px">
        <svg-icon name="edit" />
      </el-icon>
      <span>通道配置</span>
    </li>
    <el-popconfirm title="确认删除吗？" confirm-button-text="确认" cancel-button-text="取消" @confirm="deleteTableRow">
      <template #reference>
        <li style="border-bottom: 0px">
          <el-icon style="font-size:24px;margin-top:-6px;margin-left:-2px">
            <svg-icon name="shanchu" />
          </el-icon>
          <span>关闭通道</span>
        </li>
      </template>
    </el-popconfirm>
  </ul>
  <el-dialog width="300" draggable v-model="editChannel.model" destroy-on-close title="编辑通道">
    <el-form :model="editChannel.form" label-position="left" ref="formRef" :rules="formRules">
      <el-form-item label="通道号" prop="channalNo" label-width="90px" v-if="editChannel.type === 1">
        {{ editChannel.form.channalNo }}
      </el-form-item>
      <el-form-item label="波束类型" prop="bearType" label-width="90px">
        {{ editChannel.form.bearLabel }}
      </el-form-item>
      <el-form-item label="中心频率" prop="frequency" label-width="90px" required>
        <el-input v-model.number="editChannel.form.frequency" placeholder="请输入" />
      </el-form-item>
      <el-form-item label="倒谱" prop="daopu" label-width="90px">
        <el-switch v-model="editChannel.form.daopu"></el-switch>
      </el-form-item>
      <el-form-item label="增益" prop="gain" label-width="90px" required>
        <el-input v-model.number="editChannel.form.gain" placeholder="请输入" />
      </el-form-item>
    </el-form>
    <el-form-item>
      <div class="button-end">
        <el-button @click="editChannel.model = false">取消</el-button>
        <el-button id="SituationalConfirm" type="primary" @click="saveChannel(formRef)">保存</el-button>
      </div>
    </el-form-item>
  </el-dialog>
</template>
<script setup>
import CommonTable from "@/components/HomeViews/SituationalViews/CommonTable.vue"
import { computed, onMounted, reactive, watch, ref } from "vue";
import {
  deepClone,
  strToInt,
} from "@/utils/commonUtil.js";
import { ElMessage } from "element-plus";
import { commandControlChannel } from "@/api/Kafka/Kafka";
import { getTargetList } from "@/api/HomeViews/SituationalViews/SituationalViews1";
import { handleChannelData, handleControlChannelData } from "@/utils/HomeViews/SituationalViewsUtil";
import SvgIcon from "@/components/SvgIcon/index.vue";

import { useStore } from "vuex";

const store = useStore();
const commonTableLoading = ref(false)
const dataContent = reactive({
  tableNameVisible: false,
  tableKey: 'channel',
  tableName: '控守通道',
  currentRow: true,
  class: 'situational-table',
  columns: [
    {
      width: 80,
      align: 'center',
      prop: 'channalNo',
      label: '通道号'
    },
    {
      width: 100,
      align: 'center',
      prop: 'bearLabel',
      label: '通道类型'
    },
    {
      width: 150,
      align: 'center',
      prop: 'frequency',
      label: '频率'
    },
    {
      width: 150,
      align: 'center',
      prop: 'sigAmp',
      label: '幅度'
    },
    // {
    //   prop: 'gain',
    //   align: 'center',
    //   label: '增益'
    // },
    {
      width: 80,
      align: 'center',
      prop: 'spotBeamId',
      label: '波束号'
    },
    // {
    //   align: 'center',
    //   prop: 'T7',
    //   label: '信噪比'
    // },
    {
      align: 'center',
      prop: 'errBitRateLabel',
      label: '误码率'
    },
    {
      align: 'center',
      prop: 'errFECRateLabel',
      label: '误帧率'
    },
    {
      align: 'center',
      prop: 'fecNum',
      label: '帧计数'
    }
  ],
  stripe: false,
  data: [],
  oData: [],
  show: false,
  x: 0,
  y: 0,
  tableRow: null
})


watch(() => store.state.systemConfig.collectDataList?.channelList, (value) => {
  value = value || []
  const data = handleChannelData(value)
  dataContent.data = data
  dataContent.oData = deepClone(data)
}, { deep: true })

const channelList = computed(() => store.state.websocketData.channelList)
const usedChannelSet = new Set()
const usedChannelSet2 = new Set()
watch(channelList, (value) => {
  value = value || []
  if (value.length === 0) return;
  // commonTableLoading.value = true
  dataContent.data = handleControlChannelData(value, deepClone(dataContent.oData))

  if (dataContent.data.length) {
    commonTableLoading.value = false
  }
  dataContent.data.forEach((t) => {
    if (t.bearLabel == '前向区域' && t.frequency) {
      if (!usedChannelSet.has(t.channalNo)) {
        usedChannelSet.add(t.channalNo)
      }

    }
    if (t.bearLabel == '前向窄点' && t.frequency) {
      if (!usedChannelSet2.has(t.channalNo)) {
        usedChannelSet2.add(t.channalNo)
      }

    }
  })
  const forwards = dataContent.data.filter(t => t.bearLabel == '前向区域')
  const reverses = dataContent.data.filter(t => t.bearLabel == '前向窄点')
  const unusedChannels = forwards.filter(t => !usedChannelSet.has(t.channalNo))
  const unusedChannels2 = reverses.filter(t => !usedChannelSet2.has(t.channalNo))
  const forwardFre = forwards.map(t => t.frequency).filter(t => t != null)
  const reverseFre = reverses.map(t => t.frequency).filter(t => t != null)
  let maxValue = []

  if (!unusedChannels.length && forwards.length) {
    const max = forwards.reduce((max, current) =>
      current.errBitRate > max.errBitRate ? current : max
    )
    maxValue.push(max)
  }
  if (!unusedChannels2.length && reverses.length) {
    const max = reverses.reduce((max, current) =>
      current.errBitRate > max.errBitRate ? current : max
    )
    maxValue.push(max)
  }

  sessionStorage.setItem("unusedParams", JSON.stringify({ fres: forwardFre.concat(reverseFre), channels: unusedChannels.concat(unusedChannels2, maxValue) }))
}, {
  immediate: true,
  // deep: true
})


const mapData = reactive({
  mapName: '态势地图',
  satelliteLocation: [],
  channelData: [],
  infoData: [],
  targetData: []
})

//监听回车
const keyDown = (e) => {
  if (e.key === 'Enter' || e.keyCode === 13) {
    let dom = document.getElementById('SituationalConfirm');
    if (!dom) return
    dom.click();
    let btnDom = document.getElementsByClassName('el-popconfirm__action');
    btnDom[0].childNodes[1].click();
  }
}

function initEv() {
  window.addEventListener("keydown", keyDown)
}

initEv();

//表单校验方式
let formRef = ref();
let formRules = reactive({
  frequency: [
    { required: true, message: '请输入中心频率', trigger: ['blur', 'change'] },
    { validator: checkFrequency, trigger: ['blur', 'change'] }
  ],
  gain: [
    { required: true, message: '请输入增益', trigger: ['blur', 'change'] },
    { validator: checkGain, trigger: ['blur', 'change'] }
  ]
})

//校验中心频率
function checkFrequency(rule, value, callback) {
  if (!value) {
    return callback(new Error('请输入中心频率'));
  }
  if (typeof value != 'number') {
    return callback(new Error('请输入正确的中心频率'));
  }
  if (value % 1 !== 0) {
    return callback(new Error('中心频率需为正整数'));
  }
  let form = editChannel.form;
  if (form.bearLabel === '全球波束' || form.bearLabel === '前向区域') {
    if (value < 1525000000 || value > 1559000000) {
      return callback(new Error(`${form.bearLabel}范围为（1525000000-1559000000）`));
    }
  }
  if (form.bearLabel === '返向区域' && (value < 1626500000 || value > 1660500000)) {
    return callback(new Error('返向区域范围为（1626500000 - 1660500000）'));
  }
  return callback();
}

//校验增益
function checkGain(rule, value, callback) {
  if (typeof value != 'number') {
    return callback(new Error('请输入正确的增益'));
  }
  if (value % 1 != 0) {
    return callback(new Error('增益需为正整数'));
  }
  if (value < 0 || value > 255) {
    return callback(new Error('增益范围为（0-255）'));
  }
  return callback();
}


const editChannel = reactive({
  model: false,
  type: 0,
  check: false,
  form: {
    channalNo: '',
    frequency: '',
    daopu: false,
    gain: '',
    ADChannalNo: '',
    beamId: '',
    bearType: '',
    bearLabel: '',
    bearTypeId: ''
  }
})

//控守模式
let spotBeamControlMode = computed(() => store.state.systemConfig.spotBeamControlMode);

const tableOperate = (type, content) => {
  if (type === 'common') {
    dataContent.show = content.show
    return
  }
  if (type === 'contextMenu') {
    if (spotBeamControlMode.value) {
      ElMessage.warning("自动控守模式，禁止修改通道配置")
      return;
    }
    dataContent.show = content.show
    dataContent.x = content.x
    dataContent.y = content.y
    dataContent.tableRow = content.row
  }
}

const editTableRow = () => {
  dataContent.show = false
  editChannel.type = 1
  editChannel.form.channalNo = dataContent.tableRow.channalNo
  editChannel.form.frequency = dataContent.tableRow.frequency
  editChannel.form.daopu = dataContent.tableRow.daopu
  editChannel.form.gain = dataContent.tableRow.gain === 0 ? 0 : dataContent.tableRow.gain || '';
  editChannel.form.ADChannalNo = dataContent.tableRow.ADChannalNo
  editChannel.form.beamId = dataContent.tableRow.spotBeamId
  editChannel.form.bearType = dataContent.tableRow.bearType
  editChannel.form.bearLabel = dataContent.tableRow.bearLabel
  editChannel.form.bearTypeId = dataContent.tableRow.bearTypeId
  editChannel.model = true
}

const deleteTableRow = () => {
  dataContent.show = false
  let row = dataContent.tableRow
  if (row === null) return;
  const channalNo = row.channalNo
  let obj = {
    channalNo: channalNo,
    frequency: 0,
    daopu: 0,
    gain: 0,
    ADChannalNo: 0,
    beamId: 0,
    bearType: row.bearTypeId,
    priority: 3
  }
  commandControlChannel(obj)
}

const saveChannel = (form) => {
  form.validate((valid) => {
    if (valid) {
      let obj = {
        channalNo: editChannel.form.channalNo === 0 ? 0 : editChannel.form.channalNo || -1,
        frequency: strToInt(editChannel.form.frequency),
        daopu: editChannel.form.daopu ? 1 : 0,
        gain: editChannel.form.gain || 10,
        ADChannalNo: 0,
        beamId: editChannel.form.beamId || 0,
        bearType: editChannel.form.bearTypeId,
        priority: 3
      }
      if (editChannel.form.bearTypeId > -1) commandControlChannel(obj)
      editChannel.model = false
    }
  })

}

const getTargetData = () => {
  getTargetList().then((res) => {
    store.commit('setTargetList', res?.data)
  }).catch((e) => {
    console.log(e)
    ElMessage.error("获取目标数据错误")
  })
}

onMounted(() => {
  store.dispatch('getSelectFPGAProcessInfoVOList')
  getTargetData()
})

</script>

<style scoped lang="scss">
.context-menu {
  position: fixed;
  background-color: var(--bgColor2);
  color: var(--txColor);
  list-style: none;
  padding: 0;
  margin: 0;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  z-index: 999;

  border: 2px solid rgb(0, 49, 101);
  border-bottom: 2px solid rgb(0, 49, 101);
}

.context-menu li {
  cursor: pointer;
  transition: all .8s;

  .el-icon {
    font-size: 18px;
    float: left;
    margin-right: 10px;
  }
}

.context-menu li:hover {
  background-color: var(--bgColor3);
}

.button-end {
  display: flex;
  width: 100%;
  justify-content: end;
}
</style>
