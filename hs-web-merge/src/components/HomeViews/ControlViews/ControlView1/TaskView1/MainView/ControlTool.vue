<template>
  <DivTitle :titleName="titleName"/>
  <div class="tool-bg">
    <div class="search-bg">
      <div class="search-title">查询条件</div>
      <div class="search-content">
        <el-form>
          <el-form-item class="form-row" label="IMSI:" label-width="90" prop="imsi">
            <el-input placeholder="请输入" v-model="formTool.imsi" clearable @keydown.enter="getAttackPage"/>
          </el-form-item>
          <el-form-item class="form-row" label="任务ID:" label-width="90" prop="taskId">
            <el-input placeholder="请输入" v-model="formTool.taskId" clearable @keydown.enter="getAttackPage"/>
          </el-form-item>
          <el-form-item class="form-row" label="任务名称:" label-width="90" prop="taskName">
            <el-input placeholder="请输入" v-model="formTool.taskName" clearable @keydown.enter="getAttackPage"/>
          </el-form-item>
          <el-form-item class="form-row" label="任务类型:" label-width="90" prop="taskType">
            <el-select class="form-select" v-model="formTool.taskType" multiple collapse-tags placeholder="请选择"
                       :teleported="false">
              <el-option v-for="item in taskType.options" :value="item.value" :label="item.label" :key="item"/>
            </el-select>
          </el-form-item>
          <el-form-item class="form-row" label="任务状态:" label-width="90" prop="status">
            <el-select class="form-select" v-model="formTool.status" multiple collapse-tags placeholder="请选择"
                       :teleported="false">
              <el-option v-for="item in taskStatus.options" :value="item.value" :label="item.label" :key="item"/>
            </el-select>
          </el-form-item>
          <el-form-item class="form-row" label="创建人:" label-width="90">
            <el-input placeholder="请输入" v-model="formTool.owner" clearable @keydown.enter="getAttackPage"/>
          </el-form-item>
          <el-form-item class="form-row" label="创建时间:" label-width="90">
            <template #default>
              <el-date-picker
                  v-model="formTool.startTime"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  type="datetimerange"
                  :teleported="false"
                  range-separator="到"
                  start-placeholder="开始时间"
                  end-placeholder="结束时间"
                  @keydown.enter="getAttackPage"/>
            </template>
          </el-form-item>
        </el-form>
        <el-button class="resetting-btn" @click="clearForm">重置</el-button>
        <el-button class="search-btn" type="primary" @click="getAttackPage">查询</el-button>
      </div>
    </div>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {onMounted, reactive, ref, watch} from "vue";
import {pageListAttack} from "@/api/HomeViews/ControlViews/ControlViews1";
import {ElMessage} from "element-plus";

import {useStore} from "vuex";
import {jsonToString, stringToJson} from "@/utils/commonUtil";

const store = useStore();

const emits = defineEmits(['toolOperate'])

const props = defineProps({
  toolData: Object
})

watch(() => props.toolData.currentPage, () => {
  getAttackPage()
})

watch(() => props.toolData.query, () => {
  getAttackPage()
})

watch(() => store.state.controlView1.queryTaskPage, () => {
  getAttackPage()
})


const titleName = ref('工具栏')

const formTool = reactive({
  imsi: '',
  taskId: '',//任务ID
  taskName: '',//任务名称
  taskType: [],//任务类型
  status: [],//任务状态
  owner: '',//创建人
  startTime: null//时间范围
})

const taskType = reactive({
  options: [
    {
      label: '前向链路信号',
      value: 1
    },
    {
      label: '返向载荷信号',
      value: 2
    },
    {
      label: '返向链路信号',
      value: 3
    },
    {
      label: '软卫星系统初始化',
      value: 4
    },
    {
      label: '注册',
      value: 5
    },
    {
      label: '短信',
      value: 6
    },
    {
      label: '电话',
      value: 7
    },
    {
      label: '上网',
      value: 8
    },
    {
      label: '位置更新',
      value: 9
    },
    {
      label: '通信干扰',
      value: 10
    },
    {
      label: '短信干扰',
      value: 11
    },
    {
      label: '电话干扰',
      value: 12
    },
    {
      label: '上网干扰',
      value: 13
    },
    {
      label: '侦察',
      value: 14
    }
  ]
})

const taskStatus = reactive({
  options: [
    {
      label: '下发待确认',
      value: 0
    },
    {
      label: '待装填',
      value: 1
    },
    {
      label: '待执行',
      value: 2
    },
    {
      label: '执行中',
      value: 5
    },
    {
      label: '已取消',
      value: 9
    },
    {
      label: '执行完成',
      value: 10
    }
  ]
})

const clearForm = () => {
  formTool.imsi = ''
  formTool.taskId = ''
  formTool.taskName = ''
  formTool.taskType = []
  formTool.status = []
  formTool.owner = ''
  formTool.startTime = null
  getAttackPage()
}

const getAttackPage = () => {
  let obj = {
    pageNum: props.toolData.currentPage,
    pageSize: props.toolData.pageSize,
    imsi: formTool.imsi,
    taskId: formTool.taskId,
    name: formTool.taskName,
    owner: formTool.owner,
    startTime: formTool.startTime ? formTool.startTime[0] : '',
    endTime: formTool.startTime ? formTool.startTime[1] : '',
    status: formTool.status,
    taskTypeId: formTool.taskType,
    workingMode: [1]
  }
  pageListAttack(obj).then((res) => {
    const data = res.data
    emits("toolOperate", data)
  }).catch((e) => {
    console.log(e)
    ElMessage.error("查询行动列表异常：getAttackPage")
  }).finally(() => {
    sessionStorage.setItem("TASK_1_REMEMBER_FORM", jsonToString(obj))
  })
}

//获取记忆form内容
const getRememberForm = () => {
  let obj = sessionStorage.getItem("TASK_4_REMEMBER_FORM") || ''
  if (obj) {
    obj = stringToJson(obj)
    props.toolData.currentPage = obj?.pageNum
    props.toolData.pageSize = obj?.pageSize
    formTool.imsi = obj?.imsi
    formTool.taskId = obj?.taskId
    formTool.taskName = obj?.name
    formTool.owner = obj?.owner
    if (obj?.startTime && obj?.endTime) formTool.startTime = [obj?.startTime, obj?.endTime]
    formTool.status = obj?.status
    formTool.taskType = obj?.taskTypeId
  }
}

onMounted(() => {
  getRememberForm()
  getAttackPage()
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

      .form-row {
        width: 50%;
        display: inline-flex;
      }

      .form-select {
        width: 100%;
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
