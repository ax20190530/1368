<template>
  <DivTitle :titleName="titleName"/>
  <div class="attribute-bg" v-loading="loading">
    <el-scrollbar>
      <div style="padding: 10px">
        <el-descriptions border :column="1">
          <el-descriptions-item label="卫星编号:" min-width="90">
            {{ satelliteFormat(formAttribute?.satelliteId) || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="文件编号:" min-width="90">
            {{ formAttribute?.fileNo || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="业务类型:" min-width="90">
            {{ formAttribute?.serviceLabel || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="呼叫类型:" min-width="90">
            {{ CALL_DIRECTION[formAttribute?.callDirection] || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="开始时间:" min-width="90">
            {{ formAttribute?.startTime ? utcToLocalTime1(formAttribute.startTime) : '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="结束时间:" min-width="90">
            {{ formAttribute?.endTime ? utcToLocalTime1(formAttribute.endTime) : '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="持续时间:" min-width="90">
            {{ formAttribute?.voiceDuration === 0 ? 0 : formAttribute?.voiceDuration || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="IMSI:" min-width="90">
            {{ formAttribute?.imsi || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="PTMSI:" min-width="90">
            {{ formAttribute?.ptmsi || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="IMEI:" min-width="90">
            {{ formAttribute?.imei || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="IMEISV:" min-width="90">
            {{ formAttribute?.imeisv || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="信令tBCnid:" min-width="90">
            {{ formAttribute?.signalTbcnid || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="用户tBCnid:" min-width="90">
            {{ formAttribute?.userTbcnid || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="波束号:" min-width="90">
            {{ formAttribute?.spotBeamId || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="上行频率:" min-width="90">
            {{ formAttribute?.lUpFreq || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="下行频率:" min-width="90">
            {{ formAttribute?.lDownFreq || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="主叫号码:" min-width="90">
            {{ formAttribute?.callerNumber || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="被叫号码:" min-width="90">
            {{ formAttribute?.calledNumber || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="经度:" min-width="90">
            {{ formAttribute?.longitude || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="纬度:" min-width="90">
            {{ formAttribute?.latitude || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="IP地址:" min-width="90">
            {{ formAttribute?.pdpAddress || '--' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-scrollbar>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import CALL_DIRECTION from "/public/json/CALL_DIRECTION.json"
import {computed, ref} from "vue";
import {useStore} from "vuex";
import {utcToLocalTime1} from "@/utils/commonUtil";

const store = useStore();
store.dispatch("getSatelliteList");
//所有卫星
const satelliteList = computed(() => store.state.systemConfig.satelliteList)


const props = defineProps({
  tableRow: Object,
  loading: Boolean
})

let loading = computed(() => props.loading || false);

const titleName = ref('报文属性')

const formAttribute = computed(() => props.tableRow)

let satelliteFormat = computed(() => (satelliteId) => {
  let satellite = satelliteList.value.filter(v => v.satelliteId === satelliteId);
  return `${satellite.length ? satellite[0].noradId : '--'}`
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