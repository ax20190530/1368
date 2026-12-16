<template>
  <el-dialog width="35%" draggable v-model="visible" destroy-on-close title="快捷创建任务" @close="emits('close')">
    <DivTitle titleName="行动准备"/>
    <div class="auto-attack-container">
      <el-scrollbar>
        <el-form :model="formData" :rules="autoAttackRule" ref="formRef">
          <el-form-item class="form-row" label="任务名称:" label-width="90" prop="">
            <el-input placeholder="请输入任务名称" v-model="formData.name"/>
          </el-form-item>
          <el-form-item class="form-row" label="波束号:" label-width="90" prop="">
            <el-input placeholder="请输入波束号" v-model="formData.spotBeamId"/>
          </el-form-item>
          <el-form-item class="form-row" label="行动模式:" label-width="90" prop="">
            <el-select v-model="formData.taskTypeId" disabled>
              <el-option v-for="item in taskTypeList.list" :value="item.value" :label="item.label"
                         :key="item"/>
            </el-select>
          </el-form-item>
          <!--                    <el-form-item class="form-row" label="SID:" label-width="90" prop="">-->
          <!--                        <el-input placeholder="请输入行动模式" type="number" v-model="formData.sid">-->
          <!--                            <template #append>-->
          <!--                                <el-text>us</el-text>-->
          <!--                            </template>-->
          <!--                        </el-input>-->
          <!--                    </el-form-item>-->
          <!--                    <el-form-item class="form-row" label="发射功率:" label-width="90" prop="">-->
          <!--                        <el-input placeholder="请输入发射功率" type="number" v-model="formData.txPower">-->
          <!--                            <template #append>-->
          <!--                                <el-text>dBm</el-text>-->
          <!--                            </template>-->
          <!--                        </el-input>-->
          <!--                    </el-form-item>-->
          <el-form-item class="form-row" label="IMSI:" label-width="90" prop="imsi">
            <el-input placeholder="请输入IMSI" v-model="formData.imsi"/>
          </el-form-item>
          <el-form-item class="form-row" label="tBCnid:" label-width="90" prop="">
            <el-input placeholder="请输入tBCnid" v-model="formData.tBCnid"/>
          </el-form-item>
          <!--                    <el-form-item class="form-row" label="前向频率:" label-width="90" prop="">-->
          <!--                        <el-input placeholder="请输入前向频率" type="number" v-model="formData.lDownFreq" />-->
          <!--                    </el-form-item>-->
          <el-form-item class="form-row" label="攻击时长:" label-width="90" prop="">
            <el-input placeholder="请输入攻击时长" type="number" v-model="formData.duration">
              <template #append>
                <el-text>s</el-text>
              </template>
            </el-input>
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
import {computed, onMounted, reactive, ref} from "vue";
import {getTaskTypeList} from '@/api/HomeViews/ControlViews/ControlViews1.js'
import {disable} from "ol/rotationconstraint";
import {autoAttackRule} from "@/utils/formRuleUtil.js"

const emits = defineEmits(['controlOperate', 'close'])


let formRef = ref();

//控制显隐
let visible = computed(() => props.visible);

const props = defineProps({
  form: Object,
  visible: Boolean
});


let formData = computed(() => {
  let form = props.form.value;
  // form.sid = form.sid || 8000;
  // form.txPower = form.txPower || 50;
  form.duration = form.duration || 0;
  form.tBCnid = form.signalTbcnid || "";
  form.imsi = form.imsi || "";
  form.spotBeamId = form.spotBeamId || "";
  return form;
});

//创建任务
function create(formRef) {
  formRef.validate((valid) => {
    if (valid) {
      //获取tasktypeid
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