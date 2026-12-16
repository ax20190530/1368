<template>
  <el-scrollbar>
    <div class="device-compose-container">
      <div class="device-line">

        <div v-for="(item, index) in helperLogList" class="device-model"
             :class="{ 'active': selectEl == item.id }">
          <template v-if="selectEl == item.id">
            <el-scrollbar style="width:100%;">
                            <span class="device-editor-icon" style="bottom:10px">

                                <el-button class="z-btn" style="margin-right: 10px;" @click="toEditor(item)"
                                           type="primary">编辑</el-button>
                                <el-button class="z-btn" type="primary" v-if="selectEl == item.id"
                                           @click.stop="selectEl = ''">返回</el-button>

                            </span>
              <h2 style="margin-bottom:8px;font-size:18px">{{ item.title }}</h2>
              <h3 style="color:cornflowerblue">简介</h3>
              <p class="device-detail" v-html="item.details"
                 style="font-size:16px;text-align: left;height: unset">
              </p>
              <h3 style="color:cornflowerblue">内容</h3>
              <div class="device-editor-html" style="margin-top:10px;" v-html="item.content"></div>
            </el-scrollbar>
          </template>
          <template v-else>
            <el-upload v-model="uploadData" :show-file-list="false" class="upload-el" :auto-upload="true"
                       ref="collectFile" :http-request="((file) => uploadImg(item, file))">
              <el-icon class="icon-xiugai">
                <svg-icon name="xiugai"/>
              </el-icon>
            </el-upload>
            <div class="device-block">
              <p class="device-editor-icon">
                <el-link style="padding:5px 5px;" class="z-btn" @click.stop="toEditor(item)"
                         type="primary">编辑
                </el-link>
                <el-link @click.stop="delEditor(item)" style="padding:5px 5px" class="z-btn"
                         type="danger">删除
                </el-link>

              </p>
              <div class="device-host-img">
                <el-image v-if="item.res1" :zoom-rate="1.2" :max-scale="7" fit="cover"
                          :preview-src-list="[item.res1]"
                          :src="item.res1" loading="lazy"/>
                <el-text v-else>未上传图片</el-text>
              </div>

              <div @click="openEl(item)">
                <h2 style="margin-bottom:8px;font-size:18px;margin-top:40px;text-align: center;">{{ item.title }}</h2>
                <p class="device-detail" v-html="item.details" style="font-size:16px;color:#bed0e3">
                </p>
              </div>
            </div>
          </template>

        </div>
        <span class="device-model" style="display: flex;justify-content: center;align-items: center;"
              @click="addEl(item)">
                    <el-icon style="font-size: 150px;font-weight: bold;color:#01172e">
                        <svg-icon name="plus"/>
                    </el-icon>
                </span>
      </div>
    </div>
  </el-scrollbar>
</template>
<script setup>
import {computed, onMounted, reactive, ref, watch} from 'vue';
import hostimg from "@/assets/images/host.png";
import router from "@/router";
import store from '@/store';
import {deleteHelpInfoByIdApi, exportPictureApi} from '@/api/HomeViews/MaintenanceViews/SystemConfig'
import {ElMessageBox, ElMessage} from "element-plus";
import {imageFileCompression} from "@/utils/commonUtil";
import imageCompression from "browser-image-compression";

store.dispatch('getHelpInfoListByKeyWord');

let host = ref(hostimg);

//列表
let helperLogList = computed(() => store.state.systemConfig.helperLogList)

const options = {
  maxSizeMB: 0.3, // 最大图片大小 1MB
  maxWidthOrHeight: 1920, // 图片最大宽或高
  useWebWorker: true, // 使用 Web Worker 提高性能
  initialQuality: 0.8 //初始质量
};

//进入富文本编辑器
function toEditor(item) {
  store.commit('setUpdateUrl', {
    id: 0
  });
  store.commit('setUpdateData', item);
  router.push(`/home/devops/helper/editor`);
}

function addEl() {
  store.commit('setUpdateUrl', {
    id: 0
  });
  store.commit('setUpdateData', {
    title: '新建文档',
    details: '',
    content: ''
  });
  router.push(`/home/devops/helper/editor`);
}

//选择其中一个
let selectEl = ref();

function openEl(item) {
  selectEl.value = item.id;
}

//删除
function delEditor(item) {
  ElMessageBox.confirm('确认删除？', '提示', {
    confirmButtonText: '确认',
    concelButtonText: '取消'
  }).then(() => {
    deleteHelpInfoByIdApi({
      id: item.id
    }).then(res => {
      ElMessage.success('删除成功');
      store.dispatch('getHelpInfoListByKeyWord');

    }).catch(err => ElMessage.error('删除失败'));
  })
}

//修改图片
let uploadData = ref();

async function uploadImg(item, file) {
  if (item) {
    const compressedFile = await imageCompression(file.file, options)
    const cFile = new File([compressedFile], compressedFile.name, {type: compressedFile.type, lastModified: Date.now()})
    const form = new FormData();
    form.append("file", cFile);
    form.append("id", item.id);
    exportPictureApi(form).then(res => {
      store.dispatch('getHelpInfoListByKeyWord');
    }).catch(err => {
      console.log(err);
    })
  }
}

</script>

<style lang="scss" scoped>
.device-compose-container {
  flex: 1;
  display: flex;
  flex-direction: column;

  p {
    margin: 0px;
  }


  .device-line {
    width: 100%;
    position: relative;
    display: flex;
    // overflow: hidden;
    flex-wrap: wrap;
    // flex-direction: column;
    width: 100%;
    // justify-content: center;

    .device-editor-icon {
      position: absolute;
      top: 10px;
      right: 10px;
    }

    .device-editor-html {
      width: 100%;
    }

    .device-model {
      position: relative;
      width: calc(20% - 8px);
      height: 280px;
      background: #0b4b8f;
      padding: 10px;
      box-sizing: border-box;
      // cursor: pointer;
      margin-right: 8px;
      margin-bottom: 8px;
      flex-shrink: 0;
      font-size: 14px;
      cursor: pointer;
      transition: all .5s;

      .upload-el {
        position: absolute;
        top: 110px;
        left: calc(50% - 5px);
        z-index: 99;

        // color: var(--bgColor3);
        .icon-xiugai {
          font-size: 16px;
        }
      }

      .device-block {
        width: 100%;
        height: 100%;
        display: flex;
        flex-direction: column;
        align-items: center;
      }

      .device-editor-icon {
        display: none;
      }

      &:hover {
        .device-editor-icon {
          display: block;
        }
      }

      &.active {
        position: absolute;
        width: 100%;
        height: 100%;
        z-index: 103;
      }
    }

    .device-host-img {
      width: 100px;
      height: 100px;
      overflow: hidden;
      display: flex;
      align-items: center;
      justify-content: center;
      position: relative;


      .device-host-link {
        display: none;
        float: left;
      }

      img {

        width: 100px;
      }

      &:hover {

        .device-host-link {
          display: block;
        }
      }
    }

    .device-detail {
      // position: relative;
      font-size: 16px;
      height: 110px;
      overflow: hidden;
      width: 100%;
      text-align: center;

      a {
        // position: absolute;
        // bottom: 0px;
        // right: 0px;
        // margin: 0px 8px;
        cursor: pointer;
        color: #1a73e8;
        background-color: rgba(1, 91, 141, 0.7);
      }
    }

  }
}
</style>