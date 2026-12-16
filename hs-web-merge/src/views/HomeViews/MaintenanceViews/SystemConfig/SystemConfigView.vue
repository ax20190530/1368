<template>
  <div class="system-config-view">
    <!-- <el-scrollbar style="height:100%"> -->
    <div class="system-config-top">
      <div class="config-left">
        <div class="config-left-title">
          <DivTitle :titleName="'工作模式'"/>
          <div class="view-heard">
            <el-popconfirm title="是否修改模式?" @confirm="setSpotBeamControlMode" confirm-button-text="确认"
                           cancel-button-text="取消" v-if="spotBeamControlMode != null">
              <template #reference>
                <el-switch active-text="自动控守"
                           inactive-text="手动控守" inline-prompt
                           @change="changeSpotBeamControl" v-model="spotBeamControlMode"></el-switch>
              </template>
            </el-popconfirm>
            <el-popconfirm title="是否修改模式?" @confirm="setTrainingMode" confirm-button-text="确认"
                           cancel-button-text="取消" v-if="trainingMode != null">
              <template #reference>
                <el-switch active-text="训练模式" inactive-text="实战模式" inline-prompt
                           @change="changeTrainingMode" v-model="trainingMode"
                           style="--el-switch-on-color:#07fbe7;--el-switch-off-color:#d9d94a;--el-color-white:#1b2124;font-weight: bold;"></el-switch>
              </template>
            </el-popconfirm>
          </div>
        </div>
        <div class="config-content">
          <ul class="config-models">
            <li v-for="(item, key) in workModels" :key="key" :class="{ 'active': item.check }"
                @click="checkModel(item, key)">
              <el-icon v-if="basicConfig.workingMode == key + 1">
                <svg-icon name="pointer"/>
              </el-icon>
              {{ item.label }}
            </li>
            <el-popconfirm title="是否修改模式?"  @confirm="setModal" confirm-button-text="确认" cancel-button-text="取消"
                           v-if="trainingMode != null">
              <template #reference>
                <el-button style="height: 36px;" v-if="basicConfig.workingMode !== model" type="primary">切换</el-button>
              </template>
            </el-popconfirm>
          </ul>
          <!--                    <ul class="config-option">-->
          <!--                        <li>-->
          <!--                            <el-icon :class="{ 'active': basicConfig.devicePlatformType == 0 }">-->
          <!--                                <svg-icon name="bianxie" />-->
          <!--                            </el-icon>-->
          <!--                        </li>-->
          <!--                        <li>-->
          <!--                            <el-icon :class="{ 'active': basicConfig.devicePlatformType == 2 }">-->
          <!--                                <svg-icon name="chuan" />-->
          <!--                            </el-icon>-->
          <!--                        </li>-->
          <!--                    </ul>-->

          <svg viewBox="0 0 110 70" class="monitor-center-svg" style="margin-top:-40px">
            <polyline v-for="(item, index) in store.state.systemConfig[`svgLineList${model}`]" :key="index"
                      :points="item.point" :stroke="item.color || '#0b4b8f'"
                      :style="{'marker-end':`url(${item.color})`}"
                      style="stroke-width: 0.5; fill:none;">
            </polyline>
            <template v-for="(item, index) in store.state.systemConfig[`svgList${model}`]" :key="index">
              <image v-if="item.value !== 12" style="cursor: pointer" @click="checkSvg(item)"
                     :href="item.imgType ? `/img/${item.value}.${item.imgType}` : `/svg/${item.value}.svg`"
                     :x="item.x" :y="item.y" :width="item.width" :height="item.height"
                     :transform="rotate(item, item.rotate)"/>
            </template>
            <image :href="`/img/${item.value}.${item.imgType || 'png'}`"
                   v-for="(item, index) in store.state.systemConfig[`imgList${model}`]" :key="index"
                   :x="item.x" :y="item.y" :width="item.width" :height="item.height" :style="item.style"/>
            <text v-for="(item, index) in store.state.systemConfig[`svgTextList${model}`]" :key="index"
                  :x="item.x" :y="item.y" :font-size="item.size" :fill="item.fill" :width="item.width"
                  :height="item.height" :transform="rotate(item, item.rotate)">{{
                item.text === '天线' ? '' : item.text
              }}
            </text>
            <marker id="ff3939" viewBox="0 0 10 10" refX="5" refY="5" style="fill:#ff3939"
                    orient="auto-start-reverse">
              <path d="M 0 0 L 10 5 L0 10z"/>
            </marker>
            <marker id="00f900" viewBox="0 0 10 10" refX="5" refY="5" style="fill:#00f900"
                    orient="auto-start-reverse">
              <path d="M 0 0 L 10 5 L0 10z"/>
            </marker>
          </svg>

          <div style="position: absolute;left: 50%;bottom:10px;transform: translate(-50%, 0);border-left: 1px solid var(--borderBgColor);border-right: 1px solid var(--borderBgColor);border-bottom: 1px solid var(--borderBgColor);">
            <div>
              <div style="font-size: 20px;height:30px;line-height:30px;margin-bottom: 5px;padding-left:10px;background: var(--borderBgColor);">
                <span>功率控制</span>
                <el-popconfirm title="是否修改功率控制?" @confirm="updateStation" confirm-button-text="确认" cancel-button-text="取消"
                               v-if="trainingMode != null">
                  <template #reference>
                    <el-button size="small" style="float: right;" type="primary">应用</el-button>
                  </template>
                </el-popconfirm></div>
            </div>
            <div style="padding: 10px;box-sizing: border-box;width: 600px;display: flex;flex-direction: row;justify-content: space-evenly;">
              <div style="display: flex;">
<!--                <div style="font-size: 18px;width: 20px;display: flex;align-items: center;">侦察</div>-->
                <div style="flex: 1;font-size: 15px;font-weight: 400;">
                  <div style="display: flex;align-items: center;margin-bottom: 10px;justify-content: center;"><div style="width: 110px;text-align: right;">卫星信号衰减值</div><el-input v-model="formStation.ad0TotalAttenuation" placeholder="请输入" style="width: 80px;margin: 0 10px;"></el-input>dB</div>
<!--                  <div style="display: flex;align-items: center;justify-content: center;">抵近目标距离<el-input v-model="formStation.ad1TotalAttenuation" placeholder="请输入" style="width: 80px;margin: 0 10px;"></el-input>公里</div>-->
                  <div style="display: flex;align-items: center;justify-content: center;"><div style="width: 110px;text-align: right;">终端信号衰减</div><el-input v-model="formStation.ad1TotalAttenuation" placeholder="请输入" style="width: 80px;margin: 0 10px;"></el-input>dB</div>
                </div>
              </div>
<!--              <el-divider />-->
              <div style="display: flex;margin-left: 10px;" v-if="model === 1 || model === 3">
<!--                <div style="font-size: 18px;width: 20px;display: flex;align-items: center">攻击</div>-->
                <div style="flex: 1;font-size: 15px;font-weight: 400;">
                  <div style="display: flex;align-items: center;margin-bottom: 10px;justify-content: center;">仿真终端信号发射衰减值<el-input v-model="formStation.da1TotalAttenuation" placeholder="请输入" style="width: 80px;margin: 0 10px;"></el-input>dB</div>
                  <el-text type="warning">提示：设为0表示全功率发射，约为62.5dBm</el-text>
                </div>
              </div>
              <div style="display: flex;margin-left: 10px;" v-if="model === 2">
<!--                <div style="font-size: 18px;width: 20px;display: flex;align-items: center;margin-right: 10px;">攻击</div>-->
                <div style="flex: 1;font-size: 15px;font-weight: 400;text-align: center;">
<!--                  <div>设备位置： {{ deviceLocation?.longitude ? deviceLocation.longitude.toFixed(3) : '&#45;&#45;'}}，{{ deviceLocation?.latitude ? deviceLocation.latitude.toFixed(3) : '&#45;&#45;'}}</div>-->
                  <div style="display: flex;align-items: center;margin-bottom: 10px;justify-content: center;">仿真卫星信号发射衰减值<el-input v-model="formStation.da0TotalAttenuation" placeholder="请输入" style="width: 80px;margin: 0 10px;"></el-input>dB</div>
<!--                  <el-radio-group v-model="formStation.radio">-->
<!--                    <el-radio value="1" size="large">目标位置： <el-input v-model="formStation.longitude" placeholder="经度" style="width: 80px;margin: 0 10px;"></el-input> <el-input v-model="formStation.latitude" placeholder="纬度" style="width: 80px;"></el-input></el-radio>-->
<!--                    <el-radio value="2" size="large">作用距离： <el-input v-model="formStation.da0TotalAttenuation" placeholder="请输入" style="width: 80px;margin: 0 10px;"></el-input>公里</el-radio>-->
<!--                  </el-radio-group>-->
                </div>
              </div>
            </div>
          </div>
          <template v-if="transSceiverVisible">
            <TransServiceConfig :visible="transSceiverVisible" @close="transSceiverVisible = false"
                                :model="model" :checked="checkedSvg"/>
          </template>
          <template v-if="antennaServiceVisible">
            <AntennaServiceConfig :visible="antennaServiceVisible" @close="antennaServiceVisible = false"
                                  :model="model" :checked="checkedSvg"/>
          </template>
        </div>
      </div>
      <div class="config-right">
        <el-scrollbar>
          <DivTitle :titleName="'通道资源分配'"/>
          <div class="config-passway">
            <div class="z-flex-spacebetween" style="align-items: center">
              <p class="config-passway-option">
                                <span>
                                    <el-button type="primary" @click="SystemCollectConfigVisible = true"
                                               style="margin-right:20px;margin-top:4px">选择版本</el-button>
                                    <template v-if="SystemCollectConfigVisible">
                                        <SystemCollectConfig :visible="SystemCollectConfigVisible"
                                                             @close="SystemCollectConfigVisible = false"
                                                             @sendMessage="getSelectFPGAProcessInfoVOList"
                                                             @sendUpload="uploadFPGA"/>
                                    </template>


                                    <h4 style="line-height: 40px;">
                                        <span style="margin-right:5px">版本：{{
                                            store.state.systemConfig.collectDataList.version
                                          }}</span>
                                        <span style="margin-right:5px">日期:{{
                                            store.state.systemConfig.collectDataList.time
                                          }}</span>
                                        <span style="margin-right:5px">说明：{{
                                            store.state.systemConfig.collectDataList.details
                                          }}</span>
                                    </h4>
                                </span>
              </p>
              <p class="config-passway-legend" style="height: 26px;">

                                <span v-for="(item, index)  in collectDataList.list" :key="index"
                                      :style="{ 'background-color': store.state.systemConfig.collectColorList[index] }">
                                    {{ item.label }}
                                </span>
              </p>
            </div>
            <ul>
              <li v-for="(item, index) in passageList.list" :key="index"
                  :style="{ 'background-color': item.color }">
                <el-popover :width="180" trigger="click" popper-class="popover-passway">
                  <template #reference>
                    <div class="config-passway-block">
                      <i>{{ item.label }}</i>
                      <span class="config-icon"
                            v-if="passwaryConfig.ddc.use.indexOf(item.label) > -1">DDC
                                                <p @click.stop="removeBlock('ddc', item.label)">x</p>
                                            </span>
                      <!-- <span class="config-icon"
                          :style="{ 'backgroundColor': passwaryConfig.test.color }"
                          v-if="passwaryConfig.test.use.indexOf(item.label) > -1">检测
                          <p @click.stop="removeBlock('test', item.label)">x</p>
                      </span> -->
                      <span class="config-icon"
                            v-if="passwaryConfig.solve.use.indexOf(item.label) > -1">解调
                                                <p @click.stop="removeBlock('solve', item.label)">x</p>
                                            </span>
                    </div>
                  </template>
                  <div class="config-passway-content">
                    <p style="font-weight: bold;font-size: 18px">{{ item.name }}</p>
                    <p class="z-flex-spacebetween" style="margin-top:10px">
                                            <span>DDC：
                                                <i>({{ passwaryConfig.ddc.use.length }} /4)</i>
                                            </span>
                      <el-button type="primary" style="margin-left:10px"
                                 :disabled="passwaryConfig.ddc.use.length >= 4 || passwaryConfig.ddc.use.indexOf(item.label) > -1"
                                 size="small" @click="passwaryConfig.ddc.use.push(item.label)">
                        添加
                      </el-button>
                    </p>
                    <!-- <p>

                        <span>检测：
                            <i>({{ passwaryConfig.test.use.length }} /4)</i>
                        </span>
                        <el-button type="primary" style="margin-left:10px"
                            :disabled="passwaryConfig.test.use.length >= 4" size="small"
                            @click="passwaryConfig.test.use.push(item.label)">
                            添加
                        </el-button>
                    </p> -->
                    <p v-if="item.type != 'RetRegion' && item.type != 'RetNarrow'" type="primary"
                       class="z-flex-spacebetween" style="margin-top:10px">
                                            <span>解调：
                                                <i>({{ passwaryConfig.solve.use.length }} /4)</i>
                                            </span>
                      <!-- <el-switch style="margin-left:10px" @change="setSolveRet"
                          v-if="item.type == 'RetRegion' || item.type == 'RetNarrow'"
                          v-model="passwaryConfig.solve.ret" /> -->
                      <el-button style="margin-left:10px" type="primary"
                                 :disabled="passwaryConfig.solve.use.length >= 4 || passwaryConfig.solve.use.indexOf(item.label) > -1"
                                 size="small" @click="passwaryConfig.solve.use.push(item.label)">
                        添加
                      </el-button>
                    </p>
                  </div>
                </el-popover>
              </li>
            </ul>
          </div>
          <div class="config-passway-option config-passway-foot">
            <p class="passway-foot-title" style="width:100%">数据采集配置</p>
            <div style="padding:10px">
              <div style="width:100%;">
                <p>
                  <span style="color: #ccc;">DDC</span>：
                  <span>
                                        <span class="passway-foot-code"
                                              :style="{ 'backgroundColor': passageList.list[item].color }"
                                              v-for="item in passwaryConfig.ddc.use">{{
                                            item
                                          }}</span>
                                        <span style="margin-left:10px;color:#ffb100;font-style: italic;">({{
                                            passwaryConfig.ddc.use.length
                                          }}
                                            /4)</span>
                                    </span>
                </p>
                <p class="z-flex">
                  <span style="color: #ccc;">检测</span>：
                  <span style="padding-top:10px;margin-left: 19px;">
                                        <el-checkbox-group class="z-drak-checkbox" v-model="passwaryConfig.test.use">
                                            <el-checkbox v-for="(item, index) in passwaryConfig.test.list"
                                                         :key="index.value" :value="item.value">{{
                                                passwaryConfig.test.list[index].label
                                              }}</el-checkbox>
                                        </el-checkbox-group>
                                    </span>
                </p>
                <p>
                  <span style="color: #ccc;">解调</span>：
                  <span style="margin-left:14px">
                                        前向：<span class="passway-foot-code"
                                                   :style="{ 'backgroundColor': passageList.list[item].color }"
                                                   v-for="item in passwaryConfig.solve.use.filter(v => v != 'ret')">{{
                      item
                    }}</span>
                                    </span>
                  <span style="margin-left:20px">
                                        返向：
                                        <el-switch style="margin-left:10px" v-model="passwaryConfig.solve.ret"
                                                   :disabled="passwaryConfig.solve.use.length >= 4 && passwaryConfig.solve.ret != true"
                                                   @change="setSolveRet"/>
                                        <span style="margin-left:10px;color:#ffb100;font-style: italic;">({{
                                            passwaryConfig.solve.use.length
                                          }}
                                            /4)</span>
                                    </span>
                </p>
                <p>
                  <span style="color: #ccc;">译码</span>：
                  <span>
                                        <el-switch style="margin-left:14px" @change="setDecodeRet"
                                                   v-model="passwaryConfig.decode.ret"/>
                                    </span>
                </p>
                <p class="z-flex">调试采集文件保存目录：
                  <p style="font-size: 14px;font-weight: 100;">
                    /home/kylin/FPGAData/
                  </p>
                  <el-input v-model="saveFolder"/>
                  <p style="font-size: 14px;font-weight: 100;margin-left:10px;" class="z-warn">{{
                      collectInputWrarn
                    }}</p>
                </p>
              </div>
              <div>
                <el-button type="warning" v-if="collectState.startSaveData" @click="stopCollectData"
                           style="margin-right:10px;">停止采集
                </el-button>
                <el-button type="primary" style="margin-right:10px;" v-else
                           @click="startCollectData">开始采集
                </el-button>
                <span>{{ collectReloadText }}</span>
                <el-button type="info" @click="clearPassway">清空配置</el-button>
              </div>
            </div>
          </div>
        </el-scrollbar>
      </div>
    </div>
    <!-- </el-scrollbar> -->
  </div>
</template>
<script setup>
import {reactive, ref, computed, onMounted} from "vue";
import DivTitle from "@/components/DivTitle.vue";
import SystemCollectConfig from '@/components/HomeViews/MaintenanceViews/SystemConfig/SystemCollectConfig.vue'
import {useStore} from "vuex";
import {
  startCollectDataApi,
  updateBasicConfigApi,
  stopCollectDataApi,
  setTrainingModeApi, setSpotBeamControlModeApi, updateStationConfig, getSysConfigApi
} from '@/api/HomeViews/MaintenanceViews/SystemConfig';
import {regExp} from '@/utils/formRuleUtil.js';
import {ElMessage} from "element-plus";
import TransServiceConfig from '@/components/HomeViews/MaintenanceViews/SystemConfig/TransServiceConfig.vue'
import AntennaServiceConfig from '@/components/HomeViews/MaintenanceViews/SystemConfig/AntennaServiceConfig.vue'
import {getPointsDistance} from "@/utils/turfUtil";
import {stringToJson} from "@/utils/commonUtil";

const store = useStore();
//********************************通道调试*********************************/
//查询通道历史版本
async function getSelectFPGAProcessInfoVOList(isReload) {
  if (isReload) {
    ElMessage.warning(isReload);
  }
  await store.dispatch('getSelectFPGAProcessInfoVOList');
  initCollect();
}

getSelectFPGAProcessInfoVOList();


//重载FPGA
async function uploadFPGA() {
  await store.dispatch('getSelectFPGAProcessInfoVOList');
  initCollect();
}


let SystemCollectConfigVisible = ref(false);
let collectInputWrarn = ref();

//获取通道状态
store.dispatch('getCollectDataStatus');

//通道
let collectState = computed(function () {
  return store.state.systemConfig.collectState;
})

//通道
let collectDataList = computed(function () {
  return store.state.systemConfig.collectDataList;
})


// //查询所有通道信息
// async function getCollectState() {
//     await store.dispatch('getFPGAProcess');
//     initCollect();
// }
// getCollectState();
//删除所有通道
function clearPassway() {
  let obj = JSON.parse(JSON.stringify(passwaryJson));
  for (let key in obj) {

    passwaryConfig[key] = obj[key];
  }

}

//删除某一个通道
function removeBlock(key, label) {
  passwaryConfig[key].use.splice(passwaryConfig[key].use.findIndex(k => k == label), 1)
}

//通道配置选项
let passwaryJson = {
  ddc: {
    label: 'DDC',
    color: 'red',
    value: 'DDC',
    use: []
  },
  test: {
    label: '检测',
    value: 'DETECT',
    list: [{
      label: 'SBB',
      value: 0,
    }, {
      label: 'LBB/FBB',
      value: 1,
    }],
    use: []
  },
  solve: {
    label: '解调',
    value: 'DEMODULATE',
    ret: false,
    use: []
  },
  decode: {
    label: '译码',
    color: 'yellow',
    value: 'DECODE',
    ret: false,
    use: []
  }
}
let passwaryConfig = reactive(JSON.parse(JSON.stringify(passwaryJson)))

//选择解调的sitch
function setSolveRet(data) {
  if (data) {
    passwaryConfig.solve.ret = true;
    passwaryConfig.solve.use.push('ret');
  } else {
    passwaryConfig.solve.ret = false;
    passwaryConfig.solve.use = passwaryConfig.solve.use.filter(v => v != 'ret');
  }
}

//选择译码switch
function setDecodeRet(data) {
  if (data) {
    passwaryConfig.decode.ret = true;
  } else {
    passwaryConfig.decode.ret = false;
  }
}

//保存工作目录
const dayjs = require('dayjs')
let saveFolder = ref(dayjs(new Date()).format('YYYYMMDD'))

//设置工作模式
function setGain(item, key) {
  if (key == 'add') item.gain += 100;
  if (key == 'remove') item.gain -= 20;
}

//构建通道数量
let passageList = reactive({
  list: []
});
//如果需要重启生效，提醒用户
let collectReloadText = ref();

function initCollect(isReload) {
  passageList.list = [];
  collectReloadText.value = isReload;
  let collectInfo = store.state.systemConfig.collectDataList;
  let fwdList = ['Global', 'FwdRegion', 'FwdNarrow']
  if (collectInfo.list && collectInfo.list.length) {
    let id = 0;
    let colorList = store.state.systemConfig.collectColorList;
    for (let i = 0; i < collectInfo.list.length; i++) {
      for (let x = 0; x < collectInfo.list[i].count; x++) {
        passageList.list.push({
          name: collectInfo.list[i].label,
          label: id,
          color: colorList[i],
          type: collectInfo.list[i].type,
          forwardRet: fwdList.indexOf(collectInfo.list[i].type) > -1 ? 'fwd' : 'ret'
        })
        id++;
      }
    }
  }

}

// initCollect();

//开始采集
function startCollectData() {
  if (!regExp.isNumberLetter(saveFolder.value)) {
    collectInputWrarn.value = '文件名仅包含数字字母';
    return;
  }

  collectInputWrarn.value = '';

  let newData = [{
    channelNo: passwaryConfig.ddc.use,
    dataType: 'DDC'
  }, {
    channelNo: passwaryConfig.test.use,
    dataType: 'DETECT'
  }, {
    channelNo: passwaryConfig.solve.use.map(item => {
      if (item == 'ret') {
        return passageList.list.find(v => v.forwardRet == 'ret').label
      } else {
        return item;
      }
    }),
    dataType: 'DEMODULATE'
  }, {
    channelNo: passwaryConfig.decode.ret ? [1] : [0],
    dataType: 'DECODE'
  }];
  let list = [];
  newData.forEach(item => {
    if (item.dataType == 'DECODE' && item.channelNo[0] === 0) {
      return;
    }
    list = [...list, ...item.channelNo]
  })

  if (list.length == 0) {
    ElMessage.warning("请选择采集数据");
    return;
  }

  startCollectDataApi({
    dataFolder: `/home/kylin/FPGAData/${saveFolder.value}`,
    dataInfoList: newData
  }).then(res => {

    store.dispatch('getCollectDataStatus');
    ElMessage.success("开始采集任务");
  })
}

//停止采集
function stopCollectData() {
  stopCollectDataApi().then(res => {
    store.dispatch('getCollectDataStatus');
    ElMessage.info("停止采集任务");
  }).catch(err => console.log(err));
}


//********************************工作模式*********************************/
//训练模式
let trainingMode = computed(() => store.state.systemConfig.trainingMode);
//查询训练模式
store.dispatch('getTrainingMode');

//********************************工作模式*********************************/
//控守模式
let spotBeamControlMode = computed(() => store.state.systemConfig.spotBeamControlMode);
//查询控守模式
store.dispatch('getSpotBeamControlMode');

//修改训练模式，禁用默认行为
function changeTrainingMode(state) {
  trainingMode.value = !state;
}

const changeSpotBeamControl = (state) => {
  spotBeamControlMode.value = !state;
}

//修改训练模式
function setTrainingMode() {
  setTrainingModeApi({
    trainingMode: !trainingMode.value ? 1 : 0,
  }).then(res => {
    store.dispatch('getTrainingMode');
  }).catch(err => {
    ElMessage.error("修改训练模式失败");
  })
}

//修改训练模式
function setSpotBeamControlMode() {
  setSpotBeamControlModeApi({
    spotBeamControlMode: !spotBeamControlMode.value ? 1 : 0,
  }).then(res => {
    store.dispatch('getSpotBeamControlMode');
  }).catch(err => {
    ElMessage.error("修改控守模式失败");
  })
}

let rotate = computed(() => function (item, rotate) {
  return rotate ? `translate(${item.x + item.width / 2},${item.y + item.height / 2}) rotate(${rotate}) translate(-${item.x + item.width / 2},-${item.y + item.height / 2})` : ''
})
//工作站使用情况
let isBasicConfig = false;
let basicConfig = computed(() => {
  if (!isBasicConfig && store.state.systemConfig.basicConfig.workingMode) {
    model.value = store.state.systemConfig.basicConfig.workingMode;
    workModels[store.state.systemConfig.basicConfig.workingMode - 1].check = true;
    isBasicConfig = true;
  }
  return store.state.systemConfig.basicConfig
});

store.dispatch('getBasicConfig');


//设置便携式收发机配置
let transSceiverVisible = ref(false);
//设置天线配置
let antennaServiceVisible = ref(false);
let checkedSvg = {};

function checkSvg(item) {
  switch (item.value) {
    case 'setting':
      //11代表收发机
      transSceiverVisible.value = true;
      checkedSvg = item;
      break;
    case 'antenna':
      //11代表收发机
      antennaServiceVisible.value = true;
      checkedSvg = item;
      break;
    default:
      break;
  }
}

//工作模式
let workModels = reactive([{
  label: "返向链路信号生成模式",
  check: false,
  list: [{
    label: 'AD1',
    gain: 100,
    power: 10000,
  }, {
    label: 'DA1',
    gain: 300,
    power: 10000,
  }, {
    label: 'DA2',
    gain: 120,
    power: 10000,
  }]
}, {
  label: "系统信号生成模式",
  check: false,
  list: [{
    label: 'AD1'
  }, {
    label: 'AD2'
  }, {
    label: 'DA1'
  }]
}, {
  label: "终端信号生成模式",
  check: false,
  list: [{
    label: 'AD1'
  }, {
    label: 'DA1'
  }, {
    label: 'DA2'
  }]
},])

// //选择的天线列表
// let antennaList = reactive({
//     list: []
// });
// //根据模式选择对应的天线
// function checkAntenna() {
//     antennaList = workModels.filter(v => v.check)[0];
// }
// checkAntenna();
//设置工作模式
function setModal() {
  updateBasicConfigApi({
    ...basicConfig.value,
    ...{
      workingMode: model.value
    }
  }).then(res => {
    if (res.code != 200) {
      ElMessage.error(res.msg);
      return;
    }
    store.dispatch('getBasicConfig');
    updateStation()
    ElMessage.success('应用成功');
  }).catch(err => {
    ElMessage.error(err);
  });
}

const updateStation = () => {

  var distance = getDistance(formStation.longitude,formStation.latitude);

  //下发功率控制
  let obj = {
    radio:formStation.radio,
    longitude:formStation.longitude,
    latitude:formStation.latitude,
    da0Antenna: distance,//通过经纬度计算出来的整数
    ad0TotalAttenuation:formStation.ad0TotalAttenuation,
    ad1TotalAttenuation:formStation.ad1TotalAttenuation,
    da0TotalAttenuation:formStation.da0TotalAttenuation,
    // da0TotalAttenuation:formStation.radio === '1' ? distance : formStation.da0TotalAttenuation,
    da1TotalAttenuation:formStation.da1TotalAttenuation
  }
  console.log(obj)
  updateStationConfig(obj).then(()=>{}).catch(()=>{})
}

onMounted(()=>{
  getSysConfigApi({configKey: "STATION_CONFIG"}).then(res => {
    const data = res?.data || {}
    let {configValue} = data
    if (configValue) configValue = stringToJson(configValue) || {}
    else configValue = {}
    formStation.radio = configValue?.radio || '1'
    formStation.longitude = configValue?.longitude || ''
    formStation.latitude = configValue?.latitude || ''
    formStation.da0Antenna = configValue?.da0Antenna || ''
    formStation.ad0TotalAttenuation = configValue?.ad0TotalAttenuation === 0 ? configValue?.ad0TotalAttenuation : configValue?.ad0TotalAttenuation || ''
    formStation.ad1TotalAttenuation = configValue?.ad1TotalAttenuation === 0 ? configValue?.ad1TotalAttenuation : configValue?.ad1TotalAttenuation || ''
    formStation.da0TotalAttenuation = configValue?.da0TotalAttenuation === 0 ? configValue?.da0TotalAttenuation : configValue?.da0TotalAttenuation || ''
    formStation.da1TotalAttenuation = configValue?.da1TotalAttenuation === 0 ? configValue?.da1TotalAttenuation : configValue?.da1TotalAttenuation || ''
  }).catch(()=>{})
})


const getDistance = (longitude, latitude) => {
  if (!longitude || !latitude || !deviceLocation.value.longitude || !deviceLocation.value.latitude) return;
  const pointsDistance = getPointsDistance([deviceLocation.value.longitude, deviceLocation.value.latitude], [longitude, latitude], 'kilometers');
  return Math.ceil(pointsDistance)
}

//选择工作模式
let model = ref(1);

const deviceLocation = computed(() => store.state.deviceLocation)

const formStation = reactive({
  radio:'1',
  longitude:'',
  latitude:'',
  da0Antenna:'',//通过经纬度计算出来的整数
  ad0TotalAttenuation:'',
  ad1TotalAttenuation:'',
  da0TotalAttenuation:'',
  da1TotalAttenuation:''
})

function checkModel(item, index) {
  workModels.forEach(model => model.check = false);
  item.check = true;
  model.value = index + 1;
  // checkAntenna();
}


</script>

<style lang="scss" scoped>
h1,
h4,
p {
  margin: 0px;
}

.system-config-view {
  height: 100%;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
  flex: 1;

  .el-scrollbar__view {
    height: 100%;
  }

  .el-button {
    height: 30px;
    border-radius: 0px;
  }

  .el-input {
    .el-input__wrapper {
      border-radius: 0px;
      border: 0px;
      box-shadow: none;
      background-color: #0b4b8f;
      border-bottom: 1px solid #fff;

      .el-input__inner {
        color: #fff;
      }
    }
  }

  ul {
    list-style: none;
    margin: 0px;
    padding: 0px;
  }


  .system-config-top {
    height: 100%;
    width: 100%;
    display: flex;
    align-items: stretch;

    .config-left,
    .config-right {
      position: relative;
      width: 50%;
      // border: 1px solid #00F7FF;
      background: #01172e;
      display: flex;
      flex-direction: column;

      .config-content {
        flex: 1;
        flex-direction: column;
        display: flex;
        padding: 20px;
      }

      .config-left-title {
        position: relative;

        .el-switch {
          margin-right: 10px;
        }

      }


    }

    .config-right {

      .config-passway-option {
        margin: 10px 0px;
        display: flex;
        font-size: 14px;
        line-height: 34px;
        padding: 0px 0px;
        font-weight: bold;
        justify-content: space-between;

        .el-input {
          width: 120px;
        }
      }

      .config-passway-foot {
        flex-wrap: wrap;
        background-color: #0b4b8f;
        // border: 1px solid #0071e7;
        padding: 0px;
        margin: 0px 20px;

        .passway-foot-code {
          margin-right: 10px;
          font-size: 14px;
          color: #000;
          width: 26px;
          height: 25px;
          line-height: 25px;
          display: inline-block;
          text-align: center;
        }

        .passway-foot-title {
          padding-left: 20px;
          width: 100%;
          background-color: #0a243e;
        }
      }


      .config-passway {
        margin: 0px 20px;

        .config-passway-legend {
          display: flex;
          margin-bottom: 0px;
          justify-content: end;
          font-weight: bold;
          margin-right: 0px;

          span {
            padding: 5px 8px;
            line-height: 16px;
            color: #000;
            cursor: pointer;
          }
        }

        ul {
          display: flex;
          flex-wrap: wrap;
          justify-content: center;

          li {
            cursor: pointer;
            width: 60px;
            height: 60px;
            background: #f00;
            margin-right: 10px;
            margin-bottom: 10px;
            color: #000;
            font-weight: bold;
            font-size: 14px;
            display: flex;

            .config-passway-block {
              flex: 1;
              display: flex;
              flex-wrap: wrap;
              flex-direction: column;
              justify-content: center;
              position: relative;

              i {
                position: absolute;
                bottom: 2px;
                right: 2px;
              }

              .config-icon {
                padding: 0px 1px;
                box-sizing: border-box;
                text-align: center;
                border: 1px dashed #000;
                margin-bottom: 2px;
                position: relative;
                line-height: 24px;
                font-size: 12px;

                p {
                  position: absolute;
                  width: 16px;
                  height: 15px;
                  line-height: 13px;
                  top: -8px;
                  right: -8px;
                  background-color: #f00;
                  color: #fff;
                  border-radius: 50%;
                  display: inline-block;
                }
              }
            }


            &:hover {
              filter: saturate(300%);
            }
          }
        }
      }
    }

    .config-left {
      margin-right: 20px;

      .config-models {
        display: flex;
        font-size: 16px;
        margin: 0px;
        padding: 0px;
        z-index: 10;


        li {
          padding: 10px 40px;
          margin-right: 10px;
          background: #0a243e;
          cursor: pointer;
          position: relative;

          .el-icon {
            font-size: 18px;
            position: absolute;
            top: 10px;
            left: 10px;
          }

          &.active {
            background: #0b4b8f;
          }
        }
      }

      .config-option {
        position: absolute;
        top: 50px;
        right: 10px;
        z-index: 10;

        .el-icon {
          width: 50px;
          height: 50px;
          background-color: #0a243e;
          border-radius: 50%;
          font-size: 24px;
          margin-bottom: 10px;
          cursor: pointer;

          &:hover {
            background-color: #0b4b8f;
          }

          &.active {
            background-color: #0b4b8f;
          }
        }
      }


      .config-list {
        display: flex;
        flex: 1;
        align-items: center;

        li {
          flex: 1;
          height: 100%;
          margin-right: 20px;
          background-color: #0b4b8f;
          padding: 10px;
          display: flex;
          flex-direction: column;
          justify-content: center;

          .el-icon {
            width: 80px;

            svg {
              width: 80px;
              height: 80px;
            }
          }

          &:last-child {
            margin: 0px;
          }

          h1 {
            text-align: center;
          }

          .config-option {
            display: flex;
            justify-content: center;
            align-items: center;
            flex-direction: column;
            margin-top: 60px;

            .option-bth {
              display: flex;
              flex-direction: column;
              margin: 0px 10px;

              p {
                width: 50px;
                margin: 0px;
                height: 32px;
                background-color: #0a243e;
                cursor: pointer;
                line-height: 32px;
                text-align: center;

                &:hover {
                  background-color: #143e69;
                }

                &:nth-child(1) {
                  margin-bottom: 10px;
                }
              }
            }

          }
        }
      }

    }
  }

  // @media screen and (max-width: 1440px) {
  //     .system-config-top {
  //         height: 400px;
  //     }
  // }

}
</style>