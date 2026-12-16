<script setup>
import * as echarts from 'echarts';
import {nextTick, onMounted, onUnmounted, ref, watch} from "vue";

const props = defineProps({
  starChartData: Array,
  currentSignalSample: Object
})

const chart = ref();
let myChart;
const options = ref({
  animation:false,
  tooltip: {
    position: 'top'
  },
  xAxis: {
    max: 1,
    min: -1
  },
  yAxis: {
    max: 1,
    min: -1
  },
  series: [{
    type: 'scatter',
    encode: {tooltip: [0, 1]},
    data: props.starChartData,
    symbolSize: 3,
    itemStyle: {
      color: '#2968E9'
    }
  }]
})

onMounted(() => {
  myChart = echarts.init(chart.value);
  updateChart();
  nextTick(() => {
    myChart.resize()
  })
})
watch(() => props.starChartData, newVal => {
  if (newVal && newVal.length) {
    updateChart()
  }
},);
const updateChart = () => {
  options.value.series[0].data = props.starChartData;
  myChart?.setOption(options.value);
}


</script>

<template>
  <div class="container">
    <div style="width: 35%">
      <div>
        <span class="label">通道号:</span>
        <span class="value">{{ props.currentSignalSample.channalNo }}</span>
      </div>
      <div>
        <span class="label">中心频点:</span>
        <span class="value">{{ props.currentSignalSample.frequency }}</span>
      </div>
      <div>
        <span class="label">通道类型:</span>
        <span class="value">{{ props.currentSignalSample.bearLabel }}</span>
      </div>
      <div>
        <span class="label">调制方式:</span>
        <span class="value">{{ props.currentSignalSample.modulationMode }}</span>
      </div>
      <div>
        <span class="label">幅度:</span>
        <span class="value">{{ props.currentSignalSample.sigAmp }}</span>
      </div>
      <div>
        <span class="label">误码率:</span>
        <span class="value">{{ props.currentSignalSample.errBitRateLabel }}</span>
      </div>
      <div>
        <span class="label">CRC通过率:</span>
        <span class="value">{{ props.currentSignalSample.errFECRateLabel }}</span>
      </div>
      <div>
        <span class="label">信噪比:</span>
        <span class="value">{{ props.currentSignalSample.sigSnr }}</span>
      </div>
    </div>
    <div ref="chart" style="flex: 1;height: 100%"></div>
  </div>
</template>

<style scoped>
.container {
  border: 1px solid #EBEEF5;
  padding: 0.25rem;
  display: flex;
  align-items: center;
  height: 400px;
}

.label {
  display: inline-block;
  margin: 1px 10px 0 0;
  width: 30%;
  height: 30px;
  line-height: 28px;
  color: #A8ABB2;
  font-size: 14px;
  text-align: right
}

.value {
  display: inline-block;
  width: 60%;
  height: 30px;
  line-height: 28px;
  font-size: 14px;
}
</style>
