<template>
  <div class="device-model-container">
    <div class="device-model-line" v-for="(item, index) in modelList" :key="index"
         :class="{ 'active': selectMode === index }">
      <div class="z-flex-spacebetween">
        <h2>{{ item.title }}</h2>
        <span>
                    <el-link type="primary" @click.stop="toEditor(item)">编辑</el-link>
                    <el-link type="danger" @click.stop="delEditor(item)" style="margin-left:10px;">删除</el-link>
                </span>
      </div>
      <div class="monitor-center-content" ref="contentRef">
        <el-scrollbar v-if="selectMode === index">
          <h3 class="center-content-title">
            <p>简介</p>
          </h3>
          <p class="center-content-detail">
            <span v-html="item.details"></span>

          </p>
          <template v-if="selectMode === index">
            <h3 class="center-content-title">
              <p>内容</p>
            </h3>
            <p class="center-content-detail" style="padding-bottom:100px">
              <span v-html="item.content"></span>
            </p>
          </template>
        </el-scrollbar>

        <template v-else>
          <h3 class="center-content-title">
            <p>简介</p>
          </h3>
          <p class="center-content-detail">
            <span v-html="item.details"></span>
          </p>
          <template v-if="selectMode === index">
            <h3 class="center-content-title">
              <p>内容</p>
            </h3>
            <p class="center-content-detail">
              <span v-html="item.content"></span>
            </p>
          </template>
        </template>


      </div>
      <div class="monitor-center-svg" v-show="selectMode === index || selectMode === false">
        <el-image style="width:100%" :hide-on-click-modal="true" :src="item.img" :zoom-rate="1.2" :max-scale="7"
                  :min-scale="0.2" :initial-index="0" :preview-src-list="item.imgList" fit="cover"/>
        <!-- <img style="width: 100%;" src="@/assets/images/workmode.png" /> -->
      </div>
      <el-link class="more-info" type="primary" @click="setMode(index)">{{
          selectMode === index ? '收起' : '更多'
        }}
      </el-link>
    </div>
  </div>
</template>
<script setup>
import {computed, ref} from 'vue';
import store from '@/store';
import router from "@/router";
import {deleteHelpInfoByIdApi} from '@/api/HomeViews/MaintenanceViews/SystemConfig'
import {ElMessageBox, ElMessage} from "element-plus";

store.dispatch('getModelList');
//列表
let modelList = computed(() => store.state.systemConfig.modelList);
let rotate = computed(() => function (item, rotate) {
  return rotate ? `translate(${item.x + item.width / 2},${item.y + item.height / 2}) rotate(${rotate}) translate(-${item.x + item.width / 2},-${item.y + item.height / 2})` : ''
})


let selectMode = ref(false);

//进入富文本编辑器
function toEditor(item) {
  store.commit('setUpdateUrl', {
    id: 1
  });
  store.commit('setUpdateData', item);
  router.push(`/home/devops/helper/editor`);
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
      store.dispatch('getModelList');

    }).catch(err => ElMessage.error('删除失败'));
  })
}


let contentRef = ref();

function setMode(index) {
  if (selectMode.value === index) {
    selectMode.value = false;
  } else {
    selectMode.value = index;
  }
}


</script>

<style lang="scss" scoped>
@import url('@/assets/css/vars.css');

ul,
p,
h2,
h3 {
  list-style: none;
  padding: 0px;
  margin: 0px;
}

.device-model-container {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
  font-size: 14px;
  position: relative;

  .device-model-line {
    width: 100%;
    height: 100%;
    // height: 300px;
    background-color: var(--bgColor1);
    margin-bottom: 10px;
    padding: 10px;
    box-sizing: border-box;
    position: relative;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    // flex: 1;
    transition: all 1s;

    .more-info {
      position: absolute;
      bottom: 12px;
      right: 365px;
    }

    &.active {
      position: absolute;
      width: 100%;
      height: 100%;
      left: 0px;
      top: 0px;
      z-index: 99;


    }

    .monitor-center-content {
      width: calc(100% - 343px);
      margin-right: 10px;
      display: flex;
      flex-direction: column;
      color: lavender;
      height: 100%;
      margin-top: 10px;
      padding: 20px 0px;


      // height: calc(100% - 100px);
      // height: 300px;
      .center-content-title {
        display: flex;
        justify-content: center;

        p {
          padding: 0px 20px;
          border-right: 2px solid #0b4b8f;
          border-left: 2px solid #0b4b8f;
          background: radial-gradient(#0b4b8f, transparent);
        }
      }

      .center-content-detail {
        padding: 0px 10px;
        margin-top: 10px;
        color: #fff;
        font-size: 16px;
        line-height: 24px;
        cursor: pointer;
        transition: all 0.3s;
        padding: 0px 10px;
        margin-bottom: 10px;

        &:hover {
        }
      }
    }

    .monitor-center-svg {
      height: calc(100% - 50px);
      z-index: 99;
      width: 343px;
      position: absolute;
      top: 40px;
      right: 10px;
    }
  }
}
</style>