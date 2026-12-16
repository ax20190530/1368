<template>
  <DivTitle :titleName="titleName"/>
  <div class="disguise-bg">
    <div class="disguise-upper">
      <div class="open-layers" id="disguise-map"/>
    </div>
    <div class="disguise-below">
      <el-form>
        <el-form-item label="设备位置：" label-width="90">
          <div style="display: flex">
            <div style="margin-right: 5px">
              <el-input v-model="formPosition.sLongitude" disabled placeholder="请输入">
                <template #append>
                  <el-text v-if="formPosition.sLongitude>=0">E</el-text>
                  <el-text v-else>W</el-text>
                </template>
              </el-input>
            </div>
            <div style="margin-left: 5px">
              <el-input v-model="formPosition.sLatitude" disabled placeholder="请输入">
                <template #append>
                  <el-text v-if="formPosition.sLatitude>=0">N</el-text>
                  <el-text v-else>S</el-text>
                </template>
              </el-input>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="伪装位置：" label-width="90">
          <div style="display: flex">
            <div style="margin-right: 5px">
              <el-input v-model="formPosition.mLongitude" :disabled="!props.positionData.isEdit" placeholder="请输入">
                <template #append>
                  <el-text v-if="formPosition.mLongitude>=0">E</el-text>
                  <el-text v-else>W</el-text>
                </template>
              </el-input>
            </div>
            <div style="margin-left: 5px">
              <el-input v-model="formPosition.mLatitude" :disabled="!props.positionData.isEdit" placeholder="请输入">
                <template #append>
                  <el-text v-if="formPosition.mLatitude>=0">N</el-text>
                  <el-text v-else>S</el-text>
                </template>
              </el-input>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="波束：" label-width="90">
          <div style="width: calc(50% - 5px)">
            <el-select v-model="formPosition.spotBeamId" @change="positionData" :disabled="!props.positionData.isEdit"
                       placeholder="请选择">
              <el-option v-for="(item,index) in spotBeamIdOptions" :label="item.spotBeamId" :value="item.spotBeamId"
                         :key="index"/>
            </el-select>
          </div>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {computed, nextTick, onMounted, reactive, ref, watch} from "vue";
import {Collection, Feature, Map, View} from "ol";
import {createSatelliteLayer, createVectorLayer} from "@/utils/mapTile";
import {Fill, Icon, Stroke, Style, Text} from "ol/style";
import {fromLonLat, toLonLat} from "ol/proj";
import LayerSwitcher from "ol-layerswitcher";
import {Vector} from "ol/layer";
import {Point, Polygon} from "ol/geom";
import VectorSource from "ol/source/Vector";
import "ol-layerswitcher/dist/ol-layerswitcher.css"
import {Translate} from "ol/interaction";
import {getSpotBeamInfoApi} from "@/api/HomeViews/SituationalViews/SituationalViews1";
import {ElMessage} from "element-plus";
import {deepClone, stringToJson, strToFloat} from "@/utils/commonUtil";

import {getPolygonStyle} from "@/utils/mapUtil";
import {isNull} from "@/utils/ChecksUtils";

import {useStore} from "vuex";
const store = useStore();

const taskDetails = computed(() => store.state.controlView1.taskDetails)

const emits = defineEmits(['positionOperate'])

const props = defineProps({
  positionData: Object
})

watch([() => props.positionData.satelliteId, () => props.positionData.satelliteList], (value) => {
  const satelliteId = value[0] || ''
  const satelliteList = value[1] || []
  handleSatelliteLocation(satelliteId, satelliteList)
  handleWideDots(satelliteId)
})

watch([() => props.positionData.sLongitude, () => props.positionData.sLatitude], (value) => {
  value = value || []
  if (value.length === 0) return
  const longitude = value[0]
  const latitude = value[1]
  handleDeviceLocation(longitude, latitude)
})

const titleName = ref('伪装位置')

const olMap = ref()

const formPosition = reactive({
  sLongitude: '',
  sLatitude: '',
  mLongitude: '',
  mLatitude: '',
  satelliteId: '',
  spotBeamId: ''
})

watch([() => formPosition.mLongitude, () => formPosition.mLatitude], (value) => {
  value = value || []
  if (value.length === 0) return
  const longitude = value[0]
  const latitude = value[1]
  if (formPosition.modify) {
    formPosition.modify = false
    return;
  }
  handlePretendLocation(longitude, latitude)
  positionData()
})

watch(() => formPosition.spotBeamId, (value, oldValue) => {
  value = value || null
  oldValue = oldValue || null
  handleSelectedSpotBeamId(value, oldValue)
})

const spotBeamIdOptions = ref([])

const positionData = () => {
  emits('positionOperate', formPosition)
}

//处理卫星位置
const handleSatelliteLocation = (satelliteId, satelliteList) => {
  formPosition.satelliteId = satelliteId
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
    if (item.satelliteId === satelliteId) color = '#0035ff'
    let satelliteStyle = new Style({
      image: new Icon({
        color: color,
        crossOrigin: 'anonymous',
        src: `/icon/satellite.svg`,
        scale: 0.2
      })
    })
    createMarker(source, satelliteStyle, item)
  })
}

const getDotsPoint = (satelliteId) => {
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
      ElMessage.error("获取宽点波束异常")
      resolve([])
    })
  })
}

const handleSpotBeamData = (data) => {
  let wideDots = []
  let narrowDots = []
  data.forEach((item) => {
    let list = []
    let lonLats = stringToJson(item?.position) || []
    lonLats.forEach((lonLat) => {
      list.push(fromLonLat([handleLat(lonLat[1]), lonLat[0]]))
    })
    const beamType = item?.beamType
    let obj = {
      type: beamType,
      spotBeamId: item.spotBeamId,
      list: list
    }
    if (beamType === 1) wideDots.push(obj)
    else narrowDots.push(obj)
  })
  return {wideDots, narrowDots};
}

const handleLat = (lat) => {
  if (lat < 0) return lat + 360
  return lat;
}

//处理宽点波束图
const handleWideDots = (satelliteId) => {
  if (!satelliteId) return;
  getDotsPoint(satelliteId).then(({wideDots}) => {
    wideDots = wideDots || []
    spotBeamIdOptions.value = wideDots
    if (!olMap.value) return;
    const map = olMap.value
    let layer = null
    map.getLayers().forEach((la) => {
      if (la.values_.id === 'wideDots') layer = la
    })
    if (!layer) return;
    const source = layer.getSource()
    if (source) source.clear()
    let polygonStyle = getPolygonStyle(1)
    wideDots.forEach(wideDot => {
      createPolygon(source, polygonStyle, wideDot)
    })
    const data = deepClone(taskDetails.value)
    if (data.satelliteId === satelliteId && data.spotBeamId) {
      formPosition.spotBeamId = data.spotBeamId
      positionData()
    } else {
      handleSpotBeamId()
    }
  })
}

const handleSpotBeamId = () => {
  formPosition.spotBeamId = ''
  if (!olMap.value) return;
  const map = olMap.value
  let wideDotsLayer = null
  map.getLayers().forEach((la) => {
    if (la.values_.id === 'wideDots') wideDotsLayer = la
  })
  if (!wideDotsLayer) return;
  const wideDotsSource = wideDotsLayer.getSource()
  const wideDotsFeatures = wideDotsSource.getFeatures()
  if (wideDotsFeatures.length === 0) {
    formPosition.spotBeamId = ''
    positionData()
    return;
  }
  const polygons = wideDotsFeatures.filter(function (feature) {
    return feature.getGeometry().getType() === 'Polygon'
  })
  let pretendLayer = null
  map.getLayers().forEach((la) => {
    if (la.values_.id === 'pretendLocation') pretendLayer = la
  })
  if (!pretendLayer) return;
  const pretendSource = pretendLayer.getSource()
  const pretendFeatures = pretendSource?.getFeatures()
  if (pretendFeatures.length === 0) return;
  const points = pretendFeatures.filter(function (feature) {
    return feature.getGeometry().getType() === 'Point'
  })
  let pointCoordinates = points[0].getGeometry().getCoordinates()
  pointCoordinates = toLonLat(pointCoordinates)
  pointCoordinates = fromLonLat([handleLat(pointCoordinates[0]), pointCoordinates[1]])
  let spotBeamId = ''
  polygons.forEach((polygonFeature) => {
    const polygonGeometry = polygonFeature.getGeometry()
    const data = polygonFeature.values_.data
    const isCovered = polygonGeometry.intersectsCoordinate(pointCoordinates)
    if (isCovered) spotBeamId = data.spotBeamId
  })
  formPosition.spotBeamId = spotBeamId
  positionData()
}

const handleSelectedSpotBeamId = (spotBeamId, oldSpotBeamId) => {
  if (!olMap.value) return;
  const map = olMap.value
  let layer = null
  map.getLayers().forEach((la) => {
    if (la.values_.id === 'wideDots') layer = la
  })
  if (!layer) return;
  const source = layer.getSource()
  const features = source.getFeatures()
  if (features.length === 0) return;
  const polygons = features.filter(function (feature) {
    return feature.getGeometry().getType() === 'Polygon'
  })
  polygons.forEach((polygon) => {
    const data = polygon.values_.data || null
    if (!data) return;
    if (spotBeamId && data.spotBeamId === Number(spotBeamId)) {
      handlePolygonColor(polygon, 3)
    }
    if (oldSpotBeamId && data.spotBeamId === Number(oldSpotBeamId)) {
      handlePolygonColor(polygon, data.type)
    }
  })
}

const handlePolygonColor = (feature, type) => {
  const polygonStyle = getPolygonStyle(type)
  feature.setStyle(polygonStyle)
}

//处理设备位置
const handleDeviceLocation = (longitude, latitude) => {
  if (isNull(longitude) || isNull(latitude)) return;
  formPosition.sLongitude = longitude
  formPosition.sLatitude = latitude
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

//处理伪装位置
const handlePretendLocation = (longitude, latitude) => {
  if (!olMap.value) return;
  const map = olMap.value
  let layer = null
  map.getLayers().forEach((la) => {
    if (la.values_.id === 'pretendLocation') layer = la
  })
  if (!layer) return;
  const source = layer.getSource()
  if (source) source.clear()
  if (isNull(longitude) || isNull(latitude)) return;
  let deviceStyle = new Style({
    image: new Icon({
      color: '#000000',
      crossOrigin: 'anonymous',
      src: `/icon/camouflage.svg`,
      scale: 0.09
    })
  })
  let data = {
    longitude: longitude,
    latitude: latitude
  }
  const marker = createMarker(source, deviceStyle, data)
  const translate = new Translate({
    features: new Collection([marker])
  })
  map.addInteraction(translate)
  translate.on('translateend', function (e) {
    const coords = e.features.item(0).getGeometry().getCoordinates();
    const lonLat = toLonLat(coords)
    formPosition.mLongitude = strToFloat(lonLat[0].toFixed(6))
    formPosition.mLatitude = strToFloat(lonLat[1].toFixed(6))
    const wrappedCoords = fromLonLat(lonLat)
    marker.setGeometry(new Point(wrappedCoords))
  })
  handleSpotBeamId()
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
const createPolygon = (source, polygonStyle, data) => {
  if (!source || !polygonStyle || !data) return;
  const polygon = new Polygon([data.list])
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
          font: '23px Calibri,sans-serif',
          stroke: new Stroke({
            color: 'black',
            width: 2
          }),
          text: data?.spotBeamId.toString(),
          fill: new Fill({
            color: '#00BFFF'
          })
        })
      })
  )
  source.addFeature(labelFeature)
}

const initOpenLayers = () => {
  return new Promise((resolve) => {
    const map = new Map({
      target: 'disguise-map',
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
          id: 'pretendLocation',
          title: '伪装位置',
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
        center: fromLonLat([116, 39]),
        zoom: 2,
        maxZoom: store.state.sysConfig.maxZoom || 10
      })
    })
    map.addControl(new LayerSwitcher({
      activationMode: "click",
      reverse: false
    }))
    map.on('click', (e) => {
      if (!props.positionData.isEdit) return;
      const lonLat = toLonLat(e.coordinate)
      formPosition.mLongitude = strToFloat(lonLat[0].toFixed(6))
      formPosition.mLatitude = strToFloat(lonLat[1].toFixed(6))
    })
    olMap.value = map
    resolve()
  })
}

const initPageData = () => {
  const data = deepClone(taskDetails.value)
  if (data) {
    const sLongitude = data?.sLongitude || null
    const sLatitude = data?.sLatitude || null
    if (sLongitude && sLatitude) handleDeviceLocation(sLongitude, sLatitude)
    const {mLongitude, mLatitude, spotBeamId} = data
    formPosition.mLongitude = mLongitude
    formPosition.mLatitude = mLatitude
    formPosition.spotBeamId = spotBeamId
    positionData()
  }
}

onMounted(async () => {
  await initOpenLayers()
  initPageData()
  handleSelectedSpotBeamId(taskDetails.value?.spotBeamId, null)
})
</script>
<style scoped lang="scss">
.disguise-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  box-sizing: border-box;
  padding: 10px;

  .disguise-upper {
    height: calc(100% - 150px);
    margin-bottom: 10px;

    .open-layers {
      height: 100%;
      width: 100%;
    }
  }

  .disguise-below {
    height: 150px;
  }
}

:deep(.ol-zoom) {
  top: 2.5rem;

  button {
    height: 30px;
    width: 30px;
    font-size: 20px;
    font-weight: 600;
  }
}

:deep(.layer-switcher.shown .panel) {
  color: #000000;
  font-size: 15px;
}
</style>