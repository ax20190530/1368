<template>
  <DivTitle :titleName="titleName"/>
  <div class="attribute-bg">
    <el-scrollbar>
      <div style="padding: 10px">
        <el-form v-model="formAttribute">
          <el-form-item label="用户ID:" label-width="90">
            <el-input disabled v-model="formAttribute.userId"/>
          </el-form-item>
          <el-form-item label="IMSI:" label-width="90">
            <el-input disabled v-model="formAttribute.imsi"/>
          </el-form-item>
          <el-form-item label="IMEI:" label-width="90">
            <el-input disabled v-model="formAttribute.imei"/>
          </el-form-item>
          <el-form-item label="波束号:" label-width="90">
            <el-input disabled v-model="formAttribute.spotBeamId"/>
          </el-form-item>
          <el-form-item label="文件编号:" label-width="90">
            <el-input disabled v-model="formAttribute.fileNo"/>
          </el-form-item>
          <el-form-item label="上行频率:" label-width="90">
            <el-input disabled v-model="formAttribute.lUpFreq"/>
          </el-form-item>
          <el-form-item label="下行频率:" label-width="90">
            <el-input disabled v-model="formAttribute.lDownFreq"/>
          </el-form-item>
          <el-form-item label="信令:" label-width="90">
            <el-input disabled v-model="formAttribute.signalTypeLabel"/>
          </el-form-item>
          <el-form-item label="主叫号码:" label-width="90">
            <el-input disabled v-model="formAttribute.callerNumber"/>
          </el-form-item>
          <el-form-item label="被叫号码:" label-width="90">
            <el-input disabled v-model="formAttribute.calledNumber"/>
          </el-form-item>
          <el-form-item label="经度:" label-width="90">
            <el-input disabled v-model="formAttribute.longitude"/>
          </el-form-item>
          <el-form-item label="纬度:" label-width="90">
            <el-input disabled v-model="formAttribute.latitude"/>
          </el-form-item>
          <el-form-item label="IP地址:" label-width="90">
            <el-input disabled v-model="formAttribute.pdpAddress"/>
          </el-form-item>
          <el-form-item label="创建时间:" label-width="90">
            <el-input disabled v-model="formAttribute.createTime"/>
          </el-form-item>
        </el-form>
      </div>
    </el-scrollbar>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {reactive, ref, watch} from "vue";
import {deepClone} from "@/utils/commonUtil";

const props = defineProps({
  tableRow: Object
})

watch(() => props.tableRow, (value) => {
  value = deepClone(value) || null
  if (value === null) return;
  formAttribute.userId = value?.userId || '--'
  formAttribute.imsi = value?.imsi || '--'
  formAttribute.imei = value?.imei || '--'
  formAttribute.imeisv = value?.imeisv || '--'
  formAttribute.spotBeamId = value?.spotBeamId || '--'
  formAttribute.fileNo = value?.fileNo || '--'
  formAttribute.lUpFreq = value?.lUpFreq || '--'
  formAttribute.lDownFreq = value?.lDownFreq || '--'
  formAttribute.signalTypeLabel = value?.signalTypeLabel || '--'
  formAttribute.callerNumber = value?.callerNumber || '--'
  formAttribute.calledNumber = value?.calledNumber || '--'
  formAttribute.longitude = value?.longitude || '--'
  formAttribute.latitude = value?.latitude || '--'
  formAttribute.pdpAddress = value?.pdpAddress || '--'
  formAttribute.createTime = value?.createTime || '--'
})

const titleName = ref('信令属性')

const formAttribute = reactive({
  userId: '--',
  imsi: '--',
  imei: '--',
  imeisv: '--',
  spotBeamId: '--',
  fileNo: '--',
  lUpFreq: '--',
  lDownFreq: '--',
  signalTypeLabel: '--',
  callerNumber: '--',
  calledNumber: '--',
  longitude: '--',
  latitude: '--',
  pdpAddress: '--',
  createTime: '--'
})
</script>
<style scoped lang="scss">
.attribute-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  //background: rgba(41, 85, 252, .2);
  box-sizing: border-box;
}
</style>