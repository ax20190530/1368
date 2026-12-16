<template>
  <DivTitle :titleName="titleName"/>
  <div class="satellite-bg">
    <el-scrollbar>
      <el-form>
        <el-form-item label="定位：">
          <el-popover v-model:visible="formPopover.model" width="300" trigger="click">
            <template #reference>
              <el-text class="position-text" v-if="!formPopover.isPosition" type="primary" tag="ins"
                       @click="openPopover">定位中
              </el-text>
              <el-text class="position-text" v-else type="success"
                       @click="openPopover">已定位
              </el-text>
            </template>
            <el-form>
              <el-form-item label="经度：">
                <el-input type="number" v-model="formPopover.longitude" @change="formPopover.sourceType = 0"
                          placeholder="请输入"/>
              </el-form-item>
              <el-form-item label="纬度：">
                <el-input type="number" v-model="formPopover.latitude" @change="formPopover.sourceType = 0"
                          placeholder="请输入"/>
              </el-form-item>
              <el-form-item label="海拔：">
                <el-input type="number" v-model="formPopover.altitude" @change="formPopover.sourceType = 0"
                          placeholder="请输入">
                  <template #append>
                    <el-text>m</el-text>
                  </template>
                </el-input>
              </el-form-item>
              <el-button style="float: right" type="primary" @click="saveLocation">确认</el-button>
            </el-form>
          </el-popover>
        </el-form-item>
        <el-form-item label="选择：">
          <div class="cards-bg">
            <el-card class="card-size" :class="formSatellite.satelliteId === item.satelliteId ? 'card-selected' : ''"
                     v-for="(item, index) in formSatellite.satelliteList" :key="index" shadow="always"
                     @click="selectedSatellite(item.satelliteId)">
              <img class="selected-size" v-if="formSatellite.satelliteId === item.satelliteId"
                   src="@/assets/images/selected.png">
              <div class="card-title">
                <span>{{ item.satelliteName }} {{ item.location }}</span>
              </div>
              <div class="card-content">
                <div class="legend-bg compass-bg">
                  <img src="@/assets/images/compass.png" class="compass-size"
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
      <div class="open-layers" id="select-map"></div>
      <div class="select-group-bg">
        <div class="select-bg">
          <el-text class="select-label">区域:</el-text>
          <el-select :disabled="spotBeamControlMode" v-model="formSatellite.cWideDots" style="width:260px" multiple collapse-tags collapse-tags-tooltip
                     placeholder="请选择" :max-collapse-tags="3">
            <el-option v-for="(item, index) in formSatellite.wideDots" :value="item.spotBeamId" :label="item.spotBeamId"
                       :key="index"/>
          </el-select>
        </div>
        <div class="select-bg">
          <el-text class="select-label">窄点:</el-text>
          <el-select :disabled="spotBeamControlMode" v-model="formSatellite.cNarrowDots" style="width:260px" multiple collapse-tags
                     collapse-tags-tooltip placeholder="请选择" :max-collapse-tags="3">
            <el-option v-for="(item, index) in formSatellite.narrowDots" :value="item.spotBeamId"
                       :label="item.spotBeamId" :key="index"/>
          </el-select>
        </div>
      </div>
    </el-scrollbar>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {computed, onMounted, onUnmounted, reactive, ref, watch} from "vue";
import {
  getDeviceLocation,
  getSatelliteList,
  getSpotBeamInfoApi,
  getSpotBeamConfApi,
  saveLocationApi, getListByLocationApi
} from "@/api/HomeViews/SituationalViews/SituationalViews1";
import {ElMessage} from "element-plus";
import {deepClone, getMaxList, stringToJson, strTimeToDayjs} from "@/utils/commonUtil";
import dayjs from "dayjs";
import {Feature, Map, View} from "ol";
import {createSatelliteLayer, createVectorLayer} from "@/utils/mapTile";
import {Fill, Icon, Stroke, Style, Text} from "ol/style";
import {fromLonLat, toLonLat} from "ol/proj";
import LayerSwitcher from "ol-layerswitcher";
import {Vector} from "ol/layer";
import {Point, Polygon} from "ol/geom";
import VectorSource from "ol/source/Vector";
import "ol-layerswitcher/dist/ol-layerswitcher.css"
import {getDistance} from "ol/sphere";
import {getPolygonStyle} from "@/utils/mapUtil";
import {isNull} from "@/utils/ChecksUtils";

const emits = defineEmits(['selectOperate'])

const titleName = ref('卫星选择')

const formSatellite = reactive({
  satelliteId: '',
  globalFreq: '',
  sateLocation: '',
  longitude: '',
  latitude: '',
  altitude: '',
  sourceType: 0,
  satelliteList: [],
  satelliteLocation: [],
  wideDots: [],//宽点波束
  narrowDots: [],//窄点波束
  cWideDots: [],//控制宽点波束
  cNarrowDots: [],//控制窄点波束
  systemType: 'B'
})

const props = defineProps({
  formMap: Object
})

//控守模式
let spotBeamControlMode = computed(() => store.state.systemConfig.spotBeamControlMode);

watch([() => formSatellite.satelliteId, () => formSatellite.satelliteList], (value) => {
  const satelliteId = value[0] || ''
  const satelliteList = value[1] || []
  handleSatelliteLocation(satelliteId, satelliteList)
  handleDots(satelliteId)
})

watch([() => formSatellite.longitude, () => formSatellite.latitude], (value) => {
  value = value || []
  if (value.length === 0) return
  const longitude = value[0]
  const latitude = value[1]
  handleDeviceLocation(longitude, latitude)
  moveToLocation(longitude, latitude)
})

import {useStore} from "vuex";
const store = useStore();

//自动控守返回值
let spotBeamControl = computed(() => store.state.websocketData.spotBeamControl);
watch(spotBeamControl,value => {
  value = value || {}
  const {narrowSpotBeamId,regionalSpotBeamId} = value
  formSatellite.cWideDots = regionalSpotBeamId
  formSatellite.cNarrowDots = narrowSpotBeamId
})


watch([() => formSatellite.cWideDots, () => formSatellite.cNarrowDots], (value) => {
  const cWideDots = value[0] || []
  const cNarrowDots = value[1] || []
  handleCWideDots(cWideDots)
  handleCNarrowDots(cNarrowDots)
  satelliteData()
}, {deep: true})

const formPopover = reactive({
  model: false,
  isPosition: false,
  longitude: '',
  latitude: '',
  altitude: '',
  sourceType: ''
})

const olMap = ref(null)

const selectedSatellite = (satelliteId) => {
  formSatellite.satelliteId = satelliteId
  satelliteData()
}

const selectedDot = (type, spotBeamId) => {
  if (spotBeamControlMode.value){
    ElMessage.warning("自动控守模式，禁止修改波束配置")
    return;
  }
  let cDots = []
  if (type === 1) cDots = formSatellite.cWideDots
  else cDots = formSatellite.cNarrowDots
  const index = cDots.indexOf(spotBeamId)
  if (index !== -1) cDots.splice(index, 1)
  else cDots.push(spotBeamId)
  satelliteData()
}

const openPopover = () => {
  if (formPopover.model) return;
  getLocation()
}

const saveLocation = () => {
  let obj = {...formPopover}
  saveLocationApi(obj).then(() => {
    formSatellite.longitude = formPopover.longitude
    formSatellite.latitude = formPopover.latitude
    formSatellite.altitude = formPopover.altitude
    formSatellite.sourceType = 3
    handleSatelliteList(obj)
    satelliteData()
    formPopover.model = false
    formPopover.isPosition = true
  }).catch(() => {
  })
}

const getLocation = (resolve) => {
  getDeviceLocation().then((res) => {
    const data = res.data || null
    if (!data) ElMessage.error("暂无设备位置信息：getDeviceLocation")
    formPopover.longitude = data?.longitude
    formPopover.latitude = data?.latitude
    formPopover.altitude = data?.altitude
    formPopover.sourceType = data?.sourceType
    if (resolve) resolve(data)
  }).catch((e) => {
    if (resolve) resolve(null)
    console.log(e)
    ElMessage.error("获取设备位置信息异常：getDeviceLocation")
  })
}

const initLocation = () => {
  return new Promise((resolve, reject) => {
    getLocation(resolve)
  })
}

//查询当前是哪个SpotBeam
const getSpotBeamConf = () => {
  return new Promise((resolve, reject) => {
    getSpotBeamConfApi().then(res => {
      const data = res.data || ''
      formSatellite.satelliteId = data?.satelliteId;
      resolve()
    }).catch((err) => reject(err));
  })
}


const checkTime = (str) => {
  let check = false
  const obj = strTimeToDayjs(str)
  if (obj) {
    const diff = new dayjs().valueOf() - obj.valueOf()
    if (diff > 60 * 60 * 1000) formPopover.isPosition = false
    else {
      formPopover.isPosition = true
      check = true
    }
  }
  return check;
}

const satelliteInfoList = () => {
  return new Promise((resolve, reject) => {
    getSatelliteList().then((res) => {
      if (res.code !== 200) {
        ElMessage.error(res.msg)
        return;
      }
      formSatellite.satelliteLocation = res.data || []
      resolve()
    }).catch((e) => {
      reject(e)
      ElMessage.error("获取卫星位置异常")
    })
  })
}

const satelliteData = () => {
  emits('selectOperate', formSatellite)
}

const initOpenLayers = () => {
  return new Promise((resolve) => {
    const map = new Map({
      target: 'select-map',
      layers: [
        createSatelliteLayer(),
        createVectorLayer(),
        new Vector({
          id: 'wideDots',
          title: '区域波束覆盖图',
          source: new VectorSource(),
          visible: true
        }),
        new Vector({
          id: 'narrowDots',
          title: '点波束覆盖图',
          source: new VectorSource(),
          visible: true
        }),
        new Vector({
          id: 'deviceLocation',
          title: '设备位置',
          source: new VectorSource(),
          visible: true
        }),
        new Vector({
          id: 'satelliteLocation',
          title: '卫星位置',
          source: new VectorSource(),
          visible: true
        })
      ],
      view: new View({
        center: fromLonLat([0, 0]),
        zoom: 2,
        maxZoom: store.state.sysConfig.maxZoom || 10
      })
    })
    map.addControl(new LayerSwitcher({
      activationMode: "click",
      reverse: false
    }))
    map.on('click', (e) => {
      const feature = map.forEachFeatureAtPixel(e.pixel, (f) => {
        return f
      })
      if (!feature) return
      const data = feature?.values_.data
      const satelliteId = data?.satelliteId
      if (satelliteId) selectedSatellite(satelliteId)
      const spotBeamId = data?.spotBeamId
      if (spotBeamId) selectedDot(data.type, spotBeamId)
    })
    olMap.value = map
    resolve()
  })
}

//处理卫星位置
const handleSatelliteLocation = (satelliteId, satelliteList) => {
  const satellite = satelliteList.find(item => item.satelliteId === satelliteId)
  formSatellite.satelliteId = satelliteId
  formSatellite.globalFreq = satellite?.globalFreq
  formSatellite.sateLocation = satellite?.longitude
  if (!olMap.value) return;
  const map = olMap.value
  let layer = null
  map.getLayers().forEach((la) => {
    if (la.values_.id === 'satelliteLocation') layer = la
  })
  if (!layer) return;
  const source = layer.getSource()
  if (source) source.clear()
  satelliteList.forEach((item) => {
    item.latitude = 0
    let color = '#909399'
    if (item.satelliteId === satelliteId) color = '#EEFF00'
    let satelliteStyle = new Style({
      image: new Icon({
        color: color,
        crossOrigin: 'anonymous',
        src: `/icon/satellite.svg`,
        scale: 0.3
      })
    })
    createMarker(source, satelliteStyle, item)
  })
}

const handleDots = (satelliteId) => {
  if (!satelliteId) return;
  spotBeamInfo(satelliteId).then(({point, wideDots, narrowDots}) => {
    handleWideDots(point, wideDots)
    handleNarrowDots(point, narrowDots)
    getCWideDots(wideDots, 2, satelliteId)
    getCNarrowDots(narrowDots, 7, satelliteId)
  })
}

const getCWideDots = (data, number, satelliteId) => {
  data = data || []
  if (data.length === 0) {
    formSatellite.cWideDots = []
    return;
  }
  let list = []
  //如果从上层传入波束集合 && 并且所选星和切换星是一个（切换星也执行这个方法），则用上层传入的波束集合，否则自己计算临近的波束位置
  if (props.formMap && props.formMap.cWideDots && props.formMap.cWideDots.length && satelliteId === props.formMap.satelliteId) {
    list = props.formMap.cWideDots;
  } else {
    data.sort((a, b) => a.distance - b.distance)
    for (let i = 0; i < number; i++) {
      list.push(data[i].spotBeamId)
    }
  }
  handleCWideDots(list)
  formSatellite.cWideDots = list
}

const getCNarrowDots = (data, number, satelliteId) => {
  data = data || []
  if (data.length === 0) {
    formSatellite.cNarrowDots = []
    return;
  }
  let list = []
  //如果从上层传入波束集合 && 并且所选星和切换星是一个（切换星也执行这个方法），则用上层传入的波束集合，否则自己计算临近的波束位置
  if (props.formMap && props.formMap.cWideDots && props.formMap.cNarrowDots.length && satelliteId === props.formMap.satelliteId) {
    list = props.formMap.cNarrowDots;
  } else {
    data.sort((a, b) => a.distance - b.distance)
    for (let i = 0; i < number; i++) {
      list.push(data[i].spotBeamId)
    }
  }
  handleCNarrowDots(list)
  formSatellite.cNarrowDots = list;
}

const handleCWideDots = (data) => {
  if (!olMap.value) return;
  const map = olMap.value
  let wideDotsLayer = null
  map.getLayers().forEach((la) => {
    if (la.values_.id === 'wideDots') wideDotsLayer = la
  })
  if (!wideDotsLayer) return;
  const wideDotsSource = wideDotsLayer.getSource()
  const wideDotsFeatures = wideDotsSource.getFeatures()
  if (wideDotsFeatures.length === 0) return;
  const polygons = wideDotsFeatures.filter(function (feature) {
    return feature.getGeometry().getType() === 'Polygon'
  })
  polygons.forEach((polygonFeature) => {
    const fd = polygonFeature.values_.data
    let polygonStyle = getPolygonStyle(fd?.type)

    if (data.includes(fd?.spotBeamId)) polygonStyle = getPolygonStyle(3)
    polygonFeature.setStyle(polygonStyle)
  })
}

const handleCNarrowDots = (data) => {
  if (!olMap.value) return;
  const map = olMap.value
  let wideDotsLayer = null
  map.getLayers().forEach((la) => {
    if (la.values_.id === 'narrowDots') wideDotsLayer = la
  })
  if (!wideDotsLayer) return;
  const wideDotsSource = wideDotsLayer.getSource()
  const wideDotsFeatures = wideDotsSource.getFeatures()
  if (wideDotsFeatures.length === 0) return;
  const polygons = wideDotsFeatures.filter(function (feature) {
    return feature.getGeometry().getType() === 'Polygon'
  })
  polygons.forEach((polygonFeature) => {
    const fd = polygonFeature.values_.data
    let polygonStyle = getPolygonStyle(fd?.type)
    if (data.includes(fd?.spotBeamId)) polygonStyle = getPolygonStyle(4);
    polygonFeature.setStyle(polygonStyle)
  })
}

const handleWideDots = (point, wideDots) => {
  formSatellite.wideDots = wideDots || []
  if (!olMap.value) return;
  const map = olMap.value
  let layer = null
  map.getLayers().forEach((la) => {
    if (la.values_.id === 'wideDots') layer = la
  })
  if (!layer) return;
  const source = layer.getSource()
  if (source) source.clear()
  wideDots.forEach(wideDot => {
    let polygonStyle = getPolygonStyle(wideDot.type)
    createPolygon(source, polygonStyle, point, wideDot)
  })
}

const handleNarrowDots = (point, narrowDots) => {
  formSatellite.narrowDots = narrowDots || []
  if (!olMap.value) return;
  const map = olMap.value
  let layer = null
  map.getLayers().forEach((la) => {
    if (la.values_.id === 'narrowDots') layer = la
  })
  if (!layer) return;
  const source = layer.getSource()
  if (source) source.clear()
  narrowDots.forEach(narrowDot => {
    let polygonStyle = getPolygonStyle(narrowDot.type)
    createPolygon(source, polygonStyle, point, narrowDot)
  })
}

const spotBeamInfo = (satelliteId) => {
  return new Promise((resolve) => {
    let obj = {
      systemType: 'B',
      satelliteId: satelliteId,
      day: 30
    }
    getSpotBeamInfoApi(obj).then((res) => {
      if (res.code !== 200) {
        ElMessage.error(res.msg)
        resolve([])
        return;
      }
      let data = res.data || []
      if (!data) {
        resolve([])
        return;
      }
      resolve(handleSpotBeamData(data))
    }).catch((e) => {
      console.log(e)
      ElMessage.error("获取波束信息异常")
      resolve([])
    })
  })
}

const handleSpotBeamData = (data) => {
  let wideDots = []
  let narrowDots = []
  let point = null
  if (formSatellite.longitude && formSatellite.latitude) point = fromLonLat([formSatellite.longitude, formSatellite.latitude])
  data.forEach((item) => {
    let list = []
    let lonLats = stringToJson(item?.position) || []
    lonLats.forEach((lonLat) => {
      list.push(fromLonLat([handleLat(lonLat[1]), lonLat[0]]))
    })
    const beamType = item?.beamType;
    let obj = {
      type: item?.beamType,
      spotBeamId: item.spotBeamId,
      list: list
    }
    if (beamType === 1) wideDots.push(obj)
    else narrowDots.push(obj)
  })
  return {point, wideDots, narrowDots};
}

const handleLat = (lat) => {
  if (lat < 0) return lat + 360
  return lat;
}

//处理设备位置
const handleDeviceLocation = (longitude, latitude) => {
  if (isNull(longitude) || isNull(latitude)) return;
  if (!olMap.value) return;
  const map = olMap.value
  let layer = null
  map.getLayers().forEach((la) => {
    if (la.values_.id === 'deviceLocation') layer = la
  })
  if (!layer) return;
  const source = layer.getSource()
  if (source) source.clear()
  let deviceStyle = new Style({
    image: new Icon({
      // color: '#000000',
      anchor: [0.5, 1],
      crossOrigin: 'anonymous',
      src: `/img/dingwei.png`,
      scale: 0.16
    })
  })
  let data = {
    longitude: longitude,
    latitude: latitude
  }
  createMarker(source, deviceStyle, data)
}

//创建标记
const createMarker = (source, markerStyle, data) => {
  if (!source || !markerStyle || !data) return;
  const marker = new Feature({
    geometry: new Point(fromLonLat([data.longitude, data.latitude])),
    data: data
  })
  marker.setStyle(markerStyle)
  source.addFeature(marker)
  return marker;
}

//创建多边形
const createPolygon = (source, polygonStyle, point, data) => {
  if (!source || !polygonStyle || !data) return;
  const polygon = new Polygon([data.list])
  if (point) {
    const closestPoint = polygon.getClosestPoint(point);
    const isCovered = polygon.intersectsCoordinate(point)
    if (isCovered) data.distance = 0
    else data.distance = getDistance(toLonLat(point), toLonLat(closestPoint))
  }
  const polygonFeature = new Feature({
    geometry: polygon,
    data: data
  })
  polygonFeature.setStyle(polygonStyle)
  source.addFeature(polygonFeature)
  const interiorPoint = polygonFeature.getGeometry().getInteriorPoint().getCoordinates()
  const labelFeature = new Feature({
    geometry: new Point(interiorPoint),
  })
  labelFeature.setStyle(
      new Style({
        text: new Text({
          font: '18px Calibri,sans-serif',
          text: data?.spotBeamId.toString(),
          stroke: new Stroke({
            color: 'black',
            width: 2
          }),
          fill: new Fill({
            color: data?.type === 1 ? 'deepskyblue' : 'greenyellow'
          })
        })
      })
  )
  source.addFeature(labelFeature)
}

const handleSatelliteList = (obj) => {
  if (!obj) return
  getListByLocationApi(obj).then((res) => {
    formSatellite.satelliteList = res?.data || []
  }).catch(() => {
  })
}

const moveToLocation = (longitude, latitude) => {
  if (isNull(longitude) || isNull(latitude)) return;
  if (!olMap.value) return;
  const map = olMap.value
  const view = map.getView()
  view.setCenter(fromLonLat([longitude, latitude]))
}

onMounted(() => {
  initOpenLayers().then(() => {
    return satelliteInfoList()
  }).then(() => {
    return initLocation()
  }).then((data) => {
    formSatellite.longitude = data?.longitude
    formSatellite.latitude = data?.latitude
    formSatellite.altitude = data?.altitude
    formSatellite.sourceType = data?.sourceType
    handleSatelliteList({...data})
    if (data && checkTime(data?.createTime)) formPopover.isPosition = true
    else formPopover.isPosition = false
    return getSpotBeamConf()
  }).then(() => {
    satelliteData()
  }).catch((e) => {
    console.log(e)
  })
})

onUnmounted(() => {
  if (olMap.value) olMap.value.setTarget(null)
  olMap.value = null
  console.log("openlayers map remove")
})
</script>
<style scoped lang="scss">
.satellite-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  box-sizing: border-box;
  padding: 10px 10px 0 10px;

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

  .open-layers {
    width: 100%;
    height: 300px;
  }

  .select-group-bg {
    height: 50px;
    width: 100%;
    display: flex;
    justify-content: center;
    align-items: center;

    .select-bg {
      display: flex;
      margin-right: 10px;

      :deep(.el-select-tags-wrapper) {
        .el-tag {
          margin: 0px;
          margin-right: 3px;
          margin-bottom: 3px;
          padding: 0px;
          padding: 0px 2px;
        }
      }

      .select-label {
        margin-right: 5px;
      }
    }
  }
}
</style>