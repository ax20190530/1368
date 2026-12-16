<template>
  <div class="trans-seciver-content">
    <div style="display: flex;" v-if="!powerData">
      <div class="light"/>
      <p>
        未配置
      </p>
    </div>
    <div style="display: flex;" v-else>
      <div class="light" :class="powerData?.status === 1 ? 'green':'orange'"/>
      <div>
        <p style="margin-bottom: 3px">
          <span>接收衰减：</span><span>{{ powerData.jssj }}dB</span>
        </p>
        <p style="margin-bottom: 3px">
          <span style="margin-bottom: 10px">功放衰减：</span><span>{{ powerData.gfsj }}dB</span>
        </p>
        <p>
          <span>工作模式：</span><span>{{ powerData.tr === 1 ? '接收' : '收发' }}</span>
        </p>
      </div>
    </div>
  </div>
</template>
<script setup>

import {ref, computed, watch} from 'vue';
import {useStore} from "vuex";

const store = useStore();

let signalChainStatus = computed(() => store.state.systemConfig.signalChainStatus);
watch(signalChainStatus, value => {
  value = value || []
  powerData.value = value[props.index];
})

const props = defineProps(['model', 'index']);

let defineKey = computed(() => function (key) {
  let newKey;
  if (key == 'JSSJ') newKey = '接收衰减';
  if (key == 'GFSJ') newKey = '功放衰减';
  if (key == 'TR') newKey = '工作模式';
  if (key == 'RST') newKey = '复位';
  return newKey;
})

let defineValue = computed(() => function (key, value) {
  let newValue = value;
  if (key == 'TR') newValue = value == 1 ? '接收' : '收发';
  return newValue;
})

let powerData = ref(0);

</script>

<style lang="scss" scoped>
.trans-seciver-content {
  // padding:5px;
  transform: scale(0.2) translate(-203px, -83px);
  width: 100px;
  height: 50px;
  // padding:10px;
  background-color: rgba(11, 75, 143, 0.7);
  border: 1px solid #00f900;
  font-size: 8.5px;

  p {
    padding: 0px 5px;
    padding-top: 4px;
  }
}

.light {
  margin: 4px 0 0 4px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  position: relative;
  background: radial-gradient(circle at center, rgba(255, 255, 255, 0.3) 5%, rgba(0, 0, 0, 0.8) 80%);
  box-shadow: inset 0 2px 6px rgba(0, 0, 0, 0.6), 0 0 10px rgba(255, 255, 255, 0.1);
  z-index: 999;
}

/* 高光效果 */
.light::before {
  content: "";
  position: absolute;
  top: 2.5px;
  left: 2.5px;
  width: 2.5px;
  height: 2.5px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.6);
  box-shadow: 0 0 8px rgba(255, 255, 255, 0.3);
}

/* 绿色灯光效果 */
.green {
  background: radial-gradient(circle at center, #00ff00 5%, rgba(1, 23, 46, 0.8) 80%);
  box-shadow: 0 0 20px #00ff00, inset 0 2px 6px rgba(1, 23, 46, 0.6);
  animation: breath-green 1s infinite alternate ease-in-out;
}

@keyframes breath-green {
  0% {
    box-shadow: 0 0 10px rgba(0, 255, 0, 0.5), inset 0 2px 6px rgba(0, 0, 0, 0.6);
    opacity: 0.8;
  }
  100% {
    box-shadow: 0 0 30px rgba(0, 255, 0, 1), inset 0 2px 6px rgba(0, 0, 0, 0.6);
    opacity: 1;
  }
}

/* 橙色灯光效果 */
.orange {
  background: radial-gradient(circle at center, #ff9900 5%, rgba(1, 23, 46, 0.8) 80%);
  box-shadow: 0 0 20px #ff9900, inset 0 2px 6px rgba(1, 23, 46, 0.6);
  animation: breath-orange 1s infinite alternate ease-in-out;
}

@keyframes breath-orange {
  0% {
    box-shadow: 0 0 10px rgba(255, 153, 0, 0.5), inset 0 2px 6px rgba(1, 23, 46, 0.6);
    opacity: 0.8;
  }
  100% {
    box-shadow: 0 0 30px rgba(255, 153, 0, 1), inset 0 2px 6px rgba(1, 23, 46, 0.6);
    opacity: 1;
  }
}
</style>