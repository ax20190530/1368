<template>
  <el-dialog :title="'新增严控'" width="340" draggable @close="emits('close')" v-model="visible">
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
    <el-button class="cancel-btn" @click="emits('close')">取消</el-button>
    <el-button class="confirm-btn" type="primary" @click="addConfirm(formAddRef)">确认</el-button>
  </el-dialog>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {onMounted, reactive, ref, watch, computed, onUnmounted} from "vue";
import {
  exportControl,
  getControlPage,
  saveOrUpdateControl,
  importControl
} from "@/api/HomeViews/ControlViews/ControlViews2";
import {ElMessage} from "element-plus";
import dayjs from "dayjs";
import {rulesAddControl} from "@/utils/formRuleUtil";

const emits = defineEmits(['close', 'reloadTable'])

const props = defineProps({
  data: Object,
  visible: Boolean
})

let visible = computed(() => props.visible)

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

const formAddRef = ref()

const formAdd = reactive({
  type: '',
  content: '',
  gradle: 2,
  notes: '',
  owner: '',
  account: '',
  status: false,
  operate: true
})

function initFormData() {
  let data = props.data;
  //如果有imsi则默认严控类型为imsi，否则为imei
  if (data.imsi) {
    formAdd.type = 0;
    formAdd.content = data.imsi;
  } else if (data.imei) {
    formAdd.type = 1;
    formAdd.content = data.imei;
  }
  console.log(data);
}

//添加严控
const addConfirm = (formRef) => {
  if (!formRef) return;
  formRef.validate((valid) => {
    if (valid) {
      let obj = [{
        id: '',
        controlType: formAdd.type,
        controlContent: formAdd.content,
        importantLevel: formAdd.gradle,
        details: formAdd.notes,
        status: formAdd.operate ? 1 : 0
      }]
      saveOrUpdateControl(obj).then(() => {
        ElMessage.success(`新增严控配置成功`)
        emits('close');
        emits('reloadTable');
      }).catch((e) => {
        ElMessage.error(`新增严控配置异常`)
      })
    }
  })
}

const keyDown = (e) => {
  if ((e.key === 'Enter' || e.keyCode === 13) && visible === true) addConfirm(formAddRef.value)
}

onMounted(() => {
  window.addEventListener("keydown", keyDown)
})

onUnmounted(() => {
  window.removeEventListener("keydown", keyDown)
})

onMounted(() => {
  initFormData()
})

</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');
</style>
