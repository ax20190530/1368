<template>
  <el-dialog class="dialog-style" title="数据备份任务" width="700" draggable @close="emits('close')"
             v-model="visible">
    <div class="data-task-container">
      <el-form :model="form" label-position="left" ref="formRef" :rules="rulesCreateDataTask">
        <el-form-item label="名称" label-width="120" required prop="name">
          <el-input v-model="form.name" placeholder="请输入任务名称"/>
        </el-form-item>

        <el-form-item label="备份路径" label-width="120" required prop="url">
          <p style="display: flex">
            <span>{{ backupFileUrl }}</span>
            <el-input v-model="form.url" placeholder="请输入数据备份路径"/>
          </p>
        </el-form-item>
        <el-form-item label="数据类型" label-width="120" required prop="databaseList">
          <el-checkbox-group v-model="form.databaseList">
            <el-checkbox-button v-for="(type, index) in types" :key="type.value" :label="type.label"
                                :value="type.value">
              {{ type.label }}
            </el-checkbox-button>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="时间" label-width="120" prop="timeRange">
          <el-date-picker v-model="form.dateRange" type="daterange" range-separator="到"
                          start-placeholder="开始日期" end-placeholder="结束日期"/>

        </el-form-item>
      </el-form>
    </div>

    <div class="dialog-bottom" style="justify-content: flex-end;">
      <el-button class="cancel-btn" @click="emits('close')">取消</el-button>
      <el-button class="cancel-btn" type="primary" @click="createDateTask(formRef)">创建</el-button>
    </div>
  </el-dialog>
</template>
<script setup>

import {ref, reactive, computed, onMounted, onUnmounted, watch} from 'vue';
import {useStore} from "vuex";
import dayjs from "dayjs";
import {exportDataTaskApi} from '@/api/HomeViews/MaintenanceViews/SystemConfig.js'

const emits = defineEmits(['close', 'sendMessage'])
const props = defineProps(['visible']);
const store = useStore();
import {rulesCreateDataTask} from "@/utils/formRuleUtil";
import {ElMessage} from "element-plus";

let formRef = ref();

const visible = ref(props.visible)
watch(() => props.visible, value => {
  visible.value = value
})

let form = reactive({
  name: '',
  url: dayjs(new Date()).format('YYYYMMDDHHmmss'),
  databaseList: [],
  dateRange: [new Date(new Date().setMonth(new Date().getMonth() - 1)), new Date()]
})

//查询任务密钥
let backupFileUrl = computed(() => store.state.systemConfig.backupFileUrl);
store.dispatch('getBackupFileUrl');

//数据类型
let types = reactive([{
  label: '态势数据',
  value: 'bgan'
}, {
  label: '任务数据',
  value: 'bgan_attack'
}, {
  label: '日志',
  value: 'sys_user'
}])

//创建任务备份
function createDateTask(formRef) {
  formRef.validate((valid) => {
    if (valid) {
      form.databaseList.forEach(database => {
        exportDataTaskApi({
          databaseName: types.find(v => v.value === database).value,
          name: form.name,
          taskBeginTime: dayjs(form.dateRange[0]).format('YYYY-MM-DD HH:mm:ss'),
          taskEndTime: dayjs(form.dateRange[1]).format('YYYY-MM-DD HH:mm:ss'),
          url: backupFileUrl.value + form.url
        }).then(res => {
          ElMessage.success('任务备份创建成功');
          emits("sendMessage")
          emits('close')
        }).catch(err => {
          ElMessage.error('任务备份创建失败');
          console.log(err);
        })
      })
    }
  })
}

const keyDown = (e) => {
  if ((e.key === 'Enter' || e.keyCode === 13) && props.visible === true) createDateTask(formRef.value)
}

onMounted(() => {
  window.addEventListener("keydown", keyDown)
})

onUnmounted(() => {
  window.removeEventListener("keydown", keyDown)
})

</script>

<style lang="scss" scoped>
@import url('@/assets/css/vars.css');

.data-task-container {
  margin-top: 20px;

  p {
    margin: 0px;
  }

  // :deep(.el-checkbox-group) {
  //     .el-checkbox-button__inner {
  //         border-radius: 0px;
  //     }
  // }

}
</style>
