<template>
  <div class="attack-animate-container">
    <!--  -->
    <div class="mask" v-if="props.state == 3 || props.state == 1">
      <span class="mask-title">{{ props.state == 1 ? '启动中...' : '停止中...' }}</span>
    </div>
    <div class="warn-box">
      <div class="warning"></div>
      <div class="base">
        <button id="activate" @click.stop="changeBtn" :class="{ 'pushed': props.state == 2 || props.state == 1 }">
          <span></span>
        </button>
      </div>
      <div class="box" id="cover" @click.stop="changeCover" :class="{ 'opened': cover }">
        <div></div>
        <div></div>
        <div></div>
        <div></div>
        <div></div>
        <div></div>
        <span></span><span></span>
      </div>
    </div>
  </div>
</template>
<script setup>
import {computed, onMounted, onUnmounted, reactive, ref, watch, watchEffect} from "vue";

const props = defineProps({
  state: Number
})
const emits = defineEmits(['changeBtn'])


//壳子的开关
let cover = ref(false);

function changeCover() {
  cover.value = !cover.value;
}

function changeBtn() {
  emits('changeBtn', props.state)
}

watchEffect(() => {
  //当任务开始时，即按钮变红时，壳子盖上
  if (props.state == 2) {
    cover.value = false;
  }
})


//初始化事件
// function init() {
//   // var cover = document.getElementById("cover");
//   // //壳子事件
//   // cover.addEventListener("click", function () {
//   //   if (this.className == "box") this.classList.add("opened");
//   //   else this.classList.remove("opened");
//   // });

//   // var btn = document.getElementById("activate");
//   //按钮事件
//   activate.addEventListener("click", function () {
//     console.log(this.classList);
//     let index = Array.from(this.classList).indexOf('pushed')
//     if (index > -1) {
//       this.classList.remove("pushed");
//       emits('changeBtn', false);
//     }
//     else {
//       this.classList.add("pushed");
//       emits('changeBtn', true);
//     }
//   });

//   // setTimeout(function () {
//   //   cover.classList.remove("opened");
//   // }, 100);


// }


onMounted(function () {
  // init()
})

</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');

.attack-animate-container {
  position: relative;

  .mask {
    left: -20%;
    top: 20%;
    position: absolute;
    width: 81%;
    height: 81%;
    background-color: rgba(0, 0, 0, 0.5);
    z-index: 100;
    font-size: 18px;
    transform: scaleX(-1);
    color: #ffffff;
    display: flex;
    justify-content: center;
    align-items: center;
    font-weight: bold;

    transform: rotateX(-35deg) rotateY(45deg) rotateZ(0deg) rotate3d(1, 0, 0, 90deg);
    transform-origin: center top;
    transform-style: preserve-3d;

    .mask-title {
      transform: scaleX(-1);
    }
  }

  width: 100%;
  height: 100%;
  font-size: 3.5px;
  z-index: 99;
}

.warn-box {
  margin: 0;
  padding: 0;
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
}

.base {
  background: #cacaca;
  width: 20em;
  border-radius: 27em;
  box-shadow: 0 6em 0.15em 0em #777, 0 4em 0.15em 0em #777, 0 2em 0.15em 0em #777;
  padding: 0em 2em 2em 2em;
  z-index: 1;
  transform: rotateX(60deg) rotateZ(0deg);
  margin-top: -4.5em;
  height: 22em;
}

button#activate {
  margin-left: -1.5px;
  background: #41dce1;
  border: 0;
  width: 5.5em;
  height: 4em;
  border-radius: 100%;
  position: relative;
  cursor: pointer;
  outline: none;
  z-index: 2;
  box-shadow: 0 0.9em 0.15em 0em #0b4b8f, 0 0.2em 0.15em 0em #0b4b8f;
  top: 0em;
  border: 0.5em solid var(--warnBtnColor);
  transition: all 0.25s ease 0s;
}

button#activate:hover {
  box-shadow: 0 0.1em 0.1em 0em #0b4b8f, 0 0.1em 0.1em 0em #0b4b8f;
  top: 0.5em;
  transition: all 0.5s ease 0s;
}

button#activate:active,
button#activate.pushed {
  box-shadow: 0 0.1em 0.1em 0em #0b4b8f, 0 0.1em 0.1em 0em #0b4b8f;
  top: 0.5em;
  transition: all 0.25s ease 0s;
}

button#activate.pushed {
  box-shadow: 0 0 20px 10px #ff3c3c, 0 0 20px 26px #ff2828;
  background: #ff0000;
  border-bottom: 3px solid #00000020;
}

// button#activate {
//   background: #ccc;
//   border: 0;
//   width: 5.2em;
//   height: 4em;
//   border-radius: 100%;
//   position: relative;
//   cursor: pointer;
//   outline: none;
//   z-index: 2;
//   // box-shadow: 0 4em 0.15em 0em #0b4b8f, 0 2em 0.15em 0em #0b4b8f;
//   box-shadow: 0 0.9em 0.15em 0em red, 0 0.2em 0.15em 0em red;
//   top: -0.9em;
//   border: 0.5em solid red;
//   transition: all 0.25s ease 0s;
// }

// button#activate:hover {
//   transition: all 0.5s ease 0s;
//   box-shadow: 0 0.1em 0.1em 0em #0b4b8f, 0 0.1em 0.1em 0em #0b4b8f;
//   top: 0em;
// }

// button#activate:active,
// button#activate.pushed {
//   box-shadow: 0 0.1em 0.1em 0em #0b4b8f, 0 0.1em 0.1em 0em #0b4b8f;
//   top: 0.5em;
//   transition: all 0.25s ease 0s;
// }

// button#activate.pushed {
//   box-shadow: 0 0.1em 0.1em 0em red, 0 0.1em 0.1em 0em red;
//   background: red;
//   // border-bottom: 3px solid #00000020;
// }


.box {
  transform: rotateX(-35deg) rotateY(45deg) rotateZ(0deg) rotate3d(1, 0, 0, 90deg);
  transform-origin: center top;
  transform-style: preserve-3d;
  width: 45em;
  position: absolute;
  z-index: 5;
  margin-top: 27em;
  transition: transform 1s ease 0s;
  cursor: pointer;
  height: 45em;
  margin-left: -32em;
}

.box.opened {
  transform: rotateX(-35deg) rotateY(45deg) rotateZ(0deg) rotate3d(1, 0, 0, 180deg);
}

.box div {
  position: absolute;
  width: 45em;
  height: 45em;
  background: #00bcd47d;
  opacity: 0.5;
  border: 3px solid #00a4b9;
  border-radius: 3px;
  box-sizing: border-box;
  box-shadow: 0 0 3px 0 #00bcd48a;
}

.box > div:nth-child(1) {
  opacity: 0;
}

.box > div:nth-child(2) {
  transform: rotateX(90deg) translate3d(0px, 5em, 5em);
  height: 10em;
}

.box > div:nth-child(3) {
  transform: rotateX(0deg) translate3d(0, 0, 10em);
}

.box > div:nth-child(4) {
  transform: rotateX(270deg) translate3d(0px, -5em, 40em);
  height: 10em;
}

.box > div:nth-child(5) {
  transform: rotateY(90deg) translate3d(-5em, 0, 40em);
  width: 10em;
}

.box > div:nth-child(6) {
  transform: rotateY(-90deg) translate3d(5em, 0em, 5em);
  width: 10em;
}


.warning {
  position: absolute;
  z-index: 0;
  width: 45em;
  height: 45em;
  background: repeating-linear-gradient(-45deg, black, black 3em, yellow 3em, yellow 6em);
  transform: rotateX(-35deg) rotateY(45deg) rotateZ(0deg) rotate3d(1, 0, 0, 90deg);
  box-shadow: 0 0 0 3em #0b4b8f;
}

.warning:before {
  content: "";
  width: 80%;
  height: 80%;
  background: linear-gradient(45deg, #000000 0%, #414141 74%);
  float: left;
  margin-top: 10%;
  margin-left: 10%;
  border: 1em solid yellow;
  border-radius: 1em;
  box-sizing: border-box;
}


.box > span:before,
.box > span:after {
  content: "";
  width: 5em;
  height: 1.5em;
  background: #103e4480;
  position: absolute;
  margin-left: 6em;
  border-radius: 0 0 5px 5px;
}

.box > span:after {
  margin-left: 36em;
}

.box > span {
  transform: rotateX(89deg) translate(0.3em, 0.3em);
  position: absolute;
}

@keyframes highlight {
  50% {
    box-shadow: 0 0 15px 5px #fff;
  }
}

@keyframes blink {
  50% {
    opacity: 0;
  }
}

@keyframes refresh {
  0% {
    opacity: 0;
  }

  50% {
    opacity: 0;
  }

  100% {
    opacity: 1;
  }
}

@keyframes warning-ligth {
  0% {
    box-shadow: 0 0 0 100em #ff000060, 0 0 0 5em #ff000060;
  }

  50% {
    box-shadow: 0 0 0 100em #ff000020, 0 0 0 5em #ff000020;
  }
}


@media screen and (max-width: 1680px) {
  .attack-animate-container {
    font-size: 3px;
  }

  button#activate {
    margin-left: 0px;
    width: 4.5em;
    top: -0.5em;
  }

  button#activate:hover {

    top: 0em;
  }
}

@media screen and (max-width: 1440px) {
  .attack-animate-container {
    font-size: 2.5px;

    button#activate {
      margin-left: 3px;
      width: 3.4em;
      top: -0.9em;
    }

    button#activate:hover {

      top: 0em;
    }
  }
}
</style>