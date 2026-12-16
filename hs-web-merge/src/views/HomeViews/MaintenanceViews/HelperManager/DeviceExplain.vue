<template>
  <div class="device-explain-head">
    <input class="explain-head-input" placeholder="请输入查询内容" v-model="searchText" @input="getSearchList"/>
    <ul class="explain-head-list">
      <template v-if="menuShow">
        <li v-for="item in searchList.list" @click="selectM(item)">
          <p class="z-flex">
            <h3>{{ item.title }}</h3><span style="margin-left:10px;background-color: blue;">内容匹配：（{{
              item.contentNum
            }}）</span></p>
          <p v-html="item.detailsText"></p>
        </li>
      </template>
    </ul>
  </div>
  <div class="device-explain">
    <ul class="device-explain-menu">
      <p class="explain-menu-title">
        <h2>列表</h2>
        <el-link type="primary" @click="addEl(item)">添加</el-link>
      </p>
      <div style="flex:1">
        <li class="explain-menu-tab" v-for="item in ExlainList.list"
            :class="{ 'active': selectMenu.id == item.id }" @click="selectMenu = item">
          <span>{{ item.title }}</span>
          <span>
                        <el-icon @click.stop="toEditor(item)">
                            <svg-icon name="edit"/>
                        </el-icon>
                        <el-icon @click.stop="delEditor(item)" style=" font-size:22px;float: right;margin-top: -3px;">
                            <svg-icon name="shanchu"/>
                        </el-icon>
                    </span>
        </li>
      </div>
      <el-pagination class="z-pagination" layout="prev, pager, next" :total="ExlainList.nav.total" small/>
    </ul>
    <div class="devie-explain-content">
      <h3 style="margin-bottom:10px">简介:</h3>
      <div style="margin-bottom:10px;padding:0px 10px;" v-html="selectMenu.details"></div>
      <h3>内容:</h3>
      <div style="padding:0px 10px;" v-html="selectMenu.content"></div>
    </div>
  </div>
</template>
<script setup>
import {computed, reactive, ref,} from 'vue';
import store from '@/store';
import {deleteHelpInfoByIdApi, getHelpInfoListByKeyWordApi} from '@/api/HomeViews/MaintenanceViews/SystemConfig'
import {ElMessageBox, ElMessage} from "element-plus";
import router from "@/router";


store.dispatch('getHelpExlainListByKeyWord', {
  ...store.state.systemConfig.ExlainList.nav, ...{
    infoType: 2
  }
});
let ExlainList = computed(() => store.state.systemConfig.ExlainList);

//搜索的内容
let searchText = ref();
let searchList = reactive({
  list: []
})

function getSearchList() {
  if (!searchText.value) {
    searchList.list = [];
    return;
  }
  getHelpInfoListByKeyWordApi({
    infoType: 2,
    keyWord: searchText.value,
    pageNum: 1,
    pageSize: 10000
  }).then(res => {
    if (res.data) {
      menuShow.value = true;
      searchList.list = res.data.records.map(item => {
        item.detailsText = `<div>${item.details.replaceAll(searchText.value, `<span style="background-color:blue">${searchText.value}</span>`)}</div>`;
        let reg = new RegExp(searchText.value, 'g');
        item.contentNum = (item.content.match(reg) || []).length;
        return item;
      });
    }
  }).catch(err => console.log(err));
}

//选择的menu
let selectMenu = ref({});
let menuShow = ref(false);

function selectM(item) {
  selectMenu.value = item;
  menuShow.value = false;
}

//添加
function addEl() {
  store.commit('setUpdateUrl', {
    id: 2
  });
  store.commit('setUpdateData', {
    title: '新建文档',
    details: '',
    content: ''
  });
  router.push(`/home/devops/helper/editor`);
}

//编辑
function toEditor(item) {
  store.commit('setUpdateUrl', {
    id: 2
  });
  store.commit('setUpdateData', item);
  router.push(`/home/devops/helper/editor`);
}

//删除
function delEditor(item) {
  ElMessageBox.confirm('确认删除？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消'
  }).then(() => {
    deleteHelpInfoByIdApi({
      id: item.id,
      infoType: 2
    }).then(res => {
      ElMessage.success('删除成功');
      store.dispatch('getHelpExlainListByKeyWord', {
        infoType: 2,
        pageNum: 1,
        pageSize: 20
      })
      if (selectMenu.value.id == item.id) {
        selectMenu.value = {}
      }

    }).catch(err => ElMessage.error('删除失败'));
  })
}


</script>

<style lang="scss" scoped>
ul,
p,
h2,
h3 {
  list-style: none;
  padding: 0px;
  margin: 0px;
}

.device-explain-head {
  width: 100%;
  height: 30px;
  margin-bottom: 10px;
  position: relative;

  .explain-head-input {
    width: 100%;
    height: 28px;
    background-color: #132D44;
    border: 1px solid #0b4b8f;
    color: #fff;

    &::placeholder {
      color: #fff;
      padding-left: 10px;
    }
  }

  .explain-head-list {
    position: absolute;
    top: 30px;
    left: 0px;
    width: 100%;
    z-index: 22;

    li {
      list-style: none;
      background-color: #0a243e;
      color: #fff;
      padding: 8px 8px;
      font-size: 14px;
      border: 1px solid #0b4b8f;
      margin-top: -1px;
      cursor: pointer;

      &:hover {
        background-color: #0b4b8f;
      }
    }
  }
}

.device-explain {
  height: calc(100% - 50px);
  width: 100%;
  display: flex;
  font-size: 16px;


  .device-explain-menu {
    width: 300px;
    height: 100%;
    background-color: #132D44;
    display: flex;
    flex-direction: column;

    .explain-menu-title {
      display: flex;
      justify-content: space-between;
      padding: 7px 10px;
      border-left: 5px solid #0b4b8f;
      background-color: #132D44
    }

    .explain-menu-tab {
      display: flex;
      justify-content: space-between;
      padding: 7px 10px;
      border-left: 5px solid #0b4b8f;
      background-color: #0a243e;
      border-bottom: 2px solid #132D44;
      cursor: pointer;
      transition: all .3s;

      &:hover {
        margin-left: 20px;
      }

      &.active {
        background-color: #0b4b8f;
        margin-left: 20px;
      }
    }
  }

  .devie-explain-content {
    flex: 1;
    padding: 10px;
    background-color: #132D44;
    margin-left: 10px;
  }
}
</style>