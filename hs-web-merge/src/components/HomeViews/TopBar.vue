<template>
  <div className="bar-bg">
    <span className="time-margin">位置：{{ city.properties ? city.properties.name : '未知位置' }}</span>
    <span className="time-margin">北京时间：{{ localDate || '0000-00-00 00:00:00' }}</span>
    <span>UTC时间：{{ utcDate || '0000-00-00 00:00:00' }}</span>
  </div>
</template>
<script setup>
import {computed, watch} from "vue";
import {useStore} from "vuex";
import {onMounted, onUnmounted, reactive} from "vue";

const store = useStore();

const sysStatus = computed(() => store.state.websocketData.sysStatus)
watch(sysStatus, value => {
  if (!value) return
  getTimeStr(value)
})

const localDate = computed(() => store.state.websocketData.localDate)

const utcDate = computed(() => store.state.websocketData.utcDate)

const deviceLocation = computed(() => store.state.websocketData.deviceLocation)

async function getCity() {
  //查询城市区划json
  await store.dispatch('getCityJSON');
  //查询经纬度
  await store.dispatch('getPosition');
}

getCity();

//位置
const city = computed(() => store.state.city)

const locationTime = reactive({
  timer: null
})

const getTimeStr = (data) => {
  const dayjs = require('dayjs')
  const localDate = dayjs(data).format('YYYY-MM-DD HH:mm:ss')
  store.commit('setLocalDate', {date: localDate, timeStamp: data})
}

const initDeviceLocation = () => {
  locationTime.timer = setInterval(() => {
    store.dispatch('getPosition');
  }, 5000)
}


onUnmounted(() => {
  if (!locationTime.timer) return
  clearInterval(locationTime.timer)
  locationTime.timer = null
})

onMounted(() => {
  initDeviceLocation()
})

</script>
<style scoped lang="scss">
.bar-bg {
  position: absolute;
  height: 3rem;
  color: #00F7FF;
  top: 65px;
  right: 1.5rem;
  display: flex;
  align-items: center;

  .time-margin {
    margin-right: 10px;
  }
}
</style>