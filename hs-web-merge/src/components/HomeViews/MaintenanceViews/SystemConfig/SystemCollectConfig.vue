<template v-if="props.visible">
  <el-dialog class="dialog-style" title="历史通道版本" width="700" draggable @close="emits('close')" v-model="props.visible">
    <div class="collect-config-content">
      <div class="collect-config-line">
        <div style="display: flex;justify-content: flex-end;margin-bottom:15px">
          <el-upload v-model="collectForm.sendFile" :auto-upload="true" ref="collectFile"
            :before-upload="beforeAvatarUpload" :show-file-list="false" :http-request="uploadModel"
            style="margin-right:10px;">
            <el-button type="primary">上传通道配置</el-button>
          </el-upload>
        </div>
        <div class="mask-box" v-if="isLoading" v-loading="isLoading" element-loading-text="上传中...">
          <!-- <DivLoading /> -->
        </div>
        <el-table class="collect-config-table" :data="selectFPGAProcessInfoVOList" :row-class-name="tableRowColor">
          <el-table-column prop="name" label="名称"></el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="200px">
            <template #default="scope">
              {{ dayjs(new Date(scope.row.createTime)).format('YYYY-MM-DD HH:mm:ss') }}
            </template>
          </el-table-column>
          <el-table-column prop="version" label="版本号"></el-table-column>
          <el-table-column prop="details" label="描述"></el-table-column>
          <el-table-column prop="tableOption" label="操作" width="260px">
            <template #default="scope">
              <el-popconfirm title="重启收发设备主机后生效，确认应用此版本？" width="340px" confirm-button-text="确认" cancel-button-text="取消"
                @confirm="setFPGAFVersion(scope.row)">
                <template #reference>
                  <el-button type="primary" :disabled="!!scope.row.isUse">{{
                    scope.row.isUse ?
                      '已启用' :
                      '应用'
                  }}
                  </el-button>
                </template>
              </el-popconfirm>
              <el-popconfirm title="确认删除此版本？" width="200px" @confirm="delCollect(scope.row)" confirm-button-text="确认"
                cancel-button-text="取消">
                <template #reference>
                  <el-button type="danger" :disabled="!!scope.row.isUse">删除</el-button>
                </template>
              </el-popconfirm>
              <el-popover width="400px" placement="right" trigger="hover">
                <template #reference>
                  <el-button type="info" @mouseenter="initCollect(scope.row)">预览</el-button>
                </template>
                <div>
                  <p class="config-passway-legend" style="height: 26px;">
                    <span v-for="(item, index) in store.state.systemConfig.collectDataList.list" :key="index"
                      :style="{ 'background-color': store.state.systemConfig.collectColorList[index] }">
                      {{ item.label }}
                    </span>
                  </p>
                  <ul class="collect-config-preview">
                    <li v-for="(item, index) in passageList" :key="index" :style="{ 'background-color': item.color }">
                      <div class="config-passway-block">
                        <i>{{ item.label }}</i>
                      </div>
                    </li>
                  </ul>
                </div>
              </el-popover>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <div class="dialog-bottom" style="justify-content: space-between;">
      <span>{{ uploadStatus }}</span>
      <el-button class="cancel-btn" @click="emits('close')">取消</el-button>
    </div>
  </el-dialog>
</template>
<script setup>

import { ref, reactive, computed, watch } from 'vue';
import { useStore } from "vuex";
import dayjs from "dayjs";

const emits = defineEmits(['close', 'sendMessage'])
const props = defineProps(['visible', 'form']);
import { ElLoading } from 'element-plus';

const store = useStore();
import {
  uploadFPGAZipFile,
  loadFPGAProcessApi,
  delFPGAChannelConfigApi,
  saveIsUseByTureApi
} from '@/api/HomeViews/MaintenanceViews/SystemConfig';
import { ElMessage } from "element-plus";

let isLoading = ref(false);


//通道列表
let selectFPGAProcessInfoVOList = computed(function () {
  return store.state.systemConfig.selectFPGAProcessInfoVOList;
})
//通道下标
let collectDataIndex = computed(function () {
  return store.state.systemConfig.collectDataIndex;
})

// let loadFPGAStatus = computed(() => store.state.systemConfig.loadFPGAStatus);

//通道颜色
function tableRowColor(item) {
  if (item.row.isUse == 1) {
    return 'active-line';
  }
}

const batData = computed(() => store.state.websocketData.batData)

watch(batData, value => {
  value = value || {}
  const { commandResult, fileId } = value
  loading.close();
  if (commandResult === 1) {
    saveIsUseByTureApi({ id: fileId }).finally(() => {
      getSelectFPGAProcessInfoVOList();
      const item = selectFPGAProcessInfoVOList.value.find(v => v.id === fileId);
      store.commit('setCollectDataList', JSON.parse(item.fpgaProcessInfo));
      emits('sendMessage', '配置已载入，重启后生效...')
    })
  }
})


//查询通道历史版本
async function getSelectFPGAProcessInfoVOList() {
  await store.dispatch('getSelectFPGAProcessInfoVOList');
}

getSelectFPGAProcessInfoVOList();


let collectFile = ref();

//选择上传配置
let collectForm = reactive({
  sendFile: ''
})

//触发上传
function sendSubmit() {
  collectFile.value.submit();
}

//删除通道
function delCollect(item) {
  delFPGAChannelConfigApi({
    id: item.id
  }).then(res => {
    emits('sendUpload', '配置已上传')
  }).catch(err => {
    ElMessage.error("删除通道失败");
  });
}

//上传通道配置
let uploadStatus = ref();

const beforeAvatarUpload = (file) => {

  const fileName = file.name;
  const isZip = fileName.endsWith('.zip') || fileName.endsWith('.ZIP');
  const isZipMime = file.type === 'application/zip';

  if (!isZip && !isZipMime) {
    ElMessage.error("只能上传.zip 格式文件！");
    return false;
  }

  return true;
}

function uploadModel(data) {
  const form = new FormData();
  form.append("file", data.file)

  let name = data.file.name.replaceAll('.zip', '');
  let names = selectFPGAProcessInfoVOList.value.filter(v => v.name == name);
  if (names.length > 0) {
    ElMessage.info("系统已包含目前版本，请选择其他版本上传");
    return;
  }

  uploadStatus.value = "开始上传";
  isLoading.value = true;
  uploadFPGAZipFile(form).then(res => {
    isLoading.value = false;
    if (res.code != 200) {
      uploadStatus.value = "";
      ElMessage.error("上传失败");
    } else {
      ElMessage.success("上传成功");
      uploadStatus.value = "";
      getSelectFPGAProcessInfoVOList();
    }
  }).catch(err => {
    isLoading.value = false;
    uploadStatus.value = "";
    ElMessage.error("上传失败");
  });
}

//预览通道
let passageList = [];

function initCollect(item) {
  passageList = [];
  let collectInfo = {
    list: JSON.parse(item.fpgaProcessInfo).channelList
  }
  let fwdList = ['Global', 'FwdRegion', 'FwdNarrow']
  if (collectInfo.list && collectInfo.list.length) {
    let id = 0;
    let colorList = store.state.systemConfig.collectColorList;
    for (let i = 0; i < collectInfo.list.length; i++) {
      for (let x = 0; x < collectInfo.list[i].count; x++) {
        passageList.push({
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

//应用通道版本
let loading

function setFPGAFVersion(item) {
  store.commit('setLoadFPGAStatus', true);
  loading = ElLoading.service({
    lock: true,
    text: '通道配置加载中...',
  })
  loadFPGAProcessApi({ id: item.id, name: item.name || '', ...JSON.parse(item.fpgaProcessInfo) }).then(res => {
    store.commit('setLoadFPGAStatus', false);
    if (res.code !== 200) {
      loading.close();
      ElMessage.error('载入失败')
    }
  }).catch(err => {
    loading.close();
    ElMessage.error('载入失败')
  })


}


</script>

<style lang="scss" scoped>
@import url('@/assets/css/vars.css');

//通道图例样式
.config-passway-legend {
  display: flex;
  margin-bottom: 0px;
  justify-content: center;
  font-weight: bold;
  margin-right: 0px;

  span {
    padding: 2px;
    color: #000;
    cursor: pointer;
  }
}

//通道预览样式
.collect-config-preview {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  margin: 0px;
  padding: 0px;
  margin-top: 10px;

  li {
    cursor: pointer;
    width: 31.6px;
    height: 30px;
    background: #f00;
    margin-right: 10px;
    margin-bottom: 10px;
    color: #000;
    font-weight: bold;
    font-size: 14px;
    display: flex;
    text-align: center;

    .config-passway-block {
      flex: 1;
      display: flex;
      flex-wrap: wrap;
      flex-direction: column;
      justify-content: center;
      position: relative;


    }


    &:hover {
      filter: saturate(300%);
    }
  }
}

.collect-config-content {
  display: flex;
  flex-direction: column;

  ul,
  p,
  h1,
  h2,
  h3 {
    list-style: none;
    padding: 0px;
    margin: 0px;
  }

  .collect-config-line {
    padding: 10px 10px;
    position: relative;
    overflow: hidden;

    .collet-title {
      margin-top: 10px;
      padding: 2px 5px;
      border: 1px solid #0b4b8f;
      background-color: #0974e5;
      color: #fff;
    }

    .mask-box {
      position: absolute;
      width: 100%;
      height: 100%;
      z-index: 99;
      background-color: rgba(0, 0, 0, 0.4);
      display: flex;
      justify-content: center;
      align-items: center;
      top: 0px;
      left: 0px;

      .loading-bg {
        width: 100px;
        height: 100px;
        color: var(--bgColor2);
      }
    }


  }
}

:deep(.collect-config-table) {
  .active-line {
    background-color: #1878df !important;
  }
}
</style>