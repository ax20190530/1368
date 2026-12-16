<template>
  <div class="satellite-bg">
    <div class="open-layers" id="select-map"/>
  </div>
</template>
<script setup>
import {onMounted, onUnmounted, reactive, ref, watch} from "vue";
import {getSpotBeamInfoApi} from "@/api/HomeViews/SituationalViews/SituationalViews1";
import {ElMessage} from "element-plus";
import {Feature, Map, View} from "ol";
import {createSatelliteLayer, createVectorLayer} from "@/utils/mapTile";
import {Fill, Stroke, Style, Text} from "ol/style";
import {fromLonLat} from "ol/proj";
import LayerSwitcher from "ol-layerswitcher";
import {Vector} from "ol/layer";
import VectorSource from "ol/source/Vector";
import "ol-layerswitcher/dist/ol-layerswitcher.css"
import {stringToJson} from "@/utils/commonUtil";
import {Point, Polygon} from "ol/geom";

const emits = defineEmits(['mapOperate'])

const titleName = ref('卫星选择')

const formSatellite = reactive({
  regional: [],
  narrow: []
})

const props = defineProps({
  mapData: Object
})

watch(() => props.mapData.regional, (value) => {
  value = value || []
  formSatellite.regional = value
}, {deep: true})

watch(() => props.mapData.narrow, (value) => {
  value = value || []
  formSatellite.rarrow = value
}, {deep: true})

const olMap = ref(null)



import {useStore} from "vuex";
const store = useStore();

const initOpenLayers = () => {
  return new Promise((resolve) => {
    const map = new Map({
      target: 'select-map',
      layers: [
        createVectorLayer(),
        createSatelliteLayer(),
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
      const feature = map.forEachFeatureAtPixel(e.pixel, (f) => {
        return f
      })
      if (!feature) return
      const data = feature?.values_.data
      emits('mapOperate', data)
    })
    olMap.value = map
    resolve()
  })
}

const getSpotBeamInfo = () => {
  return new Promise((resolve) => {
    const satelliteId = props.mapData.satelliteId
    if (!satelliteId) {
      resolve()
      return
    }
    let obj = {
      systemType: 'B',
      satelliteId: satelliteId,
      day: 30
    }
    getSpotBeamInfoApi(obj).then((res) => {
      if (res.code !== 200) {
        ElMessage.error(res.msg)
        resolve()
        return;
      }
      let data = res.data || []
      if (!data) {
        resolve()
        return;
      }
      handleSpotBeamData(data)
      resolve()
    }).catch((e) => {
      console.log(e)
      ElMessage.error("获取波束信息异常")
      resolve()
    })
  })
}

const handleSpotBeamData = (data) => {
  data = data || []
  if (data.length === 0) return;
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
  handleWideDots(wideDots)
  handleNarrowDots(narrowDots)
}

const handleWideDots = (wideDots) => {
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
    createPolygon(source, polygonStyle, wideDot)
  })
}

const handleNarrowDots = (narrowDots) => {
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
    createPolygon(source, polygonStyle, narrowDot)
  })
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
  if (type === 4) return new Style({
    stroke: new Stroke({
      color: 'rgb(255,0,0)',
      width: 1
    }),
    fill: new Fill({
      color: 'rgba(255,0,0,.2)'
    })
  })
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
            color: data?.type === 1 ? 'deepskyblue' : 'greenyellow'
          })
        })
      })
  )
  source.addFeature(labelFeature)
}

const handleLat = (lat) => {
  if (lat < 0) return lat + 360
  return lat;
}

const initView = async () => {
  await initOpenLayers()
  await getSpotBeamInfo()
}

onMounted(() => {
  initView()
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
  height: 100%;
  width: 100%;
  border: 2px solid #1a3f72;
  box-sizing: border-box;
  font-size: 12px;
  line-height: 1.14;

  .open-layers {
    width: 100%;
    height: 100%;
  }
}
</style>