<template>
  <DivTitle :titleName="titleName"/>
  <div class="satellite-bg">
    <el-scrollbar>
      <el-form>
        <el-form-item label="定位：">
          <el-popover v-model:visible="formPopover.model" width="300" trigger="click">
            <template #reference>
              <el-text class="position-text" v-if="formPopover.fontType === '1'" type="primary" tag="ins">定位中
              </el-text>
              <el-text class="position-text" v-if="formPopover.fontType === '2'" type="success">最后定位</el-text>
              <el-text class="position-text" v-if="formPopover.fontType === '3'" type="success">已定位</el-text>
            </template>
            <el-form>
              <el-form-item label="经度：">
                <el-input type="number" v-model="formPopover.longitude" placeholder="请输入" :disabled="!props.isEdit"/>
              </el-form-item>
              <el-form-item label="纬度：">
                <el-input type="number" v-model="formPopover.latitude" placeholder="请输入" :disabled="!props.isEdit"/>
              </el-form-item>
              <el-form-item label="海拔：">
                <el-input type="number" v-model="formPopover.altitude" placeholder="请输入" :disabled="!props.isEdit"/>
              </el-form-item>
              <el-button style="float: right" type="primary" v-if="props.isEdit" @click="saveLocation">确认</el-button>
            </el-form>
          </el-popover>
        </el-form-item>
        <el-form-item label="选择：">
          <div class="cards-bg">
            <el-card class="card-size"
                     :class="formSatellite.satelliteId === item.satelliteId ? 'card-selected' : ''"
                     v-for="(item,index) in formSatellite.satelliteList"
                     :key="index"
                     shadow="always"
                     @click="selectedSatellite(item)">
              <img class="selected-size" v-if="formSatellite.satelliteId === item.satelliteId"
                   src="../../../../../../assets/images/selected.png">
              <div class="card-title">
                <span>{{ item.satelliteName }} {{ item.location }}</span>
              </div>
              <div class="card-content">
                <div class="legend-bg compass-bg">
                  <img src="../../../../../../assets/images/compass.png" class="compass-size"
                       :style="`transform: rotate(${item.bearing}deg)`">
                </div>
                <div class="legend-bg describe-bg">
                  <div>
                    <div>
                      <el-text>方位角：{{ item.bearing }}</el-text>
                    </div>
                    <div>
                      <el-text>俯仰角：{{ item.elevation }}</el-text>
                    </div>
                  </div>
                </div>
              </div>
            </el-card>
          </div>
        </el-form-item>
      </el-form>
    </el-scrollbar>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {computed, onMounted, reactive, ref} from "vue";
import {
  getDeviceLocation,
  getListByLocationApi,
  getSatelliteList
} from "@/api/HomeViews/SituationalViews/SituationalViews1";
import {ElMessage} from "element-plus";
import {deepClone, getMaxList, stringToJson, strTimeToDayjs} from "@/utils/commonUtil";
import dayjs from "dayjs";

import {useStore} from "vuex";

const store = useStore();

const runnerContent = computed(() => store.state.controlView1.runnerContent)

const emits = defineEmits(['selectOperate'])

const props = defineProps({
  isEdit: Boolean
})

const titleName = ref('卫星选择')

const formSatellite = reactive({
  satelliteId: '',
  sateLocation: '',
  globalFreq: '',
  sLongitude: '',
  sLatitude: '',
  sAltitude: ''
})

const formPopover = reactive({
  model: false,
  fontType: '3',
  longitude: '',
  latitude: '',
  altitude: ''
})

const selectedSatellite = (data) => {
  if (!props.isEdit) return;
  formSatellite.satelliteId = data?.satelliteId
  formSatellite.sateLocation = data?.longitude
  formSatellite.globalFreq = data?.globalFreq
  satelliteData()
}

const saveLocation = () => {
  const form = deepClone(formPopover)
  let obj = {
    longitude: form.longitude,
    latitude: form.latitude,
    altitude: 0,
  }
  getListByLocationApi(obj).then((res) => {
    const data = res.data || []

    formSatellite.sLongitude = form.longitude
    formSatellite.sLatitude = form.latitude
    satelliteData()

    formSatellite.satelliteList = data

    formPopover.model = false
  })
}

const deviceLocation = () => {
  const {sLongitude, sLatitude, sAltitude} = runnerContent.value
  if (sLongitude && sLatitude && sAltitude) {
    formPopover.longitude = sLongitude
    formPopover.latitude = sLatitude
    formPopover.altitude = sAltitude

    formSatellite.sLongitude = sLongitude
    formSatellite.sLatitude = sLatitude
    formSatellite.sAltitude = sAltitude
    return
  }
  getDeviceLocation().then((res) => {
    const data = res.data || null
    if (!data) ElMessage.error("暂无设备位置信息：getDeviceLocation")
    formPopover.longitude = data?.longitude
    formPopover.latitude = data?.latitude
    formPopover.altitude = data?.altitude

    formSatellite.sLongitude = data?.longitude
    formSatellite.sLatitude = data?.latitude
    formSatellite.sAltitude = data?.altitude
    satelliteData()
  }).catch((e) => {
    console.log(e)
    ElMessage.error("获取设备位置信息异常：getDeviceLocation")
  })
}

const satelliteInfoList = () => {
  getSatelliteList().then((res) => {
    if (res.code !== 200) {
      ElMessage.error(res.msg)
      return;
    }
    const data = res.data || []
    formSatellite.satelliteList = data

    const {satelliteId, sateLocation, globalFreq} = runnerContent.value
    if (satelliteId) {
      formSatellite.satelliteId = satelliteId
      formSatellite.sateLocation = sateLocation
      formSatellite.globalFreq = globalFreq
    } else {
      const satellite = data.reduce((p, c) => (p.elevation > c.elevation) ? p : c)
      formSatellite.satelliteId = satellite.satelliteId
      formSatellite.sateLocation = satellite.longitude
      formSatellite.globalFreq = satellite.globalFreq
    }
    satelliteData()
  }).catch((e) => {
    ElMessage.error("获取卫星位置异常")
  })
}

const satelliteData = () => {
  emits('selectOperate', formSatellite)
}

const initView = () => {
  deviceLocation()
  satelliteInfoList()
}

onMounted(() => {
  initView()
})
</script>
<style scoped lang="scss">
.satellite-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  box-sizing: border-box;
  padding: 10px;

  .cards-bg {
    width: 100%;
    height: 175px;
    display: flex;
    justify-content: space-between;

    .card-size {
      width: 24%;
      border: 3px solid;
      position: relative;

      .card-title {
        font-size: 15px;
        padding: 0 10px;
      }

      .card-content {
        display: flex;
        height: calc(100% - 32px);

        .legend-bg {
          width: 50%;

          .compass-size {
            height: 45%;
            width: 35%;
          }
        }

        .compass-bg {
          background-image: url("@/assets/images/compass-bg.png");
          background-repeat: no-repeat;
          background-position: center;
          background-size: contain;
          margin: 5px;
          display: flex;
          justify-content: center;
          align-items: center;
        }

        .describe-bg {
          display: flex;
          align-items: center;
        }
      }
    }

    .card-selected {
      border: 3px solid #67c23a;
    }

    .selected-size {
      height: 30px;
      position: absolute;
      right: -1px;
      top: -1px;
    }

    :deep(.card-size .el-card__body) {
      padding: 0;
      height: 100%;
    }
  }

  .position-text {
    cursor: pointer;
  }

  .position-text:hover {
    opacity: .85;
  }

  .position-text:active {
    opacity: .95;
  }
}
</style>