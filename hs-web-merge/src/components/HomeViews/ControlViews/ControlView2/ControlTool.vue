<template>
  <DivTitle :titleName="titleName"/>
  <div class="tool-bg">
    <div class="search-bg">
      <div class="search-title">查询条件</div>
      <div class="search-content">
        <el-form :model="formTool">
          <el-form-item class="form-row" label="严控类型:" label-width="90" prop="type">
            <el-select class="form-select" v-model="formTool.type" multiple collapse-tags placeholder="请选择">
              <el-option v-for="item in controlType.options" :value="item.value" :label="item.label" :key="item"/>
            </el-select>
          </el-form-item>
          <el-form-item class="form-row" label="严控内容:" label-width="90" prop="content">
            <el-input placeholder="请输入" v-model="formTool.content" clearable/>
          </el-form-item>
          <el-form-item class="form-row" label="严控等级:" label-width="90" prop="gradle">
            <el-select class="form-select" v-model="formTool.gradle" multiple placeholder="请选择">
              <el-option v-for="item in controlGradle.options" :value="item.value" :label="item.label" :key="item"/>
            </el-select>
          </el-form-item>
          <el-form-item class="form-row" label="创建时间:" label-width="90" prop="startTime">
            <el-date-picker v-model="formTool.startTime" value-format="YYYY-MM-DD HH:mm:ss" type="datetimerange"
                            range-separator="到" start-placeholder="开始时间" end-placeholder="结束时间"/>
          </el-form-item>
          <el-form-item class="form-row" label="备注信息:" label-width="90" prop="notes">
            <el-input placeholder="请输入" v-model="formTool.notes" clearable/>
          </el-form-item>
          <el-form-item class="form-row" label="是否启用:" label-width="90" prop="controlEnable">
            <el-checkbox class="enable-checkbox" label="是" v-model="formTool.operate.enable"/>
            <el-checkbox class="enable-checkbox" label="否" v-model="formTool.operate.disable"/>
          </el-form-item>
        </el-form>
        <div class="control-btn-bg">
          <el-button class="control-btn" @click="formToolClear">重置</el-button>
          <el-button class="control-btn" @click="getControlList" type="primary">查询</el-button>
          <el-button class="control-btn" @click="addDialog.model = true">新增</el-button>
          <el-button class="control-btn" @click="batchEditControl(1)">启用</el-button>
          <el-button class="control-btn" @click="batchEditControl(0)">停用</el-button>
          <div class="control-btn">
            <el-upload :limit="1" :auto-upload="true" ref="bearFile" :http-request="importControlExcel">
              <el-button style="width:100%">导入</el-button>
            </el-upload>
          </div>
          <el-button class="control-btn" @click="exportControlExcel">导出</el-button>
        </div>
      </div>
    </div>
  </div>
  <el-dialog :title="`${addDialog.editRow ? '编辑' : '新增'}严控`" width="340" draggable
             @close="formAddClear(formAddRef)"
             v-model="addDialog.model">
    <el-form ref="formAddRef" :model="formAdd" :rules="rulesAddControl">
      <el-form-item label="严控类型:" label-width="90" prop="type">
        <el-select v-model="formAdd.type" placeholder="请选择">
          <el-option v-for="item in controlType.options" :value="item.value" :label="item.label" :key="item"/>
        </el-select>
      </el-form-item>
      <el-form-item label="严控内容:" label-width="90" prop="content">
        <el-input placeholder="请输入" v-model="formAdd.content" clearable/>
      </el-form-item>
      <el-form-item label="严控等级:" label-width="90" prop="gradle">
        <el-select v-model="formAdd.gradle" placeholder="请选择">
          <el-option v-for="item in controlGradle.options" :value="item.value" :label="item.label" :key="item"/>
        </el-select>
      </el-form-item>
      <el-form-item label="备注信息:" label-width="90" prop="notes">
        <el-input type="textarea" :autosize="{ minRows: 2, maxRows: 6 }" resize="none" placeholder="请输入"
                  v-model="formAdd.notes" clearable/>
      </el-form-item>
      <el-form-item label="是否启用:" label-width="90" prop="operate">
        <el-switch v-model="formAdd.operate"/>
      </el-form-item>
    </el-form>
    <el-button class="cancel-btn" @click="addDialog.model = false">取消</el-button>
    <el-button class="confirm-btn" type="primary" @click="addConfirm(formAddRef)">确认</el-button>
  </el-dialog>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {onMounted, onUnmounted, reactive, ref, watch} from "vue";
import {
  exportControl,
  getControlPage,
  saveOrUpdateControl,
  importControl
} from "@/api/HomeViews/ControlViews/ControlViews2";
import {ElMessage} from "element-plus";
import dayjs from "dayjs";
import {rulesAddControl} from "@/utils/formRuleUtil";

const emits = defineEmits(['toolOperate'])

const props = defineProps({
  toolData: Object
})

watch(() => props.toolData.editRow, (value, oldValue) => {
  value = value || null
  if (!value) return
  emits("toolOperate", null)
  addDialog.model = true
  addDialog.editRow = value
  formAdd.type = value?.controlType
  formAdd.content = value?.controlContent
  formAdd.gradle = value?.importantLevel
  formAdd.notes = value?.details
  formAdd.status = value?.status === 1
}, {
  deep: true
})

watch(() => props.toolData.tableRow, (value, oldValue) => {
  value = value || null
  if (!value) return
  let obj = [{
    id: value.id,
    status: value.status
  }]
  editControl(obj)
}, {
  deep: true
})

watch(() => props.toolData.currentPage, (value, oldValue) => {
  getControlList()
})

const titleName = ref('工具栏')

const formTool = reactive({
  type: [],
  content: '',
  gradle: [],
  startTime: null,
  notes: '',
  operate: {
    enable: false,
    disable: false
  }
})

const formAddRef = ref()

const formAdd = reactive({
  type: '',
  content: '',
  gradle: 1,
  notes: '',
  owner: '',
  account: '',
  status: false,
  operate: true
})

const controlType = reactive({
  options: [
    {
      label: 'IMSI',
      value: 0
    },
    {
      label: 'IMEI',
      value: 1
    },
    {
      label: '电话号码',
      value: 2
    }
  ]
})

const controlGradle = reactive({
  options: [
    {
      label: '一般',
      value: 1
    },
    {
      label: '重要',
      value: 2
    },
    {
      label: '白名单',
      value: -1
    }
  ]
})

const addDialog = reactive({
  model: false,
  editRow: ''
})

const formToolClear = () => {
  formTool.type = []
  formTool.content = ''
  formTool.gradle = []
  formTool.startTime = null
  formTool.notes = ''
  formTool.operate.enable = false
  formTool.operate.disable = false
  getControlList()
}

const formAddClear = (formRef) => {
  if (!formRef) return;
  formRef.resetFields()
  formAdd.operate = false
  addDialog.editRow = ''
}

const editControl = (obj) => {
  saveOrUpdateControl(obj).then(() => {
    ElMessage.success('编辑严控配置成功')
    getControlList()
  }).catch((e) => {
    console.log(e)
    ElMessage.error('编辑严控配置异常')
  })
}

const addConfirm = (formRef) => {
  if (!formRef) return;
  formRef.validate((valid) => {
    if (valid) {
      let obj = [{
        id: addDialog.editRow ? addDialog.editRow?.id : '',
        controlType: formAdd.type,
        controlContent: formAdd.content,
        importantLevel: formAdd.gradle,
        details: formAdd.notes,
        status: formAdd.operate ? 1 : 0
      }]
      saveOrUpdateControl(obj).then(() => {
        ElMessage.success(`${addDialog.editRow ? '编辑' : '新增'}严控配置成功`)
        getControlList()
        addDialog.model = false
      }).catch((e) => {
        console.log(e)
        ElMessage.error(`${addDialog.editRow ? '编辑' : '新增'}严控配置异常`)
      })
    }
  })
}

const keyDown = (e) => {
  if ((e.key === 'Enter' || e.keyCode === 13) && addDialog.model === true) addConfirm(formAddRef.value)
  if ((e.key === 'Enter' || e.keyCode === 13) && addDialog.model === false) getControlList()
}

onMounted(() => {
  window.addEventListener("keydown", keyDown)
})

onUnmounted(() => {
  window.removeEventListener("keydown", keyDown)
})

const getStatus = () => {
  let list = []
  if (formTool.operate.enable) list.push(1)
  if (formTool.operate.disable) list.push(0)
  return list
}

const getControlList = () => {
  let obj = {
    pageNum: props.toolData.currentPage,
    pageSize: props.toolData.pageSize,
    controlType: formTool.type,
    controlContent: formTool.content,
    importantLevel: formTool.gradle,
    startTime: formTool.startTime ? formTool.startTime[0] : '',
    endTime: formTool.startTime ? formTool.startTime[1] : '',
    details: formTool.notes,
    status: getStatus()
  }
  getControlPage(obj).then((res) => {
    const data = res.data
    emits("toolOperate", data)
  }).catch((e) => {
    console.log(e)
    ElMessage.error("查询严控列表异常：getAttackPage")
  })
}

const batchEditControl = (status) => {
  const list = props.toolData?.tableRows || []
  if (list.length === 0) return;
  list.forEach((item) => {
    item.status = status
  })
  editControl(list)
}

const exportControlExcel = () => {
  exportControl().then((blob) => {
    if (!blob) return;
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `严控信息列表_${new dayjs().format('YYYY_MM_DD HH:mm:ss')}.xlsx`;
    document.body.appendChild(a);
    a.click();
    a.remove();
    window.URL.revokeObjectURL(url);
    ElMessage.success("严控信息列表导出成功")
  }).catch((e) => {
    console.log(e)
    ElMessage.error("严控信息列表导出异常")
  })
}

const importControlExcel = ({file}) => {
  let form = new FormData();
  form.append('file', file)
  importControl(form).then(() => {
    ElMessage.success("导入成功")
  }).catch((e) => {
    ElMessage.error("导入失败")
  })
}

const initPageData = () => {
  getControlList()
}

onMounted(() => {
  initPageData()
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
      padding: 0 10px 7px 10px;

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

      .enable-checkbox {
        margin-bottom: 0;
      }

      .control-btn-bg {
        display: flex;
        justify-content: space-between;
      }

      .control-btn {
        width: 16%;
        margin: 0 5px;

        .el-upload {
          width: 100%;
        }
      }
    }
  }
}

.cancel-btn {
  width: calc(50% - 6px);
  margin-right: 6px;
}

.confirm-btn {
  width: calc(50% - 6px);
  margin-left: 6px;
}
</style>
