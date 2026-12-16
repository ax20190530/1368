<script setup>
import { computed } from 'vue'
import { useStore } from 'vuex'
import SpectrumWebSocket from '@/components/Spectrum/SpectrumWebSocket.vue'

const store = useStore()

// 频谱服务地址：优先取配置中的 socketIp / socketPort，未配置时使用当前访问的主机名与后端默认端口
const socketUrl = computed(() => {
  const { socketIp, socketPort } = store.state.sysConfig || {}
  return `ws://${socketIp || window.location.hostname}:${socketPort || '8088'}/FFT`
})

const report = error => console.error(error.message)
</script>
<template>
  <SpectrumWebSocket :url="socketUrl" :fps="1" width="100%" height="100%" @error="report" />
</template>
