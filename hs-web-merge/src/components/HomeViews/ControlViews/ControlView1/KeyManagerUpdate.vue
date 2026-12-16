<template>
  <el-dialog class="dialog-style" title="编辑密钥" width="700" draggable @close="emits('close')"
             v-model="props.visible">
    <div class="key-manager-container">
      <el-form :model="form.data" label-position="left" ref="formRef" :rules="rulesUpdateKey">
        <el-form-item label="IMSI" label-width="120" required prop="imsi">
          {{ form.data.imsi }}
        </el-form-item>
        <el-form-item label="电话号码" label-width="120" required prop="phoneNumber">
          <el-input v-model="form.data.phoneNumber" placeholder="请输入电话号码"/>
        </el-form-item>
        <el-form-item label="备注" label-width="120" required prop="details">
          <el-input v-model="form.data.details" placeholder="请输入备注信息"/>
        </el-form-item>
      </el-form>
    </div>

    <div class="dialog-bottom" style="justify-content: flex-end;">
      <el-button class="cancel-btn" @click="emits('close')">取消</el-button>
      <el-button class="cancel-btn" type="primary" @click="update(formRef)">提交</el-button>
    </div>
  </el-dialog>
</template>
<script setup>

import {ref, reactive, computed} from 'vue';
import {useStore} from "vuex";
import {updateKeyListApi} from '@/api/HomeViews/MaintenanceViews/SystemConfig.js'

const emits = defineEmits(['close', 'upload'])
const props = defineProps(['visible', 'data']);
const store = useStore();
import {ElMessage} from "element-plus";
import {rulesUpdateKey} from "@/utils/formRuleUtil"

let form = reactive({
  data: {}
})
form.data = {
  id: props.data.id,
  imsi: props.data.imsi,
  phoneNumber: props.data.phoneNumber,
  details: props.data.details
};

let formRef = ref();

//创建任务备份
function update(formRef) {
  formRef.validate((valid) => {
    if (valid) {
      updateKeyListApi(form.data).then(res => {
        emits('upload');
        emits('close');
        ElMessage.success('修改密钥成功')
      }).catch(err => {
        ElMessage.error('修改密钥失败')
      })
    }
  })
}


</script>

<style lang="scss" scoped>
@import url('@/assets/css/vars.css');

.key-manager-container {
  margin-top: 20px;
}
</style>