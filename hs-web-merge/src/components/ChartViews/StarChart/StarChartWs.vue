<template/>
<script setup>
import {onBeforeUnmount, onMounted, reactive} from "vue";
import {ElMessage} from "element-plus";
import {isString} from "@/utils/ChecksUtils";
import {stringToJson} from "@/utils/CommonUtils";

import {useStore} from "vuex";
const store = useStore();

const emits = defineEmits(['titleIndex'])

const props = defineProps({
  channelNo: Object
})


const wsService = reactive({
  connecting: false,
  channel: null
})

const initWebsocket = () => {

  if (wsService.connecting) return
  const webSocket = new WebSocket(`ws://${store.state.sysConfig.socketIp || window.location.hostname}:${store.state.sysConfig.socketPort || '9090'}/star/${props.channelNo}`);
  wsService.channel = webSocket
  webSocket.binaryType = "arraybuffer"

  webSocket.onopen = (e) => {
    wsService.connecting = true
    console.log("Websocket connected")
  }

  webSocket.onmessage = (e) => {
    let res = e.data
    if (isString(res)) {
      res = stringToJson(res)
      if (!res) return;
      const {code, data, level, msg} = res
      if (level && msg) ElMessage({message: msg, type: level})
      switch (code) {
        case 0x01:
          if (!data) return;
          emits('returnStarChart',data)
          break;
      }

      webSocket.onclose = () => {
        // wsService.connecting = false
        // setTimeout(() => {
        //   initWebsocket()
        // }, 3000)
      }

      webSocket.onerror = (e) => {
      }
    }
  }
}

onMounted(() => {
  initWebsocket()
})

onBeforeUnmount(()=>{
  console.log(111)
  if (wsService.channel){
    wsService.channel.close()
    wsService.channel = null
    emits('returnStarChart',[[1, 1], [-1, 1], [1, -1], [-1, -1]])
  }
})

</script>