<template>
  <DivTitle :titleName="titleName"/>
  <div class="map-bg">
    <div class="open-layers" id="map"/>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {onMounted, ref, watch} from "vue";
import {Feature, Map, View} from "ol";
import {createSatelliteLayer, createVectorLayer} from "@/utils/mapTile";
import {Icon, Style} from "ol/style";
import {fromLonLat} from "ol/proj";
import LayerSwitcher from "ol-layerswitcher";
import {Vector} from "ol/layer";
import {Point} from "ol/geom";
import VectorSource from "ol/source/Vector";
import "ol-layerswitcher/dist/ol-layerswitcher.css"
import {getDeviceLocation} from "@/api/HomeViews/SituationalViews/SituationalViews1";

const titleName = ref('态势地图')

const emits = defineEmits(['mapOperate'])

const props = defineProps({
  mapData: {
    type: Object
  }
})

watch(() => props.mapData.attackData, (value) => {
  value = value || []
  createAttackData(value)
})

watch(() => props.mapData.id, (value) => {
  value = value || -1
  if (value !== -1) getFeatureById(value)
  else getFeatureById()
})

const olMap = ref()

const createAttackData = (data) => {
  data = data || []
  if (!olMap.value) return;
  const map = olMap.value
  map.getLayers().forEach((layer) => {
    if (!layer.values_.id) return;
    const source = layer.getSource()
    if (source) source.clear()
    data.forEach(item => {
      item.svgName = item.svgName || 'attack'
      if (!item.mlongitude || !item.mlatitude) return;
      if (item.status === 4 && layer.values_.id === 'completed') createMarker(source, item)
      else if (item.status !== 4 && layer.values_.id === 'incomplete') createMarker(source, item)
    })
  })
}

let hoverFeature;
let clickFeature;

const displayFeature = (feature, type) => {
  //移动时触发
  if (type === -1) {
    if (feature !== hoverFeature) {
      // if (feature) {
      //   const newStyle = colorByStatus(feature.values_.data, type)
      //   feature.setStyle(newStyle)
      // }
      // if (hoverFeature) {
      //   const newStyle = colorByStatus(hoverFeature.values_.data)
      //   hoverFeature.setStyle(newStyle)
      // }
      hoverFeature = feature
    }
  }

  //点击时触发
  if (type === -2) {
    if (feature && feature !== clickFeature) {
      if (clickFeature) {
        const newStyle = colorByStatus(clickFeature.values_.data)
        clickFeature.setStyle(newStyle)
      }
      const newStyle = colorByStatus(feature.values_.data, type)
      feature.setStyle(newStyle)
      clickFeature = feature
    } else {
      if (!clickFeature) return;
      const newStyle = colorByStatus(clickFeature.values_.data)
      clickFeature.setStyle(newStyle)
      clickFeature = null
    }
  }
}

const colorByStatus = (data, type) => {
  let color = ''
  if (data.status === 7) color = '#67C23A'
  else color = '#909399'
  if (type === -1) color = 'blue'
  if (type === -2) color = '#0035ff'
  return new Style({
    image: new Icon({
      color: color,
      crossOrigin: 'anonymous',
      src: `/icon/${data.svgName}.svg`,
      scale: 0.16
    })
  })
}

import {useStore} from "vuex";

const store = useStore();

//创建标记
const createMarker = (source, data) => {
  if (!source || !data) return;
  const marker = new Feature({
    geometry: new Point(fromLonLat([data.mlongitude, data.mlatitude])),
    data: data
  })
  const markerStyle = colorByStatus(data)
  marker.setStyle(markerStyle)
  source.addFeature(marker)
}

const getFeatureById = (id) => {
  if (!id) {
    if (clickFeature) displayFeature(clickFeature, -2)
    return;
  }
  const map = olMap.value
  if (!map) return;
  let feature = null
  map.getLayers().forEach((layer) => {
    if (!layer) return;
    let check = false
    if (layer.values_.id === 'completed' || layer.values_.id === 'incomplete') check = true;
    if (!check) return;
    const features = layer.getSource().getFeatures();
    features.forEach(f => {
      if (f.values_.data.id === id) feature = f
    })
  })
  displayFeature(feature, -2)
}

const initOpenLayers = (lat, lon) => {
  const map = new Map({
    target: 'map',
    layers: [
      createSatelliteLayer(),
      createVectorLayer(),
      new Vector({
        id: 'completed',
        title: '已完成',
        source: new VectorSource(),
        visible: true
      }),
      new Vector({
        id: 'incomplete',
        title: '未完成',
        source: new VectorSource(),
        visible: true
      })
    ],
    view: new View({
      center: fromLonLat([lon, lat]),
      zoom: 5,
      maxZoom: store.state.sysConfig.maxZoom || 10
    })
  })
  map.addControl(new LayerSwitcher({
    activationMode: "click",
    reverse: false
  }))
  map.on('pointermove', (e) => {
    if (e.dragging) return;
    const feature = map.forEachFeatureAtPixel(e.pixel, (f) => {
      return f
    })
    // displayFeature(feature, -1)
  })
  map.on('click', (e) => {
    const feature = map.forEachFeatureAtPixel(e.pixel, (f) => {
      return f
    })
    if (feature) emits('mapOperate', feature.values_.data.id)
    else emits('mapOperate', null)
  })
  olMap.value = map
}

onMounted(() => {
  getDeviceLocation().then((res) => {
    const data = res?.data
    initOpenLayers(data.latitude || 39, data.longitude || 116)
  })
})

</script>
<style scoped lang="scss">
.map-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  box-sizing: border-box;

  .open-layers {
    height: 100%;
    width: 100%;
  }
}

</style>