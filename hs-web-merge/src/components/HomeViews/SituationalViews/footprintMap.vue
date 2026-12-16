<template>
  <el-dialog :title="'目标足迹'" v-model="props.visible" class="page-dialog" width="80%" @close="emits('close')">
    <el-tag style="margin-right: 10px;margin-bottom: 10px;cursor: pointer;" v-for="(value, key) in targets"
            :type="checkKey == key ? '' : 'info'" @click="initFoot(value, key)">
      {{ key }}
    </el-tag>
    <div class="map-bg">
      <div class="open-layers" id="footprintMap"/>
    </div>
  </el-dialog>
</template>
<script setup>
import {computed, nextTick, onMounted, onUnmounted, reactive, ref, watch} from "vue";
import {Feature, Map, Overlay, View} from "ol";
import {createSatelliteLayer, createVectorLayer} from "@/utils/mapTile";
import {Vector} from "ol/layer";
import VectorSource from "ol/source/Vector";
import {fromLonLat, toLonLat} from "ol/proj";
import LayerSwitcher from "ol-layerswitcher";
import {LineString, Point, Polygon} from "ol/geom";
import {Fill, Icon, Stroke, Style, Text, Circle} from "ol/style";
import {getPointsDistance} from '@/utils/turfUtil'

import {getPositionListByImsisApi} from '@/api/HomeViews/SituationalViews/SituationalViews1'
import {
  getDeviceLocation,
  getSatelliteList,
  getSpotBeamInfoApi,
  getSpotBeamConfApi
} from "@/api/HomeViews/SituationalViews/SituationalViews1";
import {polygonRandomPoint, polygonRandomRange, polygonScaleRange} from "@/utils/turfUtil.js"
import * as turf from '@turf/turf'


const props = defineProps({
  visible: Boolean,
  data: Object
})
const emits = defineEmits(['close']);

const olMap = ref(null)
const initOpenLayers = () => {
  return new Promise((resolve) => {
    const map = new Map({
      target: 'footprintMap',
      layers: [
        createSatelliteLayer(),
        createVectorLayer(),
        new Vector({
          id: 'targetLocation',
          title: '目标位置',
          source: new VectorSource(),
          visible: true
        }),
      ],
      view: new View({
        center: fromLonLat([116.25, 39.54]),
        zoom: 3,
        maxZoom: 26
      })
    })


    olMap.value = map
    resolve()
  })
}

//查询足迹
function getFootprint() {
  let imsiList = props.data.imsiList || [];
  let imeiList = props.data.imeiList || [];
  if (!imsiList.length && !imeiList.length) {
    return;
  }
  getPositionListByImsisApi({
    imsiList,
    imeiList
  }).then(res => {
    if (res.data && res.data.length) {
      handlePosition(res.data)
    }
  }).catch(err => {
    console.log(err);
  })
}

//一定范围内的点如果距离很近则合并为一个
function isPointMerge(list, point) {
  if (list.length == 0) {
    return;
  }
  //挨个判断list中的点，和point的距离
  let nearPoint = list.filter(v => {
    let distance = getPointsDistance(point.position, v.position, 'meters')
    return distance < 50;
  })
  if (nearPoint.length > 0) {
    //nearPoint中有和point距离很近的话，则将point的属性插入到nearPoint[0]的ohterPoint属性中，point则移除
    if (!nearPoint[0].otherPoint) {
      nearPoint[0].otherPoint = []
    }
    ;
    nearPoint[0].otherPoint.push(point);
    point.hidePoint = true;
  }
}

//查询当前是哪个SpotBeam
const getSpotBeamConf = () => {
  return new Promise((resolve, reject) => {
    getSpotBeamConfApi().then(res => {
      const data = res.data || ''
      resolve(data)
    }).catch((err) => reject(err));
  })
}


//查询所有波束的范围，目的是为了给没有精确经纬度的足迹，随机范围
let beamRange = [];

function getBeamInfo(satellite) {
  return new Promise((resolve, reject) => {
    getSpotBeamInfoApi({
      systemType: 'B',
      satelliteId: satellite.satelliteId,
      day: 30
    }).then((res) => {
      const data = res.data || [];
      beamRange = data;
      resolve(data);
    }).catch((e) => {
      reject(e);
      ElMessage.error("获取波束信息异常")
    })
  })

}


//范围内随机一个点
function polygonInPoint(range) {
  let pl = new Polygon([range])

  var extent = pl.getExtent();
  var minX = extent[0], minY = extent[1], maxX = extent[2], maxY = extent[3];

  var point;
  do {
    var randomX = minX + Math.random() * (maxX - minX);
    var randomY = minY + Math.random() * (maxY - minY);
    point = new Point([randomX, randomY]);
  } while (!pl.intersectsCoordinate(point.getCoordinates()));

  return point.flatCoordinates;

}

let targets = reactive({})
const handlePosition = (data) => {
  data = data || []

  //先将数据根据stratTime进行排序
  data = data.sort((a, b) => new Date(a.startTime).getTime() - new Date(b.startTime).getTime());
  //根据imsi 或者 imei号区分目标的子单位
  data.forEach((item) => {
    /*
    如果当前点没有经度或者纬度，则根据当前波束的范围，生成一个1/3的范围，在这个范围中随机一个点位。
    */
    if (!item.longitude || !item.latitude) {
      let spotBeam = beamRange.filter(v => v.spotBeamId == item.spotBeamId);
      if (spotBeam && spotBeam.length) {
        let spotBeamRange = JSON.parse(spotBeam[0].position);
        //数据源是[纬度，经度]，处理成[经度，纬度]
        spotBeamRange = spotBeamRange.map(v => [v[1], v[0]]);
        //根据波束范围生成一个1/3的范围
        let minSpotBeamRange = polygonScaleRange(0.2, spotBeamRange);
        let position = polygonInPoint(minSpotBeamRange.geometry.coordinates[0]);

        item.longitude = position[0];
        item.latitude = position[1];

      }
      // let spotBeamRange = 
    }
    item.position = fromLonLat([item.longitude, item.latitude]);
    let id = item.imsi || item.imei;
    if (!id) {
      return;
    }
    if (!targets[id]) {
      targets[id] = [item];
      return;
    }
    if (targets[id]) {
      //如果当前点和上一个点，距离很近则不执行添加轨迹
      let lastDistance = getPointsDistance(targets[id][targets[id].length - 1].position, item.position, 'meters');
      if (lastDistance > 1) {
        isPointMerge(targets[id], item)
        targets[id].push(item);
      }
      return;
    }
  })
}

let colors = ['#ff0000', '#00ff00', '#0000ff', '#ffff00', '#00ffff', '#ff00ff', '#9900cc', '#ff66cc', '#ff0099']
let fontColors = ['#990000', '#009900', '#000099', '#999900', '#009999', '#990099', '#9900cc', '#ff66cc', '#ff0099']
let checkKey = ref('');

function initFoot(item, key) {
  checkKey.value = key;
  let index = Object.keys(targets).indexOf(key);

  if (!olMap.value) return;
  const map = olMap.value
  let layer = null
  map.getLayers().forEach((la) => {
    if (la.values_.id === 'targetLocation') layer = la
  })
  if (!layer) return;
  const source = layer.getSource()

  source.clear();
  let targetsKey = item;

  targetsKey.forEach((t, i) => {
    //渲染标记,如果标记hidePoint则不渲染
    if (t.hidePoint) {
    } else {
      let targetStyle = new Style({
        image: new Circle({
          radius: 8,
          fill: new Fill({
            color: 'white'
          }),
          stroke: new Stroke({
            color: colors[index],
            width: 2
          })
        }),
        text: new Text({
          text: String(i + 1),
          font: '10px Arizl',
          offsetY: 1,
          fill: new Fill({color: colors[index]})
        })
      })
      createMarker(source, targetStyle, t)

      //渲染时间(自己的时间 + 其余和自己重叠的点的时间)
      let timePoints = [t, ...t.otherPoint || []];

      if (timePoints.length) {
        timePoints.forEach((tp, i) => {
          let targetStyle1 = new Style({
            text: new Text({
              text: tp.startTime,
              font: '10px Arizl',
              offsetY: -(14 * (i + 1)),
              fill: new Fill({color: fontColors[index]})
            })
          })
          createMarker(source, targetStyle1, timePoints[0])
        })
      }
    }

  })

  let footprintLine = targetsKey.map(t => t.position);

  createLine(source, footprintLine, colors[index])
}


const createMarker = (source, markerStyle, data) => {
  if (!source || !markerStyle || !data) return;
  const marker = new Feature({
    geometry: new Point(fromLonLat([data.longitude, data.latitude])),
    data: data
  })
  if (data._id) {
    marker.setId(data._id);
  }
  marker.setStyle(markerStyle)
  source.addFeature(marker)
  return marker;
}


const createLine = (source, line, color) => {
  const lineString = new LineString(line)
  const lineFeature = new Feature({
    geometry: lineString
  })
  lineFeature.setStyle(new Style({
    stroke: new Stroke({
      color: color,
      width: 2,
    })
  }))
  source.addFeature(lineFeature)
}


//初始化
async function init() {
  //查询卫星id
  let satellite = await getSpotBeamConf();
  //根据卫星id查询波束范围
  await getBeamInfo(satellite);
  //初始化地图
  await initOpenLayers();
  //查询足迹
  getFootprint();
}

init();

onMounted(() => {

})
onUnmounted(() => {
  olMap.value = null
})
</script>
<style lang="scss" scoped>
@import url('@/assets/css/vars.css');

.map-bg {
  position: relative;
  height: 600px;
  width: 100%;
  border: 2px solid #1a3f72;
  box-sizing: border-box;
  background: var(--bgColor1);

  .open-layers {
    height: calc(100% - 50px);
    width: 100%;
  }
}

.satellite-dialog-bg {
  width: 100%;
  height: 100%;
  color: #FFFFFF;
  position: relative;
}
</style>