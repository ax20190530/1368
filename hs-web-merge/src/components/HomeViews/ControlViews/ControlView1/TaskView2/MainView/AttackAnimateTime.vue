<template>
  <div class="attack-time-container">
    <div class="time">
      <div class="digit hour">
        <div class="segment" v-for="item in 7" :class="{ 'on': times[0] && times[0].indexOf(item) > -1 }"></div>
      </div>
      <div class="digit hour" style="margin-right:20px">
        <div class="segment" v-for="item in 7" :class="{ 'on': times[1] && times[1].indexOf(item) > -1 }"></div>
      </div>
      <div class="separator" :class="{ 'on': props.time != '' }">
        <span></span>
        <span></span>
      </div>
      <div class="digit minutes">
        <div class="segment" v-for="item in 7" :class="{ 'on': times[2] && times[2].indexOf(item) > -1 }"></div>
      </div>
      <div class="digit minutes" style="margin-right:20px">
        <div class="segment" v-for="item in 7" :class="{ 'on': times[3] && times[3].indexOf(item) > -1 }"></div>
      </div>
      <div class="separator" :class="{ 'on': props.time != '' }">
        <span></span>
        <span></span>
      </div>
      <div class="digit seconds">
        <div class="segment" v-for="item in 7" :class="{ 'on': times[4] && times[4].indexOf(item) > -1 }"></div>
      </div>
      <div class="digit seconds">
        <div class="segment" v-for="item in 7" :class="{ 'on': times[5] && times[5].indexOf(item) > -1 }"></div>
      </div>
    </div>
  </div>
</template>
<script setup>
import {computed, onMounted, onUnmounted, reactive, ref, watch} from "vue";

const props = defineProps({
  time: String
})

const emits = defineEmits(['changeBtn'])
var digitSegments = [
  [1, 2, 3, 4, 5, 6],
  [2, 3],
  [1, 2, 7, 5, 4],
  [1, 2, 7, 3, 4],
  [6, 7, 2, 3],
  [1, 6, 7, 3, 4],
  [1, 6, 5, 4, 3, 7],
  [1, 2, 3],
  [1, 2, 3, 4, 5, 6, 7],
  [1, 2, 7, 3, 6, 4]
]

watch(() => props.time, (value) => {
  if (value) {
    let timeArr = value.split(':');
    let hour = timeArr[0];
    let minute = timeArr[1];
    let seconds = timeArr[2];
    setNumber([digitSegments[hour[0]], digitSegments[hour[1]], digitSegments[minute[0]], digitSegments[minute[1]], digitSegments[seconds[0]], digitSegments[seconds[1]]]);
  } else {
    // console.log("666" + hour + minute + seconds)
    setNumber([[], [], [], [], [], []]);
  }
})

// let separatoState = ref(true);
// setInterval(() => {
//   console.log(props.time)
//   if (props.time) {
//     separatoState.value = !separatoState.value;
//   }
//   else{
//     separatoState.value = false;
//   }
// }, 500);

onMounted(function () {
  // const dayjs = require('dayjs')
  // setInterval(() => {
  //   console.log(minute1);
  //   let time = new Date();
  //   let hour = dayjs(time).format('HH')
  //   setNumber(hour1.value, hour[0])
  //   setNumber(hour2.value, hour[1])
  //   let minute = dayjs(time).format('mm')
  //   setNumber(minute1.value, minute[0])
  //   setNumber(minute2.value, minute[1])
  //   let seconds = dayjs(time).format('ss')
  //   setNumber(seconds1.value, seconds[0])
  //   setNumber(seconds2.value, seconds[1])
  //   console.log(hour + minute + seconds)
  // }, 1000);
  // setInterval(function () {
  //   setNumber(hour1.value, 1);
  //   setNumber(hour2.value, 2);
  //   setNumber(minute1.value, 3);
  //   setNumber(minute2.value, 4);
  //   setNumber(seconds1.value, 5);
  //   setNumber(seconds2.value, 6);
  // }, 1000)

  // setInterval(function () {
  //   setNumber(hour1.value, 7);
  //   setNumber(hour2.value, 7);
  //   setNumber(minute1.value, 7);
  //   setNumber(minute2.value, 7);
  //   setNumber(seconds1.value, 7);
  //   setNumber(seconds2.value, 7);
  // }, 1000)


})


let times = ref([]);


var setNumber = function (date) {
  times.value = date;


  // var segments = digit.querySelectorAll('.segment');
  // var current = parseInt(digit.getAttribute('data-value'));

  // if (!isNaN(current) && current != number) {
  //   digitSegments[current].forEach(function (digitSegment, index) {
  //     setTimeout(function () {
  //       segments[digitSegment - 1].classList.remove('on');
  //     }, index * 45)
  //   });
  // }

  // if (isNaN(current) || current != number) {
  //   setTimeout(function () {
  //     digitSegments[number].forEach(function (digitSegment, index) {
  //       setTimeout(function () {
  //         segments[digitSegment - 1].classList.add('on');
  //       }, index * 45)
  //     });
  //   }, 250);
  //   digit.setAttribute('data-value', number);
  // }

  // digitSegments[number].forEach(function (digitSegment, index) {
  //   setTimeout(function () {
  //     segments[digitSegment - 1].classList.add('on');
  //   }, index * 45)
  // });
}


onMounted(function () {
  // init()
})

</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');

.attack-time-container {
  // position: fixed;
  z-index: 111;
  transform: scale(0.2);
  // transform: scaleX(-1);

  .time {
    background-color: #000;
    height: 200px;
    position: absolute;
    top: 40%;
    left: 50%;
    width: 900px;
    margin-left: -450px;
    margin-top: -100px;
    text-align: center;
    display: flex;
    border: 20px solid var(--bgColor2);
    box-shadow: -3px 16px 160px rgb(11, 75, 190);
  }

  .time .digit {
    width: 120px;
    height: 200px;
    margin: 0 5px;
    position: relative;
    display: inline-block;
  }


  .digit .segment {
    background: #00FF00;
    border-radius: 5px;
    position: absolute;
    opacity: 0.2;
    transition: opacity 0.2s;
    -webkit-transition: opacity 0.2s;
    -ms-transition: opacity 0.2s;
    -moz-transition: opacity 0.2s;
    -o-transition: opacity 0.2s;
  }

  .digit .segment.on {
    box-shadow: 0 0 30px rgba(0, 255, 0, 0.1);
    transition: opacity 0s;
    -webkit-transition: opacity 0s;
    -ms-transition: opacity 0s;
    -moz-transition: opacity 0s;
    -o-transition: opacity 0s;
    opacity: 1;
  }


  .time .separator {
    margin-top: 70px;
    display: flex;
    flex-direction: column;
    opacity: 0.6;

    span {
      width: 20px;
      height: 20px;
      background: #00FF00;
      border-radius: 50%;
      display: inline-block;
      position: relative;

      &:nth-child(2) {
        margin-top: 30px;
      }
    }

    &.on {
      animation-name: bulingbuling;
      animation-duration: 1s;
      animation-iteration-count: infinite;
      animation-timing-function: step-start;
    }

  }


  .digit .segment:nth-child(1) {
    top: 10px;
    left: 20px;
    right: 20px;
    height: 10px;
  }

  .digit .segment:nth-child(2) {
    top: 20px;
    right: 10px;
    width: 10px;
    height: 75px;
    height: calc(50% - 25px);
  }

  .digit .segment:nth-child(3) {
    bottom: 20px;
    right: 10px;
    width: 10px;
    height: 75px;
    height: calc(50% - 25px);
  }

  .digit .segment:nth-child(4) {
    bottom: 10px;
    right: 20px;
    height: 10px;
    left: 20px;
  }

  .digit .segment:nth-child(5) {
    bottom: 20px;
    left: 10px;
    width: 10px;
    height: 75px;
    height: calc(50% - 25px);
  }

  .digit .segment:nth-child(6) {
    top: 20px;
    left: 10px;
    width: 10px;
    height: 75px;
    height: calc(50% - 25px);
  }

  .digit .segment:nth-child(7) {
    bottom: 95px;
    bottom: calc(50% - 5px);
    right: 20px;
    left: 20px;
    height: 10px;
  }
}


//闪烁动画
@keyframes bulingbuling {

  0%,
  100% {
    opacity: 1;
  }

  50% {
    opacity: 0.5;
  }
}
</style>