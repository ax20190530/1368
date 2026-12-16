<template>
  <DivTitle :titleName="titleName"/>
  <div class="tool-bg">
    <div class="search-min-option" v-if="!searchVisible">
      <el-button @click="clearQuery">重置</el-button>
      <el-button type="primary" @click="queryPageList">查询</el-button>
    </div>
    <div class="search-bg">
      <div class="search-content" @mousedown="openSearch">
        <el-form>
          <el-form-item label="时间:" label-width="90">
            <el-date-picker v-model="formTool.startTime" :default-time="defaultDatePicker"
                            value-format="YYYY-MM-DD HH:mm:ss" type="datetimerange"
                            range-separator="到" start-placeholder="开始时间" end-placeholder="结束时间"
                            :clearable="false"/>
          </el-form-item>
          <el-form-item label="IMSI:" label-width="90">
            <el-input placeholder="请输入" v-model="formTool.imsi" clearable/>
            <!--            <el-select-v2 callapse-tags-tooltip filterable style="width: 100%;" :options="imsiSearchList.list"-->
            <!--                          v-model="formTool.imsiList"-->
            <!--                          multiple placeholder="请选择"-->
            <!--                          collapse-tags :max-collapse-tags="2" :teleported="false"/>-->

          </el-form-item>

          <el-form-item label="PTMSI:" label-width="90">
            <el-input placeholder="请输入PTMSI使用逗号分隔多选" v-model="formTool.ptmsi" clearable/>
          </el-form-item>
          <el-form-item label="tBCnid:" label-width="90">
            <el-input placeholder="请输入tBCnid使用逗号分隔多选" v-model="formTool.tbcnid" clearable/>
          </el-form-item>

          <el-form-item label="用户ID:" label-width="90">
            <el-input placeholder="请输入" v-model="formTool.userId" clearable/>
          </el-form-item>

          <el-form-item label="IMEI:" label-width="90">
            <el-input placeholder="请输入" v-model="formTool.imei" clearable/>
          </el-form-item>
          <el-form-item label="任务ID:" label-width="90" v-if="props.tableIndex == 0">
            <el-input placeholder="请输入" v-model="formTool.taskId" clearable/>
          </el-form-item>

          <el-form-item label="信令方向:" label-width="90">
            <el-tag class="tag" :type="signalDirection.pwd ? '' : 'info'"
                    @click="signalDirection.pwd = !signalDirection.pwd">前向
            </el-tag>
            <el-tag class="tag" :type="signalDirection.ret ? '' : 'info'"
                    @click="signalDirection.ret = !signalDirection.ret">返向
            </el-tag>
          </el-form-item>
          <!-- <el-form-item label="对方号码:" label-width="90">
              <el-input placeholder="请输入" v-model="formTool.calledNumber" clearable />
            </el-form-item>
            <el-form-item label="用户号码:" label-width="90">
              <el-input placeholder="请输入" v-model="formTool.callerNumber" clearable />
            </el-form-item> -->

          <el-form-item label="电话号码:" label-width="90">
            <el-input placeholder="请输入" v-model="formTool.phoneCode" clearable/>
          </el-form-item>


          <el-form-item label="IP地址:" label-width="90">
            <el-input placeholder="请输入" v-model="formTool.pdpAddress" clearable/>
          </el-form-item>
          <el-form-item label="波束号:" label-width="90">
            <el-select filterable style="width: 100%;" v-model="formTool.spotBeamIdList" multiple placeholder="请选择"
                       collapse-tags callapse-tags-tooltip :max-collapse-tags="3">
              <el-option v-for="item in spotBeamIdSearchList.list" :value="item" :label="item" :key="item"/>
            </el-select>
          </el-form-item>
          <el-form-item label="" label-width="26">
            <el-button class="search-btn" type="primary" @click="queryPageList">查询</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {onMounted, onUnmounted, reactive, ref, watch} from "vue";
import {
  getSignalPage,
  getSignalAllPage,
  selectImsiList1,
  selectImsiList2,
  getSignalSpotBeamIdList,
  getSignalSpotBeamIdList1
} from "@/api/HomeViews/NewspaperViews/NewspaperViews";
import {intTimeToDayjs, cutComma, localToUtcTime, strTimeToYMDHms} from "@/utils/commonUtil";
import {ElMessage} from "element-plus";

const emits = defineEmits(['tableData', 'openDetail'])

const props = defineProps({
  pageInfo: Object,
  tableIndex: Number,
  searchVisible: Boolean
})

let showMessage = ref(false);

watch(() => props.pageInfo.currentPage, (value, oldValue) => {
  getSignalList()
}, {
  deep: true
})

const formTool = reactive({
  loading: false,
  userId: '',
  taskId: '',
  imsi: '',
  // imsiList: [],
  startTime: null,
  callerNumber: '',
  tbcnid: '',
  ptmsi: '',
  phoneCode: '',
  calledNumber: '',
  imei: '',
  pdpAddress: '',
  spotBeamIdList: []
})

//imsi列表 用户选择时间后或者第一次进入页面查询imsi列表供用户选择
let imsiSearchList = reactive({
  list: []
})

const defaultDatePicker = ref([
  new Date(2000, 1, 1, 0, 0, 0),
  new Date(2000, 1, 1, 23, 59, 59)
])

function getIMSI() {
  imsiSearchList.list = [];
  if (props.tableIndex == 0) {
    //侦察信令
    selectImsiList1({
      beginTime: formTool.startTime[0],
      endTime: formTool.startTime[1]
    }).then(res => {
      let data = res.data || [];
      data = data.map(item => {
        return {
          label: item,
          value: item
        }
      })
      imsiSearchList.list = data;
    }).catch(err => {
      console.log(err);
    })
  } else {
    //通讯信令
    selectImsiList2({
      beginTime: formTool.startTime[0],
      endTime: formTool.startTime[1]
    }).then(res => {
      let data = res.data || [];
      data = data.map(item => {
        return {
          label: item,
          value: item
        }
      })
      imsiSearchList.list = data;
    }).catch(err => {
      console.log(err);
    })
  }
}

//查询波束号，用于搜索
let spotBeamIdSearchList = reactive({
  list: []
})

function getSpotBeamId() {

  formTool.spotBeamIdList = [];
  if (props.tableIndex == 0) {
    //侦察信令
    getSignalSpotBeamIdList().then(res => {
      if (res.data && res.data.length) {
        spotBeamIdSearchList.list = res.data;
      }
    }).catch(err => {
      console.log(err);
    })
  } else {
    //通讯信令
    getSignalSpotBeamIdList1().then(res => {
      if (res.data && res.data.length) {
        spotBeamIdSearchList.list = res.data;
      }
    }).catch(err => {
      console.log(err);
    })
  }
}

watch(() => formTool.startTime, (value, oldValue) => {
  if (value) {
    // getIMSI()
  }
}, {
  immediate: true
})
watch(() => props.tableIndex, (value, oldValue) => {
  // getIMSI()
  getSpotBeamId()
})


//选中form后则自动将查询打开
function openSearch() {
  if (!props.searchVisible) {
    emits("openDetail")
  }
}


const signalDirection = reactive({
  pwd: false,
  ret: false
})

const titleName = ref('查询条件')

const getSignalDirection = () => {
  //前向传0 返向传1
  let list = []
  if (signalDirection.pwd) list.push(0)
  if (signalDirection.ret) list.push(1)
  return list;
}

const clearQuery = () => {
  //时间
  const nowDate = new Date().getTime()
  const beforeDate = nowDate - 24 * 60 * 60 * 1000
  formTool.startTime = [intTimeToDayjs(beforeDate), intTimeToDayjs(nowDate)]

  signalDirection.pwd = false
  signalDirection.ret = false
  formTool.userId = ''
  formTool.taskId = ''
  formTool.imsi = []
  formTool.spotBeamIdList = [];
  formTool.callerNumber = ''
  formTool.tbcnid = ''
  formTool.ptmsi = ''
  formTool.calledNumber = ''
  formTool.phoneCode = ''
  formTool.imei = ''
  formTool.pdpAddress = ''
  getSignalList()
}

const queryPageList = () => {
  showMessage.value = true;
  getSignalList()
}

const getSignalList = () => {
  formTool.loading = true

  //以下两个为多选查，逗号分隔
  let tbcnid = cutComma(formTool.tbcnid);
  let ptmsi = cutComma(formTool.ptmsi);

  let obj = {
    pageNum: props.pageInfo.currentPage,
    pageSize: props.pageInfo.pageSize,
    userId: formTool.userId,
    taskId: formTool.taskId,
    // imsiList: formTool.imsiList,
    imsi: formTool.imsi,
    spotBeamIdList: formTool.spotBeamIdList,
    startTime: formTool.startTime ? localToUtcTime(formTool.startTime[0]) : '',
    endTime: formTool.startTime ? localToUtcTime(formTool.startTime[1]) : '',
    signalDirection: getSignalDirection(),
    callerNumber: formTool.phoneCode,
    tbcnidList: tbcnid.length ? tbcnid : [],
    ptmsiList: ptmsi.length ? ptmsi : [],
    calledNumber: formTool.phoneCode,
    imei: formTool.imei,
    pdpAddress: formTool.pdpAddress
  }
  if (props.tableIndex == 0) {
    getSignalPage(obj).then((res) => {
      const data = res.data
      emits('tableData', data)
      showMessage.value && ElMessage.success("侦察信令查询成功")
      showMessage.value = false;
    }).catch((e) => {
      console.log(e)
      showMessage.value && ElMessage.error("侦察信令查询失败")
      showMessage.value = true;
    }).finally(() => {
      formTool.loading = false
    })
  } else {
    getSignalAllPage(obj).then((res) => {
      const data = res.data
      emits('tableData', data)
      showMessage.value && ElMessage.success("侦察信令查询成功")
      showMessage.value = false;
    }).catch((e) => {
      console.log(e)
      showMessage.value && ElMessage.error("侦察信令查询失败")
      showMessage.value = false;
    }).finally(() => {
      formTool.loading = false
    })
  }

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

  // getIMSI()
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
  // overflow: hidden;

  .search-min-option {
    position: absolute;
    top: -34px;
    right: 10px;
    left: unset;
    transition: all 0.5s;

    .el-button {
      height: 22px;
      line-height: 22px;
    }
  }


  .search-bg {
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
        width: 100%;
        margin-left: 6px;
      }

      .el-form {
        display: flex;
        flex-wrap: wrap;
        margin-top: 10px;

        .el-form-item {
          width: 25%;
        }
      }

    }
  }
}
</style>
