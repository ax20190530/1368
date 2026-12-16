<template>
  <div class="add-btn">
    <el-button class="add-btn-size" @click="openSpotBeamDialog()">
      <svg-icon class="icon-size" name="edit"/>
    </el-button>
  </div>
  <div>
    <el-dialog class="spot-beam-dialog" destroy-on-close title="波束配置" v-model="spotBeamDialog.model">
      <div style="height: 220px">
        <span>已配置：</span>
        <div v-if="spotBeamDialog.list.length === 0">无</div>
        <el-tabs v-else v-model="spotBeamDialog.value" type="card" closable @tab-remove="removeTab">
          <el-tab-pane v-for="tab in spotBeamDialog.list"
                       :key="tab"
                       :name="tab.spotBeamId">
            <template #label>
              <span>{{ tab.spotBeamId }}{{ tab.beamType === 1 ? '(区域)' : tab.beamType === 2 ? '(窄点)' : '' }}</span>
            </template>
            <el-scrollbar>
              <div>
                <div>前向频率:</div>
                <el-input style="width: 220px;" type="number" v-model="tab.fwd" placeholder="请输入"></el-input>
                <div>返向频率:</div>
                <div style="display: flex">
                  <el-input style="width: 220px;margin-right: 5px;" v-for="item in tab.retList" type="number"
                            v-model="item.freq" placeholder="请输入"></el-input>
                </div>
              </div>
            </el-scrollbar>
          </el-tab-pane>
        </el-tabs>
      </div>
      <div style="height: calc(100% - 230px);margin-top: 10px;">
        <ModeMap :mapData="props.spotBeamData" @mapOperate="mapOperate"/>
      </div>
      <template #footer>
        <el-button @click="spotBeamDialog.model = false">取消</el-button>
        <el-button type="primary" @click="saveSpotBeam">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import ModeMap from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/MainView/ModeMap.vue";
import SvgIcon from "@/components/SvgIcon/index.vue";
import {reactive, watch} from "vue";
import {deepClone} from "@/utils/commonUtil";
import {Plus} from "@element-plus/icons-vue";

const props = defineProps({
  spotBeamData: Object
})

const emits = defineEmits(['spotBeamOperate'])

const spotBeamDialog = reactive({
  model: false,
  value: '',
  list: [],
  regional: '',
  narrow: ''
})

const mapOperate = (data) => {
  data = data || {}
  const {spotBeamId, type} = data
  if (!spotBeamId || !type) return;
  let list = spotBeamDialog.list
  const find = list.find(item => spotBeamId && item?.spotBeamId === spotBeamId)
  if (!find) {
    list = list.filter(item => item?.beamType !== type)
    let retList = []
    if (type === 1) retList = [{freq: ''}, {freq: ''}]
    if (type === 2) retList = [{freq: ''}]
    let obj = {
      beamType: type,
      spotBeamId: spotBeamId,
      fwd: '',
      retList: retList
    }
    list.push(obj)
    spotBeamDialog.list = list
  }
  spotBeamDialog.value = data?.spotBeamId
}

const removeTab = (spotBeamId) => {
  let list = spotBeamDialog.list
  list = list.filter(item => item?.spotBeamId !== spotBeamId)
  spotBeamDialog.list = list
  if (spotBeamDialog.list.length > 0) spotBeamDialog.value = list[0].spotBeamId
}

const handleSpotBeam = () => {
  const list = spotBeamDialog.list || []
  let regional = ''
  let narrow = ''
  list.forEach(item => {
    if (item?.beamType === 1) regional = {
      spotBeamId: item.spotBeamId || '',
      fwd: item.fwd || '',
      retList: item.retList || []
    }
    if (item?.beamType === 2) narrow = {
      spotBeamId: item.spotBeamId || '',
      fwd: item.fwd || '',
      retList: item.retList || []
    }
  })
  emits('spotBeamOperate', {regional: regional, narrow: narrow})
}

const saveSpotBeam = () => {
  handleSpotBeam()
  spotBeamDialog.model = false
}

const openSpotBeamDialog = () => {
  const list = []
  let regional = deepClone(props.spotBeamData.regional) || ''
  if (regional) {
    regional.beamType = 1
    list.push(regional)
  }
  let narrow = deepClone(props.spotBeamData.narrow) || ''
  if (narrow) {
    narrow.beamType = 2
    list.push(narrow)
  }
  spotBeamDialog.list = list
  if (spotBeamDialog.list.length > 0) spotBeamDialog.value = list[0].spotBeamId
  spotBeamDialog.model = true
}

</script>
<style scoped lang="scss">
.add-btn {
  height: 100%;
  width: 30px;

  .add-btn-size {
    width: 100%;
  }

  .icon-size {
    height: 20px;
    width: 20px;
  }
}

:deep(.spot-beam-dialog) {
  height: 90%;
  width: 90%;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  margin: 0;

  .el-dialog__body {
    height: calc(100% - 116px);
    box-sizing: border-box;
    color: #FFFFFF;
  }
}
</style>