<template>
  <el-dialog width="35%" draggable v-model="visible" destroy-on-close title="快捷创建任务" @close="emits('close')">
    <DivTitle titleName="行动准备"/>
    <div class="auto-attack-container">
      <el-scrollbar>
        <el-form :model="formData" :rules="autoAttackRule" ref="formRef">
          <el-form-item class="form-row" label="任务名称:" label-width="90" prop="name">
            <el-input placeholder="请输入任务名称" v-model="formData.name" @keydown.enter="create(formRef)"/>
          </el-form-item>
          <el-form-item class="form-row" label="行动模式:" label-width="90" prop="taskTypeId">
            <el-select v-model="formData.taskTypeId" disabled>
              <el-option v-for="item in taskTypeList.list" :value="item.value" :label="item.label"
                         :key="item"/>
            </el-select>
          </el-form-item>
          <el-form-item class="form-row" label="IMSI:" label-width="90" prop="imsi">
            <el-input placeholder="请输入IMSI" v-model="formData.imsi" @keydown.enter="create(formRef)"/>
          </el-form-item>
          <el-form-item class="form-row" label="IMEI:" label-width="90" prop="imei">
            <el-input placeholder="请输入IMEI" v-model="formData.imei" @keydown.enter="create(formRef)"/>
          </el-form-item>
          <el-form-item class="form-row" label="行动模式:" label-width="90" prop="taskTypeId">
            <el-select v-model="formData.satelliteId" disabled>
              <el-option v-for="item in satelliteInfoOptions" :value="item.satelliteId" :label="item.satelliteName"
                         :key="item"/>
            </el-select>
          </el-form-item>
          <el-form-item class="form-row" label="波束号:" label-width="90" prop="taskTypeId">
            <el-select v-model="formData.spotBeamId" disabled>
              <el-option v-for="item in spotBeamIdOptions" :value="item.spotBeamId" :label="item.spotBeamId"
                         :key="item"/>
            </el-select>
          </el-form-item>
        </el-form>
      </el-scrollbar>

    </div>
    <div class="auto-attack-foot">
      <el-button type="primary" @click="create(formRef)">创建</el-button>
    </div>
  </el-dialog>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {computed, reactive, ref, watch} from "vue";
import {getTaskTypeList} from '@/api/HomeViews/ControlViews/ControlViews1.js'
import {autoAttackRule} from "@/utils/formRuleUtil.js"
import satelliteInfoOptions from '/public/json/SATELLITE_INFO_OPTIONS.json'
import {getSpotBeamInfoApi} from "@/api/HomeViews/SituationalViews/SituationalViews1";
import {ElMessage} from "element-plus";

const emits = defineEmits(['controlOperate'])


let formRef = ref();

let spotBeamIdOptions = ref([]);

//控制显隐
let visible = computed(() => props.visible);

const props = defineProps({
  form: Object,
  visible: Boolean
});


let formData = computed(() => {
  let form = props.form.value;
  form.imsi = form.imsi || "";
  form.imei = form.imei || "";
  form.satelliteId = form.satelliteId || "";
  form.spotBeamId = form.spotBeamId || "";
  return form;
});

watch(() => formData.value.satelliteId, value => {
  value = value || ''
  if (!value) return
  getSpotBeamInfo(value)
})

const getSpotBeamInfo = (satelliteId) => {
  let obj = {
    systemType: 'B',
    satelliteId: satelliteId,
    day: 30
  }
  getSpotBeamInfoApi(obj).then((res) => {
    spotBeamIdOptions.value = res.data || []
  }).catch((e) => {
    console.log(e)
    ElMessage.error("获取波束信息异常")
  })
}


//创建任务
function create(formRef) {
  formRef.validate((valid) => {
    if (valid) {
      //获取taskTypeId
      formData.value.taskTypeLabel = taskTypeList.list.filter(v => v.value == formData.value.taskTypeId)[0].label;
      emits('controlOperate', formData.value);
    }
  })
}

//查询tasktype列表
let taskTypeList = reactive({
  list: []
})

function getTaskTypeListEv() {
  getTaskTypeList().then(res => {
    if (res.data && res.data.length) {
      taskTypeList.list = [];
      taskTypeList.list = res.data.map(item => {
        item.label = item.name;
        item.value = item.id;
        return item;
      });
    }
  })
}

getTaskTypeListEv();
</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');

.auto-attack-container {
  padding: 20px;
  padding-bottom: 10px;
  border: 2px solid #1a3f72;

  .form-row {
    width: 50%;
    display: inline-flex;
  }
}

.auto-attack-foot {
  margin-top: 10px;
  display: flex;
  justify-content: flex-end;
}
</style>
