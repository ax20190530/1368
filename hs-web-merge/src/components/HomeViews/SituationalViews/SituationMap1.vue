<template>
  <DivTitle :titleName="props.mapData.mapName || '地图'"/>
  <div class="map-bg">
    <el-icon title="pageBack" class="map-icon" @click="settingDialog.model = true">
      <svg-icon name="setting"/>
    </el-icon>
    <div class="open-layers" id="map"/>
    <div class="ol-popup" id="popup" v-onElDrop>
      <div class="drop-ev"></div>
      <el-descriptions :title="formPopup.title || '--'" border :column="1">
        <template #extra>
          <div class="popup-extra">
            <el-switch v-if="formPopup.type === 3" size="small" v-model="formPopup.model" @change="switchSpotBeam"/>
            <el-icon class="popup-close" @click="closePopup">
              <svg-icon name="close"/>
            </el-icon>
          </div>
        </template>
        <el-descriptions-item v-if="formPopup.type === 1" label="卫星：">{{
            `${formPopup.satelliteName}${formPopup.satelliteId}` ||
            '--'
          }}
        </el-descriptions-item>
        <el-descriptions-item v-if="formPopup.type === 1" label="位置：">{{
            formPopup.location ||
            '--'
          }}
        </el-descriptions-item>
        <el-descriptions-item v-if="formPopup.type === 1" label="主用频率：">{{
            formPopup.primaryFreq ||
            formPopup.receiveFreq
            || '--'
            || '--'
          }}
        </el-descriptions-item>
        <el-descriptions-item v-if="formPopup.type === 1" label="备用频率：">{{
            formPopup.alternateFreq ||
            '--'
          }}
        </el-descriptions-item>
        <el-descriptions-item v-if="formPopup.type === 3" label="波束号：">{{
            formPopup.spotBeamId ||
            '--'
          }}
        </el-descriptions-item>
        <el-descriptions-item v-if="formPopup.type === 3" label="波束类型：">{{
            formPopup.spotBeamLabel ||
            '--'
          }}
        </el-descriptions-item>
        <el-descriptions-item v-if="formPopup.type === 3" label="前向频率：" min-width="95">{{
            formPopup.lBandFreq ||
            '--'
          }}
        </el-descriptions-item>
        <el-descriptions-item v-if="formPopup.type === 3" label="返向频率：">{{
            formPopup.registerFreq ||
            '--'
          }}
        </el-descriptions-item>
        <el-descriptions-item v-if="formPopup.type === 3" label="用户数量：">{{
            formPopup.userNumber ||
            0
          }}
        </el-descriptions-item>
      </el-descriptions>
    </div>
    <div class="select-group-bg">
      <div class="select-bg">
        <el-text class="select-label">区域:</el-text>
        <el-select style="width: 220px;" v-model="formMap.cWideDots" multiple collapse-tags collapse-tags-tooltip
                   :max-collapse-tags="3" placeholder="请选择">
          <el-option v-for="(item, index) in formMap.wideDots" :value="item.spotBeamId" :label="item.spotBeamId"
                     :key="index"/>
        </el-select>
      </div>
      <div class="select-bg">
        <el-text class="select-label">窄点:</el-text>
        <el-select style="width: 220px;" v-model="formMap.cNarrowDots" multiple collapse-tags collapse-tags-tooltip
                   :max-collapse-tags="3" placeholder="请选择">
          <el-option v-for="(item, index) in formMap.narrowDots" :value="item.spotBeamId" :label="item.spotBeamId"
                     :key="index"/>
        </el-select>
      </div>
      <el-button type="primary" :disabled="formMap.disabled" @click="updateConf">下发</el-button>
    </div>
    <div class="map-target-detail" :class="{ 'open': targetDetail.data.id }">
      <el-scrollbar>
        <p v-for="(value, index) in targetLabel" :key="index">
          <span>{{ value.label }}</span>：<span>{{ targetDetail.data[value.prop] }}</span>
        </p>
      </el-scrollbar>
    </div>


    <!-- <div class="target-drawer-bg" v-if="formPopup.type === 2 && formPopup.isShow">
      <div class="drawer-heard">
        <span>目标详情</span>
        <el-icon class="drawer-close">
          <svg-icon name="close" @click="closePopup" />
        </el-icon>
      </div>
      <div>
        <el-descriptions border :column="2">
          <el-descriptions-item v-if="formPopup.type === 2" label="用户ID：" min-width="95">{{ formPopup.userId ||
            '--' }}</el-descriptions-item>
          <el-descriptions-item v-if="formPopup.type === 2" label="IMSI：">{{ formPopup.imsi ||
            '--' }}</el-descriptions-item>
          <el-descriptions-item v-if="formPopup.type === 2" label="信令：">{{ formPopup.signalType ||
            '--' }}</el-descriptions-item>
          <el-descriptions-item v-if="formPopup.type === 2" label="经度：">{{ formPopup.longitude ||
            '--' }}</el-descriptions-item>
          <el-descriptions-item v-if="formPopup.type === 2" label="纬度：">{{ formPopup.latitude ||
            '--' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </div> -->
  </div>
  <el-dialog width="1250" destroy-on-close draggable v-model="settingDialog.model" :show-close="!settingDialog.check"
             :close-on-click-modal="!settingDialog.check" :close-on-press-escape="!settingDialog.check"
             title="设备配置">
    <div class="satellite-dialog-bg">
      <div class="view-heard">

      </div>
      <SatelliteSelect @selectOperate="selectOperate" :formMap="formMap"/>
    </div>
    <template #footer>
      <el-button v-if="!settingDialog.check" @click="settingDialog.model = false">取消</el-button>
      <el-button type="primary" @click="saveConf" :loading="settingDialog.loading">保存</el-button>
    </template>
  </el-dialog>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue"
import {computed, onMounted, onUnmounted, reactive, ref, watch} from "vue";
import {deepClone, jsonToString, stringToJson, utcToLocalTime} from "@/utils/commonUtil";
import {Feature, Map, Overlay, View} from "ol";
import {createSatelliteLayer, createVectorLayer} from "@/utils/mapTile";
import {Vector} from "ol/layer";
import VectorSource from "ol/source/Vector";
import {fromLonLat, toLonLat} from "ol/proj";
import LayerSwitcher from "ol-layerswitcher";
import SatelliteSelect from "@/components/HomeViews/SituationalViews/SatelliteSelect.vue";
import {
  getSatelliteList,
  getSpotBeamConfApi,
  getSpotBeamInfoApi,
  saveOrUpdateSpotBeamConf,
  getTargetInfoByUserIdApi,
  selectTargetLocalList
} from "@/api/HomeViews/SituationalViews/SituationalViews1";
import {ElMessage} from "element-plus";
import {Fill, Icon, Stroke, Style, Text} from "ol/style";
import {LineString, Point, Polygon} from "ol/geom";
import {getDistance} from "ol/sphere";
import SvgIcon from "@/components/SvgIcon/index.vue";
import {commandControlChannel, commandControlSpotBeam} from "@/api/Kafka/Kafka";
import {polygonRandomPoint, polygonRandomRange, polygonScaleRange} from "@/utils/turfUtil.js"
import UE_CLASS from "/public/json/UE_CLASS.json";
import SIGNAL_TYPE from "/public/json/SIGNAL_TYPE.json";
import USER_STATUS from "/public/json/USER_STATUS.json";

import {useStore} from "vuex";
import {isNull} from "@/utils/ChecksUtils";

const store = useStore();

const props = defineProps({
  mapData: {
    type: Object
  }
})


watch(() => props.mapData.satelliteLocation, (value) => {
  value = value || []
  if (value.length === 0) return;
  formMap.satelliteLocation = value
  handleSatelliteList()
})

watch(() => props.mapData.channelData, (value) => {
  value = value || []
  if (value.length === 0) return;
  formMap.channelData = value
  if (formPopup.type !== 3 || formPopup.spotBeamType !== 2 || !formPopup.isShow) return;
  const freqs = handleNarrowFreq(formPopup.spotBeamId)
  formPopup.lBandFreq = freqs?.lBandFreq
  formPopup.registerFreq = freqs?.registerFreq
})

watch(() => props.mapData.infoData, (value) => {
  value = value || []
  if (value.length === 0 || formPopup.isShow) return;
  // const {wideDots,narrowDots} = handleSpotBeamData(value);
  // formMap.wideDots = wideDots
  // formMap.narrowDots = narrowDots
})

watch(() => store.state.websocketData.targetUnitList, (value) => {
  value = value || []
  if (value.length === 0) return;
  let target = value.changedTarget.map(item => value.targetResult[item]);
  let removeTarget = store.state.websocketData.targetUnitList.delTarget;
  // target.push({
  //   longitude: '',
  //   latitude: '',
  //   ueClass: 4,
  //   userId: '123123123'
  // })
  handleTargetList(target, removeTarget)
}, {
  deep: true
})

const targetList = computed(() => store.state.websocketData.targetList)

const olMap = ref(null)

const olPopup = ref(null)

const formPopup = reactive({
  type: '',
  title: '',
  satelliteName: '',
  satelliteId: '',
  location: '',
  primaryFreq: '',
  alternateFreq: '',
  receiveFreq: '',
  userId: '',
  imsi: '',
  signalType: '',
  longitude: '',
  latitude: '',
  spotBeamId: '',
  spotBeamType: '',
  spotBeamLabel: '',
  lBandFreq: '',
  registerFreq: '',
  userNumber: '',
  trajectoryData: [],
  isShow: false,
  model: false
})

const formMap = reactive({
  disabled: false,
  id: '',
  satelliteId: '',
  systemType: '',
  longitude: '',
  latitude: '',
  altitude: '',
  sourceType: '',
  satelliteList: [],
  satelliteLocation: [],
  wideDots: [],//宽点波束
  narrowDots: [],//窄点波束
  ocWideDots: [],//控制宽点波束
  ocNarrowDots: [],//控制窄点波束
  cWideDots: [],//控制宽点波束
  cNarrowDots: [],//控制窄点波束
  targetLocation: [],//目标位置
  channelData: [] //控守数据
})

watch(() => formMap, (value) => {
  store.commit('setDeviceConfig', value);
}, {
  deep: true
})

watch([() => formMap.longitude, () => formMap.latitude], (value) => {
  value = value || []
  if (value.length === 0) return
  const longitude = value[0]
  const latitude = value[1]
  handleDeviceLocation(longitude, latitude)
  moveToLocation(longitude, latitude)
})

watch([() => formMap.satelliteId, () => formMap.satelliteList], (value) => {
  const satelliteId = value[0] || ''
  const satelliteList = value[1] || []
  handleSatelliteLocation(satelliteId, satelliteList)
})

watch([() => formMap.wideDots, () => formMap.narrowDots], (value) => {
  const wideDots = value[0] || []
  const narrowDots = value[1] || []
  handleDots(wideDots, narrowDots)
})

watch([() => formMap.cWideDots, () => formMap.cNarrowDots], (value) => {
  const cWideDots = value[0] || []
  const cNarrowDots = value[1] || []
  handleCDots(cWideDots, cNarrowDots)
  handlePopup(cWideDots, cNarrowDots)
}, {deep: true})

const settingDialog = reactive({
  model: false,
  check: false,
  loading: false,
  id: '',
  satelliteId: '',
  globalFreq: '',
  sateLocation: '',
  systemType: '',
  longitude: '',
  latitude: '',
  altitude: '',
  sourceType: '',
  satelliteList: [],
  satelliteLocation: [],
  wideDots: [],//宽点波束
  narrowDots: [],//窄点波束
  cWideDots: [],//控制宽点波束
  cNarrowDots: []//控制窄点波束
})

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

let unknowTargetRange = {};
let unknowTarget = [];
const handleTargetList = (data, removeTarget) => {
  /* 如果没有经纬度，则根据波束号随机一个经纬度 */
  if (!formMap.narrowDots.length) {
    return;
  }
  unknowTarget = [];
  let rData = JSON.parse(JSON.stringify(data));
  rData = rData.map((item, index) => {
    //如果目标没有经纬度的话，根据波束号内添加一个用来放置未知目标的区域
    if (!item.longitude || !item.latitude) {
      let ranges = [...formMap.narrowDots, ...formMap.wideDots].filter(v => v.spotBeamId == item.spotBeamId);

      if (ranges && ranges.length) {
        //如果unknowTargetRange中没有未知区域，则为这个波束号加一个未知区域
        if (!unknowTargetRange[item.spotBeamId]) {
          unknowTargetRange[item.spotBeamId] = JSON.parse(JSON.stringify(ranges[0]));
          unknowTargetRange[item.spotBeamId]._id = unknowTargetRange[item.spotBeamId].spotBeamId;
          let pg = polygonScaleRange(0.3, ranges[0].list.map(v => toLonLat([v[0], v[1]])));
          let pg1 = polygonScaleRange(0.2, ranges[0].list.map(v => toLonLat([v[0], v[1]])));

          unknowTargetRange[item.spotBeamId].list = pg.geometry.coordinates[0].map(p => {
            return fromLonLat([p[0], p[1]])
          });
          unknowTargetRange[item.spotBeamId]._list = pg.geometry.coordinates[0];

          unknowTargetRange[item.spotBeamId].list1 = pg1.geometry.coordinates[0].map(p => {
            return fromLonLat([p[0], p[1]])
          });
          unknowTargetRange[item.spotBeamId]._list1 = pg1.geometry.coordinates[0];
        }
        if (unknowTarget.indexOf(item.spotBeamId) < 0) unknowTarget.push(item.spotBeamId);
        let position = polygonInPoint(unknowTargetRange[item.spotBeamId]._list1)

        item.longitude = position[0];
        item.latitude = position[1];
      }
      item.unitColor = '#ffff44';
    } else {
      item.unitColor = '#0033cc';
    }

    item._id = item.userId;
    return item;
  })


  rData = rData || []
  if (formPopup.isShow) {
    const tData = targetList.value.filter(target => target?.spotBeamId === formPopup.spotBeamId)
    formPopup.userNumber = tData.length
  }
  const targetDots = rData.filter(target => target?.longitude && target?.latitude)
  if (formPopup.isShow) return;
  handleTargetLocation(targetDots, removeTarget)
}

const closePopup = () => {
  if (olPopup.value) olPopup.value.setPosition(undefined)
  formPopup.isShow = false
}

const switchSpotBeam = () => {
  const spotBeamId = formPopup.spotBeamId
  let cDots = []
  if (formPopup.spotBeamType === 1) cDots = formMap.cWideDots
  else cDots = formMap.cNarrowDots
  const index = cDots.indexOf(spotBeamId)
  if (index !== -1) cDots.splice(index, 1)
  else cDots.push(spotBeamId)
}

const selectOperate = (data) => {
  settingDialog.satelliteId = data?.satelliteId || ''
  settingDialog.globalFreq = data?.globalFreq || ''
  settingDialog.sateLocation = data?.sateLocation || ''
  settingDialog.longitude = data?.longitude || ''
  settingDialog.latitude = data?.latitude || ''
  settingDialog.altitude = data?.altitude || ''
  settingDialog.sourceType = data?.sourceType || ''
  settingDialog.systemType = data?.systemType || ''
  settingDialog.satelliteList = data?.satelliteList || []
  settingDialog.satelliteLocation = data?.satelliteLocation || []
  settingDialog.wideDots = data?.wideDots || []
  settingDialog.narrowDots = data?.narrowDots || []
  settingDialog.cWideDots = data?.cWideDots || []
  settingDialog.cNarrowDots = data?.cNarrowDots || []
}

const updateConf = () => {
  formMap.disabled = true
  let obj = {
    id: formMap.id,
    satelliteId: formMap.satelliteId,
    systemType: formMap.systemType,
    longitude: formMap.longitude,
    latitude: formMap.latitude,
    altitude: formMap.altitude,
    sourceType: formMap.sourceType,
    regionalSpotBeamId: jsonToString(formMap.cWideDots || []),
    narrowSpotBeamId: jsonToString(formMap.cNarrowDots || [])
  }
  saveOrUpdateSpotBeamConf(obj).then((res) => {
    if (res.code !== 200) {
      formMap.cWideDots = deepClone(formMap.ocWideDots)
      formMap.cNarrowDots = deepClone(formMap.ocNarrowDots)
      ElMessage.error('波束配置失败')
      return;
    }
    const cWideDots = deepClone(formMap.cWideDots)
    const cNarrowDots = deepClone(formMap.cNarrowDots)
    formMap.ocWideDots = cWideDots
    formMap.ocNarrowDots = cNarrowDots
    handleCDots(cWideDots, cNarrowDots)
    closePopup()
    sendSpotBeamConf()
    ElMessage.success('波束配置成功')
  }).catch((e) => {
    formMap.cWideDots = formMap.ocWideDots
    formMap.cNarrowDots = formMap.ocNarrowDots
    ElMessage.error('波束配置异常')
  }).finally(() => {
    formMap.disabled = false
  })
}

const saveConf = () => {
  settingDialog.loading = true
  let obj = {
    satelliteId: settingDialog.satelliteId,
    globalFreq: settingDialog.globalFreq,
    sateLocation: settingDialog.sateLocation,
    systemType: settingDialog.systemType,
    longitude: settingDialog.longitude,
    latitude: settingDialog.latitude,
    altitude: settingDialog.altitude,
    sourceType: settingDialog.sourceType,
    regionalSpotBeamId: jsonToString(settingDialog.cWideDots || []),
    narrowSpotBeamId: jsonToString(settingDialog.cNarrowDots || [])
  }
  saveOrUpdateSpotBeamConf(obj).then((res) => {
    if (res.code !== 200) {
      ElMessage.error('保存设备配置失败')
      return;
    }
    const data = res.data || null
    settingDialog.model = false
    settingDialog.check = false
    settingDialog.id = data?.id
    setFormMap(settingDialog)
    sendChannelConfig()
    sendSpotBeamConf()
    ElMessage.success('保存设备配置成功')
  }).catch((e) => {
    ElMessage.error('保存设备配置异常')
  }).finally(() => {
    settingDialog.loading = false
  })
}

//手动控守通道
const sendChannelConfig = () => {
  const data = formMap.satelliteLocation || []
  const satellite = data.find(item => item?.satelliteId === settingDialog.satelliteId)
  let obj = {
    channalNo: 0,
    frequency: satellite?.primaryFreq || satellite?.alternateFreq || satellite?.receiveFreq,
    daopu: 0,
    gain: 10,
    ADChannalNo: 0,
    beamId: 0,
    bearType: 12,
    priority: 3
  }
  commandControlChannel(obj)
}

//配置波束号
const sendSpotBeamConf = () => {
  const cWideDots = formMap.cWideDots || [];
  const cNarrowDots = formMap.cNarrowDots || [];
  let obj = {
    regionalSpotBeamId: cWideDots,
    narrowSpotBeamId: cNarrowDots
  }
  commandControlSpotBeam(obj)
}

const setFormMap = (data) => {
  formMap.id = data?.id
  formMap.satelliteId = data?.satelliteId || ''
  formMap.longitude = data?.longitude || ''
  formMap.latitude = data?.latitude || ''
  formMap.altitude = data?.altitude || ''
  formMap.sourceType = data?.sourceType || ''
  formMap.systemType = data?.systemType || ''
  formMap.satelliteList = data?.satelliteList || []
  formMap.satelliteLocation = data?.satelliteLocation || []
  formMap.wideDots = data?.wideDots || []
  formMap.narrowDots = data?.narrowDots || []
  formMap.cWideDots = data?.cWideDots || []
  formMap.cNarrowDots = data?.cNarrowDots || []
  formMap.ocWideDots = deepClone(data?.cWideDots) || []
  formMap.ocNarrowDots = deepClone(data?.cNarrowDots) || []
}

const spotBeamConf = () => {
  return new Promise((resolve, reject) => {
    getSpotBeamConfApi().then((res) => {
      if (res.code !== 200) {
        ElMessage.error(res.msg)
        return;
      }
      let data = res.data || null
      if (!data) {
        settingDialog.model = true
        settingDialog.check = true
        return;
      }
      formMap.id = data?.id || ''
      formMap.satelliteId = data?.satelliteId || ''
      formMap.systemType = data?.systemType || ''
      formMap.longitude = data?.longitude || ''
      formMap.latitude = data?.latitude || ''
      formMap.altitude = data?.altitude || ''
      formMap.sourceType = data?.sourceType
      formMap.cWideDots = data?.regionalSpotBeamId || []
      formMap.cNarrowDots = data?.narrowSpotBeamId || []
      formMap.ocWideDots = deepClone(formMap.cWideDots) || []
      formMap.ocNarrowDots = deepClone(formMap.cNarrowDots) || []
      resolve()
    }).catch((e) => {
      ElMessage.error("获取波束控制信息异常")
      reject()
    })
  })
}

const spotBeamInfo = (satelliteId, systemType) => {
  return new Promise((resolve) => {
    let obj = {
      systemType: systemType,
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
      if (data.length === 0) {
        resolve([])
        return;
      }
      resolve(handleSpotBeamData(data))
    }).catch((e) => {
      ElMessage.error("获取波束信息异常")
      resolve([])
    })
  })
}

//处理卫星位置
const handleSatelliteLocation = (satelliteId, satelliteList) => {
  formMap.satelliteId = satelliteId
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

const handleCDots = (cWideDots, cNarrowDots) => {
  handleCWideDots(cWideDots)
  handleCNarrowDots(cNarrowDots)
}

const handleCWideDots = (data) => {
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
  const ocWideDots = formMap.ocWideDots || []
  polygons.forEach((polygon) => {
    const fd = polygon.values_.data
    let polygonStyle = getPolygonStyle(fd?.type)
    const cIncludes = data.includes(fd?.spotBeamId);
    const ocIncludes = ocWideDots.includes(fd?.spotBeamId);
    if (cIncludes && !ocIncludes) polygonStyle = getPolygonStyle(4)
    else if (cIncludes && ocIncludes) polygonStyle = getPolygonStyle(3)
    else if (!cIncludes && ocIncludes) polygonStyle = getPolygonStyle(0)
    polygon.setStyle(polygonStyle)
  })
}

const handleCNarrowDots = (data) => {
  if (!olMap.value) return;
  const map = olMap.value
  let layer = null
  map.getLayers().forEach((la) => {
    if (la.values_.id === 'narrowDots') layer = la
  })
  if (!layer) return;
  const source = layer.getSource()
  const features = source.getFeatures()
  if (features.length === 0) return;
  const polygons = features.filter(function (feature) {
    return feature.getGeometry().getType() === 'Polygon'
  })
  const ocNarrowDots = formMap.ocNarrowDots || []
  polygons.forEach((polygon) => {
    const fd = polygon.values_.data
    let polygonStyle = getPolygonStyle(fd?.type)
    const cIncludes = data.includes(fd?.spotBeamId);
    const ocIncludes = ocNarrowDots.includes(fd?.spotBeamId);
    if (cIncludes && !ocIncludes) polygonStyle = getPolygonStyle(4)
    else if (cIncludes && ocIncludes) polygonStyle = getPolygonStyle(3)
    else if (!cIncludes && ocIncludes) polygonStyle = getPolygonStyle(0)
    polygon.setStyle(polygonStyle)
  })
}

const handleDots = (wideDots, narrowDots) => {
  let point = null
  if (formMap.longitude && formMap.latitude) point = fromLonLat([formMap.longitude, formMap.latitude])
  handleWideDots(point, wideDots)
  handleNarrowDots(point, narrowDots)
}

const handleWideDots = (point, wideDots) => {
  const cWideDots = formMap.cWideDots || []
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
    let polygonStyle = getPolygonStyle(wideDot?.type)
    if (cWideDots.includes(wideDot?.spotBeamId)) polygonStyle = getPolygonStyle(3)
    createPolygon(source, polygonStyle, point, wideDot)
  })
  sortDots(wideDots)
}

const handleNarrowDots = (point, narrowDots) => {
  const cNarrowDots = formMap.cNarrowDots || []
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
    let polygonStyle = getPolygonStyle(narrowDot?.type)
    if (cNarrowDots.includes(narrowDot?.spotBeamId)) polygonStyle = getPolygonStyle(3)
    createPolygon(source, polygonStyle, point, narrowDot)
  })
  sortDots(narrowDots)
}

const handlePopup = (cWideDots, cNarrowDots) => {
  cWideDots = deepClone(cWideDots)
  cNarrowDots = deepClone(cNarrowDots)
  const cDots = cWideDots.concat(cNarrowDots)
  const spotBeamId = formPopup.spotBeamId
  formPopup.model = cDots.includes(spotBeamId);
}

//创建标记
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

const createLine = (source, line, label) => {
  const lineString = new LineString(line)
  const lineFeature = new Feature({
    geometry: lineString
  })
  lineFeature.setStyle(new Style({
    stroke: new Stroke({
      color: "#FF0000",
      width: 2,
      lineDash: [10, 10]
    })
  }))
  source.addFeature(lineFeature)
}


//创建多边形1
const createPolygon1 = (source, polygonStyle, data) => {
  if (!source || !polygonStyle || !data) return;
  const polygon = new Polygon([data.list])

  const polygonFeature = new Feature({
    geometry: polygon,
    data: data
  })
  if (data._id) {
    polygonFeature.setId(data._id);
  }
  polygonFeature.setStyle(polygonStyle)
  source.addFeature(polygonFeature)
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
    data: data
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

function removeLastSpotBeamFeature(allSpotBeam) {
  if (!olMap.value) return;
  const map = olMap.value
  let layer = null
  map.getLayers().forEach((la) => {
    if (la.values_.id === 'targetLocation') layer = la
  })
  if (!layer) return;
  const features = layer.getSource().getFeatures();
  let otherSpotBeamFeature = [];
  if (features.length) {
    otherSpotBeamFeature = features.filter(v => {
      return allSpotBeam.indexOf(v.values_.data.spotBeamId) < 0
    });
    if (otherSpotBeamFeature.length) {
      otherSpotBeamFeature.map(v => {
        removeFeatureById(layer.getSource(), v.id_);
      });
    }
  }

}

//删除目标
function removeFeatureById(source, id) {
  let feature = source.getFeatureById(id);
  if (feature) {
    source.removeFeature(feature);
  }
  // for (let i = 0; i < features.length; i++) {
  //   if (features[i].get('id') === id) {
  //     source.removeFeature(features[i]);
  //     break;
  //   }
  // }
}

//构建未知区域
function buildUnknowRange() {
  if (!olMap.value) return;
  const map = olMap.value
  let layer = null
  map.getLayers().forEach((la) => {
    if (la.values_.id === 'targetLocation') layer = la
  })

  // unknowTarget.forEach((item) => {
  //   let polygonStyle = new Style({
  //     stroke: new Stroke({
  //       color: '#403f3f',
  //       width: 1,
  //       lineDash: [5, 5]
  //     }),
  //     fill: new Fill({
  //       color: 'rgba(64,63,63,0.3)'
  //     })
  //   })

  //   let polygon = layer.getSource().getFeatureById(unknowTargetRange[item]._id);
  //   if (!polygon) {
  //     createPolygon1(layer.getSource(), polygonStyle, unknowTargetRange[item])
  //   }
  // })

}

const handleTargetLocation = (targetDots, removeTarget) => {
  if (!olMap.value) return;
  const map = olMap.value
  let layer = null
  map.getLayers().forEach((la) => {
    if (la.values_.id === 'targetLocation') layer = la
  })
  if (!layer) return;
  const source = layer.getSource()

  // if (source) source.clear()
  //清除消失的目标
  removeTarget.forEach(rt => {
    removeFeatureById(source, rt);
  })
  //添加未知区域
  buildUnknowRange();

  targetDots.forEach((item) => {
    let icon = '/icon/renren.svg'
    if (item?.ueClass === 1 || item?.ueClass === 2 || item?.ueClass === 3 || item?.ueClass === 10 || item?.ueClass === 11 || item?.ueClass === 12) icon = '/icon/car-icon.svg'
    if (item?.ueClass === 4 || item?.ueClass === 6 || item?.ueClass === 7 || item?.ueClass === 13) icon = '/icon/feiji.svg'
    if (item?.ueClass === 5 || item?.ueClass === 8 || item?.ueClass === 9 || item?.ueClass === 14) icon = '/icon/chuanchuan.svg'

    if (item.unitColor == "#0033cc") {
      console.log(item);
    }
    let targetStyle = new Style({
      image: new Icon({
        color: item.unitColor || '#0040f5',
        crossOrigin: 'anonymous',
        src: icon,
        scale: 0.1
      }),
    })
    createMarker(source, targetStyle, item)
  })
}

//波束排序
const sortDots = (data) => {
  data = data || []
  data.sort((a, b) => a.distance - b.distance)
}

const moveToLocation = (longitude, latitude) => {
  if (isNull(longitude) || isNull(latitude)) return;
  if (!olMap.value) return;
  const map = olMap.value
  const view = map.getView()
  view.setCenter(fromLonLat([longitude, latitude]))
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
    const fwdData = stringToJson(item.fwdFreq) || [];
    let obj = {
      type: item?.beamType,
      spotBeamId: item.spotBeamId,
      fwdFreq: handleFwdFreq(fwdData),
      retFreq: handleRetFreq(fwdData, item.retFreq),
      list: list
    }
    if (beamType === 1) wideDots.push(obj)
    else narrowDots.push(obj)
  })
  return {wideDots, narrowDots};
}

const handleFwdFreq = (data) => {
  let freqs = ''
  data.forEach((freq) => {
    if (!freqs) freqs = `${freqs}${freq}`
    else freqs = `${freqs},${freq}`
  })
  return freqs;
}

const handleRetFreq = (fwdData, str) => {
  const retData = stringToJson(str) || [];
  let freqs = ''
  fwdData.forEach((fwdFreq) => {
    retData.forEach((retMap) => {
      const retFreqs = retMap[fwdFreq] || []
      retFreqs.forEach((freq) => {
        if (!freqs) freqs = `${freqs}${freq}`
        else freqs = `${freqs},${freq}`
      })
    })
  })
  return freqs;
}


const handleLat = (lat) => {
  if (lat < 0) return lat + 360
  return lat;
}

const satelliteInfoList = (satelliteId, systemType) => {
  return new Promise((resolve, reject) => {
    let obj = {
      systemType: systemType,
      satelliteId: satelliteId
    }
    getSatelliteList(obj).then((res) => {
      if (res.code !== 200) {
        ElMessage.error(res.msg)
        return;
      }
      formMap.satelliteLocation = res.data || []
      handleSatelliteList()
      resolve()
    }).catch((e) => {
      reject(e)
      ElMessage.error("获取卫星位置异常")
    })
  })
}

const handleSatelliteList = () => {
  let data = deepClone(formMap.satelliteLocation)
  let list = []
  data.forEach(item => {
    let obj = {
      longitude: item.longitude >= 0 ? item.longitude : item.longitude,
      location: item.location,
      satelliteId: item.satelliteId,
      satelliteName: item.satelliteName,
      primaryFreq: item.primaryFreq,
      receiveFreq: item.receiveFreq,
      alternateFreq: item.alternateFreq
    }
    list.push(obj)
  })
  formMap.satelliteList = list
}

const popupOverlay = () => {
  const container = document.getElementById('popup');
  const overlay = new Overlay({
    element: container,
    autoPan: {
      animation: {
        duration: 250,
      }
    }
  })
  olPopup.value = overlay
  return overlay
}

const handleNarrowFreq = (spotBeamId) => {
  let obj = {
    lBandFreq: '',
    registerFreq: '',
  }
  if (!spotBeamId) return obj;
  const data = formMap.channelData || []
  data.forEach(item => {
    const bearType = item.bearType || ''
    if (bearType === 15 && item.spotBeamId === spotBeamId) obj.lBandFreq = obj.lBandFreq ? `${obj.lBandFreq},${item.frequency}` : `${item.frequency}`
    if (bearType > 0 && bearType < 12 && item.spotBeamId === spotBeamId) obj.registerFreq = obj.registerFreq ? `${obj.registerFreq},${item.frequency}` : `${item.frequency}`
  })
  return obj;
}

const handlePosition = (data) => {
  data = data || []
  let line = []
  let label = []
  data.forEach((item) => {
    const position = fromLonLat([item.longitude, item.latitude])
    let obj = {
      position: position,
      time: item.createTime
    }
    line.push(position)
    label.push(obj)
  })
  if (!olMap.value) return;
  const map = olMap.value
  let layer = null
  map.getLayers().forEach((la) => {
    if (la.values_.id === 'targetLocation') layer = la
  })
  if (!layer) return;
  const source = layer.getSource()
  createLine(source, line, label)
}

let checkFeature = {};
const initOpenLayers = () => {
  return new Promise((resolve) => {
    const map = new Map({
      target: 'map',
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
          id: 'targetLocation',
          title: '目标位置',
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
      overlays: [popupOverlay()],
      view: new View({
        center: fromLonLat([116.25, 39.54]),
        zoom: 3,
        maxZoom: store.state.sysConfig.maxZoom || 10
      })
    })
    map.addControl(new LayerSwitcher({
      activationMode: "click",
      reverse: false
    }))

    map.getViewport().addEventListener('contextmenu', function (e) {
      e.preventDefault();
    })

    map.on('click', (e) => {
      targetDetail.data = {};
      const feature = map.forEachFeatureAtPixel(e.pixel, (f) => {
        return f
      })

      closePopup()
      restartIconColor();
      // if(!feature){
      //   targetDetail.data = {};
      // }

      const data = feature?.values_.data
      const userId = data?.userId
      //目标详情收起
      if (userId) {
        formPopup.type = 2;
        if (olPopup.value) olPopup.value.setPosition(undefined)
        getTargetDetail(data);

        checkFeature = feature;

        let iconUrl = feature.getStyle().getImage().getSrc();

        feature.setStyle(new Style({
          image: new Icon({
            color: '#ff0000',
            crossOrigin: 'anonymous',
            src: iconUrl,
            scale: 0.1
          })
        }))

        //获取轨迹
        // let obj = {
        //   signalTempBcnid:data?.signaltBCnid,
        //   time:60 * 60 * 24 * 7
        // }
        // getPositionList(obj).then((res)=>{
        //   const list = res?.data || []
        //   list.unshift(data)
        //   handlePosition(list)
        // })
      }

    })
    map.on('pointerdown', (e) => {
      //鼠标右击事件
      if (e.originalEvent.button != 2) {
        return;
      }
      const feature = map.forEachFeatureAtPixel(e.pixel, (f) => {
        return f
      })


      if (!feature) {
        closePopup()
        checkFeature.ol_uid && restartIconColor();
        return;
      }
      const data = feature?.values_.data
      const geometry = feature.getGeometry()
      const type = geometry.getType()
      const spotBeamId = data?.spotBeamId
      const satelliteId = data?.satelliteId
      const userId = data?.userId
      if (satelliteId) {
        formPopup.type = 1
        formPopup.title = '卫星'
        formPopup.satelliteId = data?.satelliteId
        formPopup.satelliteName = data?.satelliteName
        formPopup.location = data?.location
        formPopup.primaryFreq = data?.primaryFreq
        formPopup.receiveFreq = data?.receiveFreq
        formPopup.alternateFreq = data?.alternateFreq
      }


      if (spotBeamId && !userId) {
        formPopup.type = 3
        formPopup.title = '波束信息'
        const beamType = data?.type
        let cDots = []
        formPopup.spotBeamType = beamType
        if (beamType === 1) {
          formPopup.spotBeamLabel = '宽点波束'
          cDots = formMap.cWideDots
          formPopup.lBandFreq = data?.fwdFreq
          formPopup.registerFreq = data?.retFreq
        } else {
          formPopup.spotBeamLabel = '窄点波束'
          cDots = formMap.cNarrowDots
          const freqs = handleNarrowFreq(spotBeamId)
          formPopup.lBandFreq = freqs?.lBandFreq
          formPopup.registerFreq = freqs?.registerFreq
        }
        formPopup.spotBeamId = spotBeamId;
        let tData = targetList.value || []
        tData = tData.filter(target => target?.spotBeamId === spotBeamId)
        formPopup.userNumber = tData.length
        formPopup.model = cDots.includes(spotBeamId);
      }
      if (!formPopup.type) return;
      if (formPopup.type !== 2) {
        let coordinate = null
        if (type === 'Polygon') coordinate = geometry.getInteriorPoint().getCoordinates();
        if (type === 'Point') coordinate = geometry.getCoordinates();
        olPopup.value.setPosition(coordinate);
      }
      formPopup.isShow = true
    })
    olMap.value = map
    resolve()
  })
}

//将所选图标重置为初始颜色
function restartIconColor() {
  if (!checkFeature.ol_uid) {
    return;
  }
  let iconUrl = checkFeature.getStyle().getImage().getSrc();
  checkFeature.setStyle(new Style({
    image: new Icon({
      color: checkFeature.values_.data.unitColor,
      crossOrigin: 'anonymous',
      src: iconUrl,
      scale: 0.1
    })
  }))
  checkFeature = {};
}

//获取所选目标的详细信息
let targetDetail = reactive({
  data: {}
})
let targetKey = reactive({
  userId: "用户ID",
  imsi: "IMSI",
  signalType: "信令",
  longitude: "经度",
  latitude: "纬度",
})
let targetLabel = reactive([
  {
    prop: 'userId',
    label: '用户ID'
  },
  {
    width: 80,
    prop: 'spotBeamId',
    label: '波束号'
  },
  {
    prop: 'lUpFreq',
    label: '上行频率'
  },
  {
    prop: 'lDownFreq',
    label: '下行频率'
  },
  {
    width: 160,
    prop: 'imsi',
    label: 'IMSI'
  },
  {
    width: 90,
    prop: 'ptmsi',
    label: 'PTMSI'
  },
  {
    width: 160,
    prop: 'imei',
    label: 'IMEI'
  },
  {
    prop: 'callerNumber',
    label: '终端号码'
  },
  {
    prop: 'ueClass',
    label: '终端类型'
  },
  {
    prop: 'statusLabel',
    label: '状态',
  },
  {
    prop: 'position',
    label: '位置'
  },
  {
    prop: 'signalTbcnid',
    label: '信令tBCnid'
  },
  {
    prop: 'userTbcnid',
    label: '用户tBCnid'
  },
  {
    prop: 'startTime',
    label: '开始时间',
  },
  {
    width: 120,
    prop: 'calledNumber',
    label: '对端号码'
  },
  {
    prop: 'pdpAddress',
    label: 'IP地址'
  }
])

function getTargetDetail(target) {
  getTargetInfoByUserIdApi(target).then(res => {
    if (res.data) {
      let data = res.data;
      targetDetail.data = targetListShow(data);
    }

  }).catch(err => {
  })
}

//详情格式化
const targetListShow = (item) => {
  if (item.latitude && item.longitude) item.position = convertLatLon(item.latitude, item.longitude)
  return {
    ...item,
    startTime: utcToLocalTime(item.startTime),
    ueClass: UE_CLASS[item.ueClass],
    signalType: SIGNAL_TYPE[item.signalType],
    statusLabel: USER_STATUS[item.userStatus]
  }
}

//存储target数据,用于通过userId快速索引
let targets = reactive({
  targetResult: {},
  changedTarget: [],
  delTarget: [],
  index: 0
})
const getAllTarget = () => {
  selectTargetLocalList().then((res) => {
    let data = res.data || [];
    if (data && data.length) {
      targets.changedTarget = [];
      let allSpotBeam = [...formMap.cNarrowDots, ...formMap.cWideDots];
      //移除未选择的波束的点位

      removeLastSpotBeamFeature(allSpotBeam);


      data.forEach(t => {
        if (allSpotBeam.indexOf(t.spotBeamId) < 0) {
          return;
        }
        if (!targets.targetResult[t.userId]) {
          targets.changedTarget.push(t.userId);
        }

        if (targets.targetResult[t.userId] && !sameTarget(t, targets.targetResult[t.userId])) {
          //判断是否变化
          targets.changedTarget.push(t.userId);
        }
        targets.targetResult[t.userId] = t;
      })


      //将data之外的移除
      let dataId = data.map(t => t.userId);
      for (let key in targets.targetResult) {
        if (dataId.indexOf(key) < 0) {
          targets.targetResult[key] = null;
          targets.delTarget.push(key);
        }
      }
    }
    targets.index += 1;


    store.commit('setTargetUnitList', targets)

  }).catch((e) => {
    ElMessage.error("获取目标数据错误")
  })
}

//判断旧的目标和新的目标有没有变化
function sameTarget(target, oTarget) {
  if (!target || !oTarget) {
    return;
  }
  return target.longitude == oTarget.longitude && target.latitude == oTarget.latitude && target.spotBeamId == oTarget.spotBeamId;
}


let timer;
onMounted(() => {
  initOpenLayers().then(() => {
    return spotBeamConf()
  }).then(() => {
    const satelliteId = formMap.satelliteId
    const systemType = formMap.systemType
    return spotBeamInfo(satelliteId, systemType)
  }).then(({wideDots, narrowDots}) => {
    formMap.wideDots = wideDots
    formMap.narrowDots = narrowDots
    return satelliteInfoList()
  }).then(() => {
    return getAllTarget()
  }).catch((e) => {
  })


  timer = setInterval(() => getAllTarget(), 10000)
})


onUnmounted(() => {
  if (olMap.value) olMap.value.setTarget(null)
  olMap.value = null
  clearInterval(timer);
  console.log("openlayers map remove")
})
</script>
<style lang="scss" scoped>
@import url('@/assets/css/vars.css');

.map-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  box-sizing: border-box;
  background: var(--bgColor1);

  .open-layers {
    height: calc(100% - 50px);
    width: 100%;
  }

  .popup-extra {
    display: flex;
    align-items: center;
  }

  .popup-close {
    margin-left: 5px;
    cursor: pointer;
  }

  .ol-popup {
    position: absolute;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.2);
    padding: 15px;
    border-radius: 10px;
    bottom: -12rem;
    left: 20px;
    min-width: 260px;
    box-sizing: border-box;

    .drop-ev {
      width: 190px;
      height: 55px;
      position: absolute;
      top: 0px;
      left: 0px;
      cursor: grab;
    }
  }

  .map-target-detail {
    z-index: 99;
    position: absolute;
    top: 10px;
    display: none;
    width: 260px;
    height: calc(100% - 70px);
    border-left: 4px solid var(--bgColor2);
    border-right: 4px solid var(--bgColor2);
    background-color: var(--bgColor1);
    right: 10px;
    padding-left: 20px;
    opacity: 0.8;
    border-radius: 6px;

    &.open {
      display: block;
    }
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

  .target-drawer-bg {
    position: absolute;
    bottom: 0;
    width: 100%;
    height: 150px;
    background: var(--bgColor1);
    z-index: 999;

    .drawer-heard {
      padding: 0 10px;
      height: 30px;
      color: var(--txColor1);
      font-weight: bold;
      font-size: 17px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      border-bottom: 1px solid var(--borderBgColor);

      .drawer-close {
        cursor: pointer;
      }
    }
  }
}

.satellite-dialog-bg {
  width: 100%;
  height: 100%;
  color: #FFFFFF;
  position: relative;
}

// :deep(.ol-zoom) {
//   top: 2.5rem;

//   button {
//     height: 30px;
//     width: 30px;
//     font-size: 20px;
//     font-weight: 600;
//   }
// }

// :deep(.layer-switcher.shown .panel) {
//   color: #000000;
//   font-size: 15px;
// }</style>