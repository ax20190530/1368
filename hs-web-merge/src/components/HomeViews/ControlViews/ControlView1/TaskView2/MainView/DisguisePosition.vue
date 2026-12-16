<template>
  <DivTitle :titleName="titleName"/>
  <div class="disguise-bg">
    <div class="open-layers" id="disguise-map"/>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {onMounted, reactive, ref, watch} from "vue";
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
import {ElMessage} from "element-plus";
import {deepClone, strToFloat} from "@/utils/commonUtil";
import {isNull} from "@/utils/ChecksUtils";

const emits = defineEmits(['positionOperate'])

const props = defineProps({
  positionData: Object
})

// watch([() => props.positionData.satelliteId, () => props.positionData.satelliteList], (value) => {
//   const satelliteId = value[0] || ''
//   const satelliteList = value[1] || []
//   handleSatelliteLocation(satelliteId, satelliteList)
//   handleWideDots(satelliteId)
// })
//
// watch([() => props.positionData.longitude, () => props.positionData.latitude], (value) => {
//   value = value || []
//   if (value.length === 0) return
//   const longitude = value[0]
//   const latitude = value[1]
//   handleDeviceLocation(longitude, latitude)
// })

const titleName = ref('伪装位置')

const olMap = ref()

const formPosition = reactive({
  slongitude: '',
  slatitude: '',
  mlongitude: '',
  mlatitude: '',
  satelliteId: '',
  spotBeamId: ''
})

// watch([() => formPosition.mlongitude, () => formPosition.mlatitude], (value) => {
//   value = value || []
//   if (value.length === 0) return
//   const longitude = value[0]
//   const latitude = value[1]
//   if (formPosition.modify) {
//     formPosition.modify = false
//     return;
//   }
//   handlePretendLocation(longitude, latitude)
//   positionData()
// })
//
// watch(() => formPosition.spotBeamId, (value, oldValue) => {
//   value = value || null
//   oldValue = oldValue || null
//   handleSelectedSpotBeamId(value, oldValue)
// })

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

const getDotsPoint = (beamType, satelliteId) => {
  return new Promise((resolve) => {
    let obj = {
      beamType: beamType,
      satelliteId: satelliteId
    }
    getSpotBeamMap(obj).then((res) => {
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
      resolve(handleSpotBeamData(beamType, data))
    }).catch((e) => {
      console.log(e)
      ElMessage.error("获取宽点波束异常")
      resolve([])
    })
  })
}

const handleSpotBeamData = (type, data) => {
  let obj = {}
  let objs = []
  data.forEach(item => {
    if (item.spotBeamId !== obj.spotBeamId) {
      obj = deepClone({
        type: type,
        spotBeamId: null,
        list: []
      })
      obj.spotBeamId = item.spotBeamId
      obj.list = []
      objs.push(obj)
    }
    obj.list.push(fromLonLat([handleLat(item.lat), item.lon]))
  })
  return objs
}

const handleLat = (lat) => {
  if (lat < 0) return lat + 360
  return lat;
}

//处理宽点波束图
const handleWideDots = (satelliteId) => {
  if (!satelliteId) return;
  const beamType = 1
  // getDotsPoint(beamType, satelliteId).then((wideDots) => {
  //   wideDots = wideDots || []
  //   spotBeamIdOptions.value = wideDots
  //   if (!olMap.value) return;
  //   const map = olMap.value
  //   let layer = null
  //   map.getLayers().forEach((la) => {
  //     if (la.values_.id === 'wideDots') layer = la
  //   })
  //   if (!layer) return;
  //   const source = layer.getSource()
  //   if (source) source.clear()
  //   let polygonStyle = getPolygonStyle(beamType)
  //   wideDots.forEach(wideDot => {
  //     createPolygon(source, polygonStyle, wideDot)
  //   })
  //   const data = deepClone(props.positionData.taskDetails)
  //   if (data.satelliteId === satelliteId && data.spotBeamId) {
  //     formPosition.spotBeamId = data.spotBeamId
  //     positionData()
  //   } else {
  //     handleSpotBeamId()
  //   }
  // })
}

const getPolygonStyle = (type) => {
  if (!type) return new Style({
    stroke: new Stroke({
      color: 'rgba(0,0,0,1)',
      width: 1
    }),
    fill: new Fill({
      color: 'rgba(0,0,0,.2)'
    })
  })
  if (type === 1) return new Style({
    stroke: new Stroke({
      color: 'rgba(0,0,255,1)',
      width: 1
    }),
    fill: new Fill({
      color: 'rgba(0,0,255,.2)'
    })
  })
  if (type === 2) return new Style({
    stroke: new Stroke({
      color: 'rgba(0,255,0,1)',
      width: 1
    }),
    fill: new Fill({
      color: 'rgba(0,255,0,.2)'
    })
  })
  if (type === 3) return new Style({
    stroke: new Stroke({
      color: 'rgba(255,255,0,1)',
      width: 1
    }),
    fill: new Fill({
      color: 'rgba(255,255,0,.2)'
    })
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
  if (!spotBeamId && !oldSpotBeamId) return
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
    if (data.spotBeamId === spotBeamId) {
      handlePolygonColor(polygon, 3)
    }
    if (data.spotBeamId === oldSpotBeamId) {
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
  formPosition.slongitude = longitude
  formPosition.slatitude = latitude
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
    formPosition.mlongitude = strToFloat(lonLat[0].toFixed(6))
    formPosition.mlatitude = strToFloat(lonLat[1].toFixed(6))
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
          text: data?.spotBeamId.toString(),
          stroke: new Stroke({
            color: 'black',
            width: 2
          }),
          fill: new Fill({
            color: '#00BFFF'
          })
        })
      })
  )
  source.addFeature(labelFeature)
}

import {useStore} from "vuex";
const store = useStore();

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
          id: 'narrowDots',
          title: '点波束覆盖图',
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
    // map.on('click', (e) => {
    //   if (!props.positionData.edit)return;
    //   const lonLat = toLonLat(e.coordinate)
    //   formPosition.mlongitude = strToFloat(lonLat[0].toFixed(6))
    //   formPosition.mlatitude = strToFloat(lonLat[1].toFixed(6))
    // })
    olMap.value = map
    resolve()
  })
}

const initPageData = () => {
  const data = deepClone(props.positionData.taskDetails)
  if (data) {
    const slongitude = data?.slongitude || null
    const slatitude = data?.slatitude || null
    if (slongitude && slatitude) handleDeviceLocation(slongitude, slatitude)
    const mlongitude = data?.mlongitude || null
    const mlatitude = data?.mlatitude || null
    formPosition.mlongitude = mlongitude
    formPosition.mlatitude = mlatitude
    formPosition.spotBeamId = data.spotBeamId
    positionData()
  }
}

onMounted(() => {
  initOpenLayers()
  // initOpenLayers().then(() => {
  //   initPageData()
  // })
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

  .open-layers {
    height: 100%;
    width: 100%;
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