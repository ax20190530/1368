<template>
  <DivTitle :titleName="titleName"/>
  <div class="content-bg" v-loading="loading">
    <el-empty class="msg-empty" v-if="message.msgType === -1"/>
    <el-empty class="msg-empty" description="未知报文" v-if="message.msgType === 0"/>
    <div class="msg-btn" v-if="message.msgType === 5 || message.msgType === 6">
      <el-link class="text-pointer" :icon="Download" type="primary" @click="exportTableData">{{ message.fileName }}</el-link>
    </div>
    <div class="msg-text" v-if="message.msgType === 7">
      <el-input disabled type="textarea" resize="none" :input-style="{ height: '100%', minHeight: '100%' }"
                v-model="message.data"/>
    </div>
    <div class="msg-play" v-if="message.msgType === 1 || message.msgType === 2 || message.msgType === 3 || message.msgType === 4 || message.msgType === 8">
      <div class="audio-picture">
        <div id="wavesurfer" class="wavesurfer-bg"/>
        <div id="wavesurfer-timeline" class="wavesurfer-timeline-bg"></div>
      </div>
      <div class="control-bg">
        <div>
          <svg-icon class="play-icon" :name="msgPlay.play ? 'audio-pause' : 'audio-play'"
                    @click="wavesurferPlayPause"/>
          <svg-icon class="play-icon" name="audio-stop" @click="wavesurferEnded"/>
        </div>
        <div class="duration-time">
          <el-text>{{ msgPlay.current }} / {{ msgPlay.duration }}</el-text>
        </div>
        <div style="display: flex">
          <span class="play-icon speed-icon" :class="msgPlay.speed === 1 ? '' : 'speed-icon-selected'" @click="wavesurferSpeed">X2</span>
          <el-popover width="65" :popper-style="{ minWidth: '65px' }" :show-arrow="false" trigger="click">
            <template #reference>
              <div class="table-icon">
                <svg-icon class="play-icon high-icon" name="volume-cross"/>
              </div>
            </template>
            <el-slider v-model="msgPlay.volume" vertical height="150px" @change="wavesurferVolume"/>
          </el-popover>
        </div>
      </div>
    </div>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {onMounted, onUnmounted, reactive, ref, watch, computed} from "vue";
import {deepClone, formatTime} from "@/utils/commonUtil";
import {ElMessage} from "element-plus";
import WaveSurfer from 'wavesurfer.js'
import TimelinePlugin from "wavesurfer.js/plugins/timeline";
import SvgIcon from "@/components/SvgIcon/index.vue";
import {download} from "@/api/Minio/Minio";
import {Download} from "@element-plus/icons-vue";
import {downloadMessage} from "@/api/HomeViews/NewspaperViews/NewspaperViews";
import dayjs from "dayjs";

const emits = defineEmits(['setLoading'])

const props = defineProps({
  tableRow: Object,
  loading: Boolean
})


let loading = computed(() => props.loading || false);

watch(() => props.tableRow, (value) => {
  value = deepClone(value) || null
  const wave = wavesurfer.value
  if (wave) clearWavesurfer()
  if (value === null) return;
  message.msgType = value.serviceCode
  if (message.msgType === 5 || message.msgType === 6){
    message.fileName = value.fileNo
    message.id = value.id
    return;
  }
  if (value.serviceCode === 7) {
    message.data = value.processFilePath
    return;
  }
  handelContent(value.serviceCode, value.processFilePath)
})

const titleName = ref('报文内容')

const message = reactive({
  fileName: '',
  fileUrl: '',
  msgType: -1,
  id: -1,
  data: ''
})

const wavesurfer = ref()

const msgPlay = reactive({
  play: false,
  current: '00:00:00',
  duration: '00:00:00',
  volume: 100,
  mute: false,
  speed: 1
})

const handelContent = (code, fileUrl) => {
  if (fileUrl === null) {
    message.msgType = -1
    message.data = ''
    ElMessage.warning("还原报文的音频丢失")
    return;
  }
  message.fileName = fileUrl
  message.fileUrl = fileUrl
  if (code === 1 || code === 2 || code === 3 || code === 4 || code === 8) handelAudio(fileUrl)
}

function exportTableData() {
  downloadMessage([{serviceCode: message.msgType, id: message.id}]).then(res => {
    let blob = res;
    if (!blob) return;
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `${dayjs(new Date()).format('YYYY-MM-DD HH:mm:ss')}.zip`;
    document.body.appendChild(a);
    a.click();
    a.remove();
    window.URL.revokeObjectURL(url);

  })
}

const handelAudio = (fileUrl) => {
  const bucket = 'bgan-data'
  const fileArr = fileUrl.split(bucket)
  if (fileArr.length !== 2) return
  let obj = {
    bucket: bucket,
    fileUrl: fileArr[1]
  }
  emits('setLoading', true);
  download(obj).then((blob) => {
    if (!blob) return;
    const url = window.URL.createObjectURL(blob);
    initWavesurfer(url)
    emits('setLoading', false);
  }).catch((e) => {
    ElMessage.error(`文件${message.fileName}不存在`)
    console.log(e)
    emits('setLoading', false);
  })
}

//音频播放 暂停
const wavesurferPlayPause = () => {
  if (checkWavesurfer()) return;
  let wave = wavesurfer.value
  wave.playPause()
  msgPlay.play = !msgPlay.play
}
//音频停止
const wavesurferEnded = () => {
  if (checkWavesurfer()) return;
  let wave = wavesurfer.value
  wave.stop()
  msgPlay.play = false
  msgPlay.current = '00:00:00'
}

const wavesurferVolume = () => {
  if (checkWavesurfer()) return;
  let wave = wavesurfer.value
  wave.setVolume(msgPlay.volume / 100)
}

const wavesurferSpeed = () => {
  if (checkWavesurfer()) return;
  let wave = wavesurfer.value
  if (msgPlay.speed === 1) msgPlay.speed = 2
  else msgPlay.speed = 1
  wave.setPlaybackRate(msgPlay.speed)
}

const checkWavesurfer = () => {
  let check = false
  if (wavesurfer.value === undefined || wavesurfer.value === null || message.fileUrl === null || message.fileUrl === '') check = true;
  return check;
}

const initWavesurfer = (fileUrl) => {
  const waveBg = document.getElementById("wavesurfer");
  const wave = WaveSurfer.create({
    height: waveBg.clientHeight / 2,
    container: '#wavesurfer',
    waveColor: '#43DE97',
    progressColor: '#d3d3d3',
    fillParent: true,
    normalize: true,
    audioRate: msgPlay.speed,
    volume: msgPlay.volume / 100,
    plugins: [
      TimelinePlugin.create({
        container: '#wavesurfer-timeline',
        secondaryLabelOpacity: 1
      })
    ],
    splitChannels: {
      overlay: false
    }
  })
  wave.load(fileUrl)
  wave.on('ready', function () {
    msgPlay.duration = formatTime(wave.getDuration())
  })
  wave.on('finish', function () {
    msgPlay.play = false
    msgPlay.current = '00:00:00'
    wave.stop()
  })
  wave.on('audioprocess', function () {
    msgPlay.current = formatTime(wave.getCurrentTime())
  })
  wave.on('click', function () {
    msgPlay.current = formatTime(wave.getCurrentTime())
  })
  wavesurfer.value = wave
}

const clearWavesurfer = () => {
  const wave = wavesurfer.value
  if (wave) {
    wave.destroy()
    wavesurfer.value = undefined
  }
  message.fileUrl = ''
  msgPlay.play = false
  msgPlay.current = '00:00:00'
  msgPlay.duration = '00:00:00'
  msgPlay.mute = false
}

onMounted(() => {
  window.addEventListener('resize', function () {
    const waveBg = document.getElementById("wavesurfer");
    const wave = wavesurfer.value;
    if (wave) {
      wave.setOptions({height: waveBg.clientHeight / 2})
    }
  })
})

onUnmounted(() => {
  const wave = wavesurfer.value
  if (wave) clearWavesurfer()
})
</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');

.content-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  box-sizing: border-box;

  .msg-empty {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 100%;
    width: 100%;
  }

  .msg-text {
    padding: 10px;
    height: calc(100% - 20px);
  }

  .msg-btn {
    padding: 10px;
    height: calc(100% - 20px);

    .text-pointer {
      cursor: pointer;
    }
  }

  .msg-play {
    //padding: 10px;
    height: calc(100% - 20px);
    padding-bottom: 10px;
    position: relative;
    box-sizing: border-box;

    .audio-picture {
      width: 100%;
      height: calc(100% - 60px);
      display: flex;
      position: relative;

      .wavesurfer-bg {
        width: 100%;
        height: 100%;
        background: #132D44;
      }

      .wavesurfer-timeline-bg {
        position: absolute;
        height: 20px;
        width: 100%;
        right: 0;
        bottom: -20px;
        color: #000000;
        background: #D3D3D3;
      }
    }

    .control-bg {
      height: 40px;
      width: 100%;
      color: var(--txColor);
      padding-top: 30px;
      display: flex;
      justify-content: space-between;

      .duration-time {
        display: flex;
        justify-content: center;
        align-items: center;
      }

      .play-icon {
        height: 40px;
        width: 40px;
        margin: 0 5px;
        cursor: pointer;
      }

      .high-icon {
        padding: 5px;
        box-sizing: border-box;
      }

      .speed-icon {
        padding: 5px 0;
        box-sizing: border-box;
        color: #D3D3D3;
        font-weight: 600;
        font-size: 20px;
        cursor: pointer;
      }

      .speed-icon-selected {
        color: #43DE97 !important;
      }

      .play-icon:hover {
        opacity: .85;
      }

      .play-icon:active {
        opacity: .95;
      }
    }

  }
}
</style>