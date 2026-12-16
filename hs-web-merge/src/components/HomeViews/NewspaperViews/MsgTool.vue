<template>
  <DivTitle :titleName="titleName"/>
  <div class="tool-bg">
    <el-scrollbar>
      <div class="search-bg">
        <div class="search-title">查询条件</div>
        <div class="search-content">
          <el-form>
            <el-form-item label="开始时间:" label-width="90">
              <el-date-picker v-model="formTool.startTime" value-format="YYYY-MM-DD HH:mm:ss" type="datetimerange"
                              range-separator="到" start-placeholder="开始时间" end-placeholder="结束时间"/>
            </el-form-item>
            <el-form-item label="IMSI:" label-width="90">
              <el-input placeholder="请输入" v-model="formTool.imsi" clearable/>
            </el-form-item>
            <el-form-item label="PTMSI:" label-width="90">
              <el-input placeholder="请输入" v-model="formTool.ptmsi" clearable/>
            </el-form-item>
            <el-form-item label="持续时间:" label-width="90">
              <div class="form-duration">
                <el-input placeholder="请输入" v-model="formTool.startDuration" clearable/>
                <el-text class="duration-font">-</el-text>
                <el-input placeholder="请输入" v-model="formTool.endDuration" clearable/>
                <el-select class="duration-select" v-model="formTool.timeUnit">
                  <el-option label="秒" value="s"/>
                  <el-option label="分" value="m"/>
                  <el-option label="时" value="h"/>
                </el-select>
              </div>
            </el-form-item>
            <el-form-item label="报文类型:" label-width="90">
              <el-tag class="tag" :type="msgType.voice ? '' : 'info'" @click="msgType.voice = !msgType.voice">话音
              </el-tag>
              <el-tag class="tag" :type="msgType.ipData ? '' : 'info'" @click="msgType.ipData = !msgType.ipData">IP数据
              </el-tag>
              <el-tag class="tag" :type="msgType.shortMsg ? '' : 'info'"
                      @click="msgType.shortMsg = !msgType.shortMsg">短消息
              </el-tag>
              <el-tag class="tag" :type="msgType.unKnow ? '' : 'info'" @click="msgType.unKnow = !msgType.unKnow">未知
              </el-tag>
            </el-form-item>
            <el-form-item label="呼叫类型:" label-width="90">
              <el-tag class="tag" :type="callDirectionType.called ? '' : 'info'"
                      @click="callDirectionType.called = !callDirectionType.called">呼入
              </el-tag>
              <el-tag class="tag" :type="callDirectionType.caller ? '' : 'info'"
                      @click="callDirectionType.caller = !callDirectionType.caller">呼出
              </el-tag>
              <el-tag class="tag" :type="callDirectionType.unKnow ? '' : 'info'"
                      @click="callDirectionType.unKnow = !callDirectionType.unKnow">未知
              </el-tag>
            </el-form-item>
            <el-form-item label="波束号:" label-width="90">
              <el-select filterable style="width: 100%;" v-model="formTool.spotBeamIdList" multiple placeholder="请选择"
                         collapse-tags callapse-tags-tooltip :max-collapse-tags="3">
                <el-option v-for="item in spotBeamIdSearchList.list" :value="item" :label="item" :key="item"/>
              </el-select>
            </el-form-item>
            <el-form-item label="对方号码:" label-width="90">
              <el-input placeholder="请输入" v-model="formTool.calledNumber" clearable/>
            </el-form-item>
            <el-form-item label="用户号码:" label-width="90">
              <el-input placeholder="请输入" v-model="formTool.callerNumber" clearable/>
            </el-form-item>
            <el-form-item label="IMEI:" label-width="90">
              <el-input placeholder="请输入" v-model="formTool.imei" clearable/>
            </el-form-item>
            <el-form-item label="IP地址:" label-width="90">
              <el-input placeholder="请输入" v-model="formTool.pdpAddress" clearable/>
            </el-form-item>
          </el-form>
          <el-button class="resetting-btn" @click="clearQuery">重置</el-button>
          <el-button class="search-btn" type="primary" @click="queryPageList">查询</el-button>
        </div>
      </div>
    </el-scrollbar>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {onMounted, onUnmounted, reactive, ref, watch} from "vue";
import {getMessagePage, getSignalSpotBeamIdList2} from "@/api/HomeViews/NewspaperViews/NewspaperViews";
import {intTimeToDayjs, strToInt} from "@/utils/commonUtil";
import {ElMessage} from "element-plus";

const emits = defineEmits(['tableData'])

const props = defineProps({
  pageInfo: Object
})

watch(() => props.pageInfo.currentPage, (value, oldValue) => {
  getMessageList()
})

let showMessage = ref(false);
const formTool = reactive({
  loading: false,
  imsi: '',
  spotBeamIdList: [],
  ptmsi: '',
  startTime: null,
  startDuration: '',
  endDuration: '',
  timeUnit: 's',
  serviceCode: [],
  callDirection: [],
  callerNumber: '',
  calledNumber: '',
  imei: '',
  pdpAddress: ''
})

const titleName = ref('工具栏')

const msgType = reactive({
  voice: false,//话音
  ipData: false,//Ip数据
  shortMsg: false,//短消息
  unKnow: false//未知
})

const callDirectionType = reactive({
  called: false,//呼入
  caller: false,//呼出
  unKnow: false//未知
})

const getDurationTime = (duration) => {
  if (duration === '' || duration === null) return 0;
  let unit = formTool.timeUnit
  duration = strToInt(duration) || 0
  if (unit === 's') return duration;
  if (unit === 'm') return duration * 60;
  if (unit === 'h') return duration * 60 * 60;
}

const getServiceCodeList = () => {
  let list = []
  if (msgType.voice) {
    list.push(1)
    list.push(2)
    list.push(3)
    list.push(4)
    list.push(8)
  }
  if (msgType.ipData) list.push(5)
  if (msgType.shortMsg) {
    list.push(6)
    list.push(7)
  }
  if (msgType.unKnow) list.push(0)
  return list;
}

const getCallDirectionList = () => {
  let list = []
  if (callDirectionType.called) list.push(0)
  if (callDirectionType.caller) list.push(1)
  if (callDirectionType.unKnow) list.push(2)
  return list;
}

const clearQuery = () => {
  msgType.voice = false
  msgType.ipData = false
  msgType.shortMsg = false
  msgType.unKnow = false

  callDirectionType.called = false
  callDirectionType.caller = false
  callDirectionType.unKnow = false

  formTool.imsi = ''
  formTool.spotBeamIdList = [];
  const nowDate = new Date().getTime()
  const beforeDate = nowDate - 24 * 60 * 60 * 1000
  formTool.startTime = [intTimeToDayjs(beforeDate), intTimeToDayjs(nowDate)]
  formTool.startDuration = ''
  formTool.endDuration = ''
  formTool.timeUnit = 's'
  formTool.serviceCode = []
  formTool.callDirection = []
  formTool.callerNumber = ''
  formTool.calledNumber = ''
  formTool.imei = ''
  formTool.pdpAddress = ''
  getMessageList()
}

const queryPageList = () => {
  showMessage.value = true;
  getMessageList()
}

defineExpose({
  queryPageList
})


const getMessageList = () => {
  formTool.loading = true
  let obj = {
    pageNum: props.pageInfo.currentPage,
    pageSize: props.pageInfo.pageSize,
    imsi: formTool.imsi,
    spotBeamIdList: formTool.spotBeamIdList,
    ptmsi: formTool.ptmsi,
    startTime: formTool.startTime ? formTool.startTime[0] : '',
    endTime: formTool.startTime ? formTool.startTime[1] : '',
    startDuration: getDurationTime(formTool.startDuration),
    endDuration: getDurationTime(formTool.endDuration),
    serviceCode: getServiceCodeList(),
    callDirection: getCallDirectionList(),
    callerNumber: formTool.callerNumber,
    calledNumber: formTool.calledNumber,
    imei: formTool.imei,
    pdpAddress: formTool.pdpAddress
  }
  getMessagePage(obj).then((res) => {
    const data = res.data
    emits('tableData', data)
    showMessage.value && ElMessage.success("查询报文成功")
  }).catch((e) => {
    showMessage.value && ElMessage.error("查询报文失败")
  }).finally(() => {
    formTool.loading = false
  })
}


//查询波束号，用于搜索
let spotBeamIdSearchList = reactive({
  list: []
})

function getSpotBeamId() {
  getSignalSpotBeamIdList2().then(res => {
    if (res.data && res.data.length) {
      spotBeamIdSearchList.list = res.data;
    }
  }).catch(err => {
    console.log(err);
  })

}


const keyDown = (e) => {
  if (e.key === 'Enter' || e.keyCode === 13) queryPageList()
}

const initStartTime = () => {
  const nowDay = new Date();
  nowDay.setHours(23, 59, 59, 999)
  const time = nowDay.getTime();
  const beforeDate = time - 2 * 24 * 60 * 60 * 1000 + 1
  formTool.startTime = [intTimeToDayjs(beforeDate), intTimeToDayjs(time)]
}

onMounted(() => {
  initStartTime()
  getMessageList()
  getSpotBeamId()
  window.addEventListener("keydown", keyDown)
})

onUnmounted(() => {
  window.removeEventListener("keydown", keyDown)
})
</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');

.tool-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  //background: rgba(41, 85, 252, .2);
  box-sizing: border-box;

  .search-bg {
    .search-title {
      font-size: 1.4rem;
      font-weight: 600;
      color: var(--txColor);
      border-bottom: 1px solid var(--borderBgColor);
      text-align: center;
      line-height: 2.6rem;
      margin-bottom: 10px;
    }

    .search-content {
      padding: 0 10px 10px 10px;

      .form-duration {
        display: flex;

        .duration-font {
          margin: 0 5px;
        }

        .duration-select {
          margin-left: 5px;
        }
      }

      .tag {
        margin-right: 5px;
        cursor: pointer;
      }

      .resetting-btn {
        width: calc(50% - 6px);
        margin-right: 6px;
      }

      .search-btn {
        width: calc(50% - 6px);
        margin-left: 6px;
      }
    }
  }
}
</style>
