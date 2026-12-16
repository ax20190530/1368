<template>
  <DivTitle :titleName="titleName"/>
  <span v-show="false">{{ spotBeamUserCount }}</span>
  <div class="statistic-bg">
    <div class="pie-box">
      <div id="pie1-chart">

      </div>
      <div id="pie2-chart">

      </div>
      <div id="pie3-chart">

      </div>
      <div class="statistic-legend">
        <p v-for="(item, index) in baseDatas.data" :key="index">
          <span :style="{ 'backgroundColor': item.color }" class="icon-block"></span>
          <span>{{ item.label }}</span>
        </p>
      </div>
    </div>
    <div id="statistic-chart">

    </div>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {computed, onMounted, onUnmounted, reactive, ref, watch, nextTick} from "vue";
import * as echarts from "echarts";
import {useStore} from "vuex";

const store = useStore();

//查询用户信息
let spotBeamUserCount = computed(() => {
  let data = store.state.situationConfig.spotBeamUserCount;
  if (data && data.length) {
    nextTick(() => {
      initBarData(data);
      initPieData();
    })
  }
  return store.state.situationConfig.spotBeamUserCount
});

//处理chart数据的颜色
let baseDatas = reactive({
  data: []
})
let datas = reactive({
  data: []
});

let statisticChart = ref(null)

const titleName = ref('统计信息')

//处理柱状图颜色
function initColor(params) {
  return datas.data[params.dataIndex].color;
}

//构建柱状图数据
function initBarData(beams) {
  baseDatas.data = [];
  datas.data = [];
  let colorList = ['#daa520', '#4169e1', '#ff6347', '#0000cd', '#e3d484', '#E0FFFF', '#FFE4E1', '#FFFF66', '#66ff66', '#cc33cc', '#ff0000', '#6600cc', '#009900', '#99ffff']
  beams.forEach((beam, index) => {
    baseDatas.data.push({
      label: beam.spotBeamId,
      color: colorList[index]
    })
    beam.freqUserNums.forEach(beamPoint => {
      beamPoint.spotBeamId = beam.spotBeamId;
      beamPoint.color = colorList[index];
      datas.data.push(beamPoint);
    })
  })
  setBarData();
}

//柱状图赋值
function setBarData() {
  statisticChart.value && statisticChart.value.setOption({
    xAxis: [
      {
        // show: false,
        type: 'category',
        axisLabel: {
          fontSize: 10,
          rotate: 45,
          color: "#fff"
        },
        // nameTextStyle:{
        //   width:50
        // },
        axisLine: {
          lineStyle: {
            color: '#fff'
          }
        },
        width: 100,
        height: 100,
        data: datas.data.map(v => v.freq),
        axisLine: {
          show: false
        },
        markLine: {
          lineStyle: {
            color: 'red'
          }
        }
      }
    ],
    series: [
      {
        type: 'bar',
        data: datas.data.map(v => v.userNum),
        itemStyle: {
          color: initColor
        },
      }
    ]
  })
}

//初始化柱状图
const initStatisticChart = () => {
  var option = {
    tooltip: {},
    legend: {
      // show: true
    },
    grid: {
      left: 35,
      right: 0,
      bottom: 65,
      top: 10
    },
    xAxis: [
      {
        // show: false,
        type: 'category',
        axisLabel: {
          fontSize: 10,
          rotate: 45,
          color: "#fff"
        },
        // nameTextStyle:{
        //   width:50
        // },
        axisLine: {
          lineStyle: {
            color: '#fff'
          }
        },
        width: 100,
        height: 100,
        data: [],
        axisLine: {
          show: false
        },
        markLine: {
          lineStyle: {
            color: 'red'
          }
        }
      }
    ],
    yAxis: [
      {
        type: 'value',
        axisLabel: {
          fontSize: 10,
          color: "#fff"
        },
      }
    ],
    series: [
      {
        type: 'bar',
        data: [],
        itemStyle: {
          color: initColor
        },
      }
    ]
  };

  let chartDom = document.getElementById('statistic-chart')
  let myChart = echarts.init(chartDom)
  option && myChart.setOption(option)
  window.onresize = function () {
    myChart.resize()
  }
  statisticChart.value = myChart
}

//饼状图1
let pieChart1 = ref(null);

function initPie1() {
  let option = {
    grid: {
      left: 100,
    },
    tooltip: {
      trigger: 'item'
    },
    legend: {
      show: false,
      orient: 'vertical',
      left: 'left',
      textStyle: {
        color: '#fff'
      }
    },
    series: [{
      type: 'pie',
      radius: '50%',
      data: [
        {value: 0, name: 'LBB',},
        {value: 0, name: 'SBB',},
        {value: 0, name: 'FBB',},
        {value: 0, name: '未知',}
      ],
      label: {
        color: "#fff"
      }
    }]
  }
  let chartDom = document.getElementById('pie1-chart')
  let myChart = echarts.init(chartDom)
  option && myChart.setOption(option)
  window.onresize = function () {
    myChart.resize()
  }
  pieChart1.value = myChart
}

//饼状图2
let pieChart2 = ref(null);

function initPie2() {
  let option = {
    grid: {
      top: 0,
      right: 0,
    },
    tooltip: {
      trigger: 'item'
    },
    legend: {
      show: false,
      orient: 'vertical',
      left: 'left',
      textStyle: {
        color: '#fff'
      }
    },
    series: [{
      type: 'pie',
      radius: '50%',
      data: [
        {value: 0, name: '明终端',},
        {value: 0, name: '密终端',},
        {value: 0, name: '未知',}
      ],
      label: {
        color: "#fff"
      }

    }]
  }
  let chartDom = document.getElementById('pie2-chart')
  let myChart = echarts.init(chartDom)
  option && myChart.setOption(option)
  window.onresize = function () {
    myChart.resize()
  }
  pieChart2.value = myChart
}

//饼状图3
let pieChart3 = ref(null);

function initPie3() {
  let option = {
    grid: {
      right: 0,
    },
    tooltip: {
      trigger: 'item'
    },
    legend: {
      show: false,
      orient: 'vertical',
      left: 'left',
      textStyle: {
        color: '#fff'
      }
    },
    series: [{
      type: 'pie',
      radius: '50%',
      data: [
        {value: 0, name: '话音',},
        {value: 0, name: '短信',},
        {value: 0, name: '上网',}
      ],
      label: {
        color: "#fff"
      }

    }]
  }
  let chartDom = document.getElementById('pie3-chart')
  let myChart = echarts.init(chartDom)
  option && myChart.setOption(option)
  window.onresize = function () {
    myChart.resize()
  }
  pieChart3.value = myChart
}

//构建饼状图的数据
function initPieData() {
  let targetData = store.state.websocketData.targetList;
  let messageList = store.state.websocketData.messageList;
  setPie1Data(targetData || []);
  setPie2Data(targetData || []);
  setPie3Data(messageList || []);
}

/*************处理 LBB SBB FBB 未知饼状图*****************/
function setPie1Data(targetData) {
  const lbbData = targetData.filter(target => target?.ueClass === 1 || target?.ueClass === 2 || target?.ueClass === 3 || target?.ueClass === 10 || target?.ueClass === 11 || target?.ueClass === 12)
  const sbbData = targetData.filter(target => target?.ueClass === 4 || target?.ueClass === 6 || target?.ueClass === 7 || target?.ueClass === 13)
  const fbbData = targetData.filter(target => target?.ueClass === 5 || target?.ueClass === 8 || target?.ueClass === 9 || target?.ueClass === 14)
  const ubbData = targetData.filter(target => target?.ueClass === null);

  pieChart1.value && pieChart1.value.setOption({
    series: [{
      type: 'pie',
      radius: '50%',
      data: [
        {value: lbbData.length, name: 'LBB',},
        {value: sbbData.length, name: 'SBB',},
        {value: fbbData.length, name: 'FBB',},
        {value: ubbData.length, name: '未知',}
      ],
      label: {
        color: "#fff"
      }
    }]
  })
}

/*************处理 明终端 密终端 未知饼状图*****************/
function setPie2Data(targetData) {
  const clearData = targetData.filter(target => target?.cipherFlag === 0)
  const secretData = targetData.filter(target => target?.cipherFlag === 1)
  const unknownData = targetData.filter(target => target?.cipherFlag === 2 || target?.cipherFlag === null)

  pieChart2.value && pieChart2.value.setOption({
    series: [{
      type: 'pie',
      radius: '50%',
      data: [
        {value: clearData.length, name: '明终端',},
        {value: secretData.length, name: '密终端',},
        {value: unknownData.length, name: '未知',}
      ],
      label: {
        color: "#fff"
      }
    }]
  })
}

/*************处理 注册 话音 文本 视频饼状图*****************/
function setPie3Data(messageList) {
  const textData = messageList.filter(message => message?.serviceCode === 6 || message?.serviceCode === 7)
  const toneData = messageList.filter(message => message?.serviceCode === 1 || message?.serviceCode === 2 || message?.serviceCode === 3 || message?.serviceCode === 4 || message?.serviceCode === 8)
  const netData = messageList.filter(message => message?.serviceCode === 5)

  pieChart3.value && pieChart3.value.setOption({
    series: [{
      type: 'pie',
      radius: '50%',
      data: [
        {value: toneData.length, name: '话音',},
        {value: textData.length, name: '短信',},
        {value: netData.length, name: '上网',}
      ],
      label: {
        color: "#fff"
      }
    }]
  })
}


//初始化chart
function initBaseChart() {
  //柱状图
  initStatisticChart();
  //饼状图
  initPie1();
  initPie2();
  initPie3();
}

const qTimer = ref({})
onMounted(() => {
  // setTimeout(function () {
  //   store.dispatch('getSpotBeamUserCount');
  // }, 0)

  initBaseChart();
  store.dispatch('getSpotBeamUserCount');
  qTimer.value = setInterval(function () {
    store.dispatch('getSpotBeamUserCount');
  }, 5000)
})

onUnmounted(() => {
  statisticChart.value && statisticChart.value.dispose()
  pieChart1.value && pieChart1.value.dispose()
  pieChart2.value && pieChart2.value.dispose()
  clearInterval(qTimer.value)
})

// const targetList = computed(() => store.state.websocketData.targetList)
// watch(targetList,(value) => {
//   value = value || []
//   handleTargetData(value)
// }, { deep: true })

// const messageList = computed(() => store.state.websocketData.messageList)

// watch(messageList,(value) => {
//   value = value || []
//   handleMessageData(value)
// }, { deep: true })


// const handleTargetData = (data) => {
//   data = data || []
//   const clearData = data.filter(target => target?.cipherFlag === 1)
//   const secretData = data.filter(target => target?.cipherFlag === 0)
//   const unknownData = data.filter(target => target?.cipherFlag === null)
//   const lbbData = data.filter(target => target?.ueClass === 1 || target?.ueClass === 2 || target?.ueClass === 3 || target?.ueClass === 10 || target?.ueClass === 11 || target?.ueClass === 12)
//   const sbbData = data.filter(target => target?.ueClass === 4 || target?.ueClass === 6 || target?.ueClass === 7 || target?.ueClass === 13)
//   const fbbData = data.filter(target => target?.ueClass === 5 || target?.ueClass === 8 || target?.ueClass === 9 || target?.ueClass === 14)
//   const ubbData = data.filter(target => target?.ueClass === null)
//   let obj = {
//     assembleNum:data.length || 0,
//     clearNum: clearData.length || 0,
//     secretNum: secretData.length || 0,
//     unknownNum: unknownData.length || 0,
//     lbbNum: lbbData.length || 0,
//     sbbNum: sbbData.length || 0,
//     fbbNum: fbbData.length || 0,
//     ubbNum: ubbData.length || 0
//   }
//   changeChartData(obj,1)
// }

// const handleMessageData = (data) => {
//   data = data || []
//   const textData = data.filter(message => message?.serviceCode === 6 || message?.serviceCode === 7)
//   const toneData = data.filter(message => message?.serviceCode === 1 || message?.serviceCode === 2 || message?.serviceCode === 3 || message?.serviceCode === 4 || message?.serviceCode === 8)
//   const netData = data.filter(message => message?.serviceCode === 5)
//   let obj = {
//     textNum:textData.length || 0,
//     toneNum:toneData.length || 0,
//     netNum:netData.length || 0
//   }
//   changeChartData(obj,2)
// }

// const changeChartData = (obj,type) => {
//   if (!statisticChart.value)return;
//   let myChart = statisticChart.value
//   if (type === 1) myChart.setOption({title: {text:`总用户数:${obj.assembleNum}`},series: [{},{data: [
//         {value:obj.clearNum,name:'明终端'},
//         {value:obj.secretNum,name:'密终端'},
//         {value:obj.unknownNum,name:'未知'}
//       ]},{data: [
//         {value:obj.ubbNum,name:'未知'},
//         {value:obj.sbbNum,name:'SBB'},
//         {value:obj.fbbNum,name:'FBB'},
//         {value:obj.lbbNum,name:'LBB'}
//       ]}]})
//   else myChart.setOption({series: [{data: [obj.textNum,obj.toneNum,obj.netNum]},{},{}]})
// }
</script>
<style lang="scss" scoped>
.statistic-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: #1a3f72 solid 2px;
  background: var(--bgColor3);
  box-sizing: border-box;
  padding: 10px;
  display: flex;
  flex-direction: column;

  p {
    margin: 0px;
  }

  .pie-box {
    display: flex;
    height: 28%;
    width: 100%;

    #pie1-chart {
      width: 30%;
      height: 100%;
    }

    #pie2-chart {
      width: 30%;
      height: 100%;
    }

    #pie3-chart {
      width: 30%;
      height: 100%;
    }


    .statistic-legend {
      width: 50%;
      height: 72%;
      display: flex;
      justify-content: center;
      flex-wrap: wrap;
      align-items: flex-end;

      p {
        margin-left: 10px;
        display: flex;
        align-items: end;
        margin-bottom: 10px;
      }

      span {
        display: block;
        line-height: 16px;
      }

      .icon-block {
        margin-right: 5px;
        line-height: 16px;
        width: 16px;
        height: 16px;
        display: inline-block;
      }
    }
  }

  #statistic-chart {
    height: 80%;
    width: 100%;
  }
}
</style>