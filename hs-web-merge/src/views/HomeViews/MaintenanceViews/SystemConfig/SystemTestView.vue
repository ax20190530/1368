<template>
  <div class="system-config-view">
    <div class="system-config-bottom">
      <DivTitle :titleName="'信号发射调试'"/>
      <div class="singal-test-content">
        <el-tabs type="border-card" class="z-el-tabs" style="height:100%">
          <el-tab-pane :label="'单规格信号模仿'">
            <div class="singal-test">
              <div class="singal-test-form">
                <div class="singal-test-form-mask" v-if="sendSingalState.status">

                </div>
                <div class="singal-test-line">
                  <span class="singal-test-label">
                    <el-icon style="font-size:12px;" class="sanjiao">
                      <svg-icon name="sanjiao"/>
                    </el-icon>
                    载荷类型：
                  </span>
                  <span class="singal-test-value">
                    <el-radio-group v-model="singalTestForm.load" @change="getEFC" style="margin-right:40px;">
                      <el-radio class="z-radio" value="0">前向</el-radio>
                      <el-radio class="z-radio" value="1">返向</el-radio>
                    </el-radio-group>
                    <br/>
                    <el-select style="margin-top:12px" v-model="singalTestForm.loadValue" @change="getEFC()">
                      <el-option v-for="(item, index) in loadValueList" :key="item.label" :label="item.label"
                                 :value="item.value"> </el-option>
                    </el-select>
                    <el-radio-group
                        v-if="singalTestForm.load == 1 && checkLoadValue?.bearName != 'R80T05Q' && checkLoadValue?.bearName != 'R80T1Q'"
                        v-model="singalTestForm.sbbFlag" style="margin-right:40px;margin-top:18px">
                      <el-radio class="z-radio" value="0">LBB/FBB</el-radio>
                      <el-radio class="z-radio" value="1">SBB</el-radio>
                    </el-radio-group>
                  </span>
                </div>


                <div class="singal-test-line">
                  <span class="singal-test-label">
                    <el-icon style="font-size:12px;" class="sanjiao">
                      <svg-icon name="sanjiao"/>
                    </el-icon>
                    频率：
                  </span>
                  <span class="singal-test-value">
                    <el-input v-model="singalTestForm.channel" style="width: 120px"/><span
                      style="margin-left:8px">Hz</span>
                  </span>
                </div>
                <div class="singal-test-line">
                  <span class="singal-test-label">
                    <el-icon style="font-size:12px;" class="sanjiao">
                      <svg-icon name="sanjiao"/>
                    </el-icon>
                    发送数据：
                  </span>
                  <span class="singal-test-value z-flex">
                    <!-- {{ fileListByBearType }} -->

                    <ul class="singal-test-bearlist">
                      <li v-for="item in fileListByBearType" @click="initOutput(item)"
                          :class="{ 'active': singalTestForm.fileList == item.id }">
                        <span style="margin-right:10px">{{ item.name }}</span>
                        <el-popconfirm title="确认删除数据？" confirm-button-text="确认" cancel-button-text="取消"
                                       @confirm="removeBear(item)">
                          <template #reference>
                            <span>
                              <el-icon style="font-size:12px;font-weight: 100;">
                                <svg-icon name="cuohao"/>
                              </el-icon>
                            </span>
                          </template>
                        </el-popconfirm>
                      </li>
                    </ul>
                    <el-upload class="bear-upload-file" :limit="1" v-model="singalTestForm.sendFile"
                               :show-file-list="false" :auto-upload="true" ref="bearFile"
                               :http-request="uploadFileForBearType">
                      <p type="primary" style="white-space: pre;margin-bottom: 5px">上传文件</p>
                    </el-upload>
                    <!-- <el-select v-model="singalTestForm.fileList" @change="initOutput" ref="selectRef" v-clicikOutSide>
                      <el-option v-for="(item, index) in fileListByBearType" :key="index" :label="item.name"
                        :value="item.id">
                        <div class="z-flex-spacebetween">
                          <span>{{ item.name }}</span>

                          <span @click.stop="removeBear(item)">444</span>

                        </div>
                      </el-option>
                    </el-select> -->


                  </span>
                </div>
                <p>
                  <!-- <el-button type="primary" style="margin-right:10px"
                      @click="sendSingal">发送一次</el-button> -->
                  <el-button v-show="!sendSingalState.status" @click="sendSingal" type="primary">循环发送</el-button>
                </p>
                <p style="z-index:100;margin-top:10px;">
                  <el-button v-show="sendSingalState.status" @click="clearSendSingal" type="info">停止发送
                  </el-button>
                </p>
                <div class="loader-radar" v-show="sendSingalState.status" style="width:150px;height:150px;margin:20px">
                </div>
              </div>
              <div class="singal-test-output">
                <div class="test-head z-flex-spacebetween">
                  <p>输出</p>
                  <el-link @click="clearLog">清空日志</el-link>
                </div>
                <div class="test-output">
                  <el-scrollbar ref="outputRef">
                    <div ref="outputBox">
                      <p v-for="(item, index) in testOutputList.list" :key="index">
                        <span v-if="Array.isArray(item)">
                          <template v-for="text in item">
                            <template v-if="text.FECDataContent">
                              <p>FECDataContent===>{{ text.FECDataContent }}</p>
                              <p>UW===>{{ text.UWType }}</p>
                            </template>
                            <template v-else>
                              <p>
                                {{ text }}
                              </p>
                            </template>
                          </template>
                        </span>
                        <span v-else>{{ item }}</span>
                      </p>
                    </div>
                  </el-scrollbar>
                </div>
              </div>
            </div>
          </el-tab-pane>
          <!-- <el-tab-pane :label="'单信令仿制'">
            <div class="signal-mask">
              <div class="building-text">
                <h1 style="margin-right:12px;">待构建</h1>
                <el-icon class="building-icon">
                  <svg-icon name="building" />
                </el-icon>
                <h2>...</h2>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane :label="'Ⅲ型发射终止信令'">
            <div class="signal-mask">
              <div class="building-text">
                <h1 style="margin-right:12px;">待构建</h1>
                <el-icon class="building-icon">
                  <svg-icon name="building" />
                </el-icon>
                <h2>...</h2>
              </div>
            </div>
          </el-tab-pane> -->
        </el-tabs>
      </div>
    </div>
  </div>
</template>
<script setup>
import {reactive, ref, computed, onUnmounted, onMounted, watch, nextTick} from "vue";
import DivTitle from "@/components/DivTitle.vue";
import {useStore} from "vuex";
import {genFileId} from 'element-plus';
import {
  startSendDataByBearTypeApi,
  startCollectDataApi,
  stopSendDataByBearTypeApi,
  uploadFileForBearTypeApi,
  updateBasicConfigApi,
  stopCollectDataApi,
  clearSendDataByBearTypeLogApi,
  deleteBearTypeFileByIdApi
} from '@/api/HomeViews/MaintenanceViews/SystemConfig';
import {deepClone} from "@/utils/commonUtil";
import {ElMessage} from "element-plus";

const store = useStore();

//********************************信号发射调试*********************************/

let VClicikOutSide = {
  mounted: (el) => {
    console.log(el);

    return el;
  }
}


async function getBearStatus() {
  //查询所载荷信息
  await store.dispatch('getBearTypeList');

  await store.dispatch('getSendDataByBearTypeStatus');
  //查询FEC数据
  let taskStatus = store.state.systemConfig.bearTypeStatus
  if (taskStatus.status == 1) {
    singalTestForm.loadValue = store.state.systemConfig.bearTypeStatus.bearTypeId;
    singalTestForm.channel = store.state.systemConfig.bearTypeStatus.freq;
    singalTestForm.load = String(store.state.systemConfig.bearTypeStatus.direction);
    await store.dispatch('getFileListByBearType', {
      bearType: store.state.systemConfig.bearTypeStatus.bearTypeId
    });
  } else {
    if (store.state.systemConfig.bearForward.length) {
      await store.dispatch('getFileListByBearType', {
        bearType: store.state.systemConfig.bearForward[0].bearId
      });
    }
  }
}

getBearStatus();
//查询发射状态

// setInterval(function () {
//   testOutputList.list.push('11111111111');
// }, 500)


//发射所需上传组件
let bearFile = ref();

//输出内容
let testOutputList = reactive({
  list: []
})

//单规格信号模拟表单
let singalTestForm = reactive({
  load: '0',
  sbbFlag: '0',
  loadValue: '',
  sendFile: '',
  channel: 1542000000,
  fileList: '',
  timer: null,
  logIndex: 0
})
let loadValueList = computed(function () {
  let list = singalTestForm.load == '0' ? store.state.systemConfig.bearForward : store.state.systemConfig.bearReverse;
  singalTestForm.loadValue = list.length > 0 ? list[0].bearId : '';
  return list
})

let sendSingalState = computed(function () {
  return store.state.systemConfig.bearTypeStatus;
})

watch(() => sendSingalState.value?.status, (value) => {
  if (value) createSingalTestFormTimer()
  else clearSingalTestFormTimer()
}, {deep: false})


//efc数据
let fileListByBearType = computed(function () {
  let list = store.state.systemConfig.fileListByBearType
  if (list.length) {
    let item = list[0];
    testOutputList.list.push(item.data)
    singalTestForm.fileList = item.id;
  } else {
    singalTestForm.fileList = '';
  }
  return store.state.systemConfig.fileListByBearType;
})

//input 查询efc
let checkLoadValue = {}

function getEFC(type) {
  checkLoadValue = {};
  let loadValue = loadValueList.value.filter(v => v.value == singalTestForm.loadValue);
  if (loadValue.length) {
    checkLoadValue = loadValue[0];
  }
  if (type === '0') singalTestForm.channel = 1542000000
  if (type === '1') singalTestForm.channel = 1643500000
  store.dispatch('getFileListByBearType', {
    bearType: singalTestForm.loadValue
  });
}

//将efc数据输出
function initOutput(item) {
  if (!fileListByBearType.value.length) {
    return;
  }
  singalTestForm.fileList = item.id
  testOutputList.list.push(item.data)
}

//清空日志
function clearLog() {
  testOutputList.list = [];
  clearSendDataByBearTypeLogApi().then(res => {
  }).catch(err => {
    console.log(err);
  });
}

//删除bear
function removeBear(item) {
  deleteBearTypeFileByIdApi({
    FECDataId: item.id,
  }).then(res => {

    store.dispatch('getFileListByBearType', {
      bearType: singalTestForm.loadValue
    });
  }).catch(err => console.log(err))
}

//上传FEC数据
let uploadState = ref('');

function uploadFileForBearType({file}) {
  let form = new FormData();
  form.append("bearTypeId", singalTestForm.loadValue)
  form.append("file", file)
  uploadState.value = '开始上传...';
  testOutputList.list.push(uploadState.value);
  uploadFileForBearTypeApi(form).then(res => {
    if (res.code == 200) {
      //解决只能上传一次的问题
      bearFile.value.clearFiles();
      store.dispatch('getFileListByBearType', {
        bearType: singalTestForm.loadValue
      });
      testOutputList.list.push('上传完成');
    } else {
      testOutputList.list.push('上传失败');
    }

  }).catch(err => {
    testOutputList.list.push('上传失败');
  });
}


//监听控制滚动条
let outputRef = ref();
let outputBox = ref();
watch(() => testOutputList.list, (val) => {
  nextTick(() => {
    outputRef.value.wrapRef.scrollTop = outputBox.value.scrollHeight;
  })
}, {
  deep: true
})


function sendSingal() {
  if (!fileListByBearType.value.length) {
    ElMessage.error("发送数据不能为空");
    return;
  }
  ;

  let obj = {
    direction: Number(singalTestForm.load),
    bearType: singalTestForm.loadValue,
    FECDataList: fileListByBearType.value.find(v => v.id === singalTestForm.fileList)?.data || [],
    freq: singalTestForm.channel,
    startSendData: 1
  }

  let singalTestLabel = loadValueList.value.filter(v => v.bearId === singalTestForm.loadValue);

  //如果返向载荷类型为R80T1Q R80T05Q时不选中 LBB/FBB SBB
  if (singalTestForm.load == "1" && singalTestLabel[0].bearName != 'R80T1Q' && singalTestLabel[0].bearName != 'R80T05Q') {
    obj.sbbFlag = Number(singalTestForm.sbbFlag);
  }

  testOutputList.list.push('开启循环发送...');
  startSendDataByBearTypeApi(obj).then(res => {
    store.dispatch('getSendDataByBearTypeStatus');
  }).catch(err => {
    console.log(err);
    testOutputList.list.push('开启循环失败')
  });
}

//停止循环
function clearSendSingal() {
  // stopSendDataByBearTypeApi({}).then(res => {
  //     store.dispatch('getSendDataByBearTypeStatus');
  //     console.log(res)
  // }).catch(err => console.log(err));

  stopSendDataByBearTypeApi().then(res => {
    testOutputList.list.push('停止循环发送...')
    store.dispatch('getSendDataByBearTypeStatus');
  }).catch(err => testOutputList.list.push('停止失败'))


}

const createSingalTestFormTimer = () => {
  singalTestForm.timer = setInterval(async () => {
    await store.dispatch('getSendDataByBearTypeStatus');
    let sendLogList = sendSingalState.value?.sendLog || [];
    if (sendLogList.length) {
      let last = testOutputList.list[testOutputList.list.length - 1];
      if (last.length && Array.isArray(last) && !last[0].FECDataContent) {
        testOutputList.list.splice(testOutputList.list.length - 1, 1);
      }
      testOutputList.list.push(sendLogList);
    }
  }, 2000)
}

const clearSingalTestFormTimer = () => {
  clearInterval(singalTestForm.timer)
  singalTestForm.timer = null
  singalTestForm.logIndex = 0
}

onUnmounted(() => {
  clearSingalTestFormTimer()
})

</script>

<style lang="scss">
.system-config-view {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
  flex: 1;
  font-size: 18px;

  .el-button {
    height: 30px;
    border-radius: 0px;
  }

  .el-input {
    .el-input__wrapper {
      border-radius: 0px;
      border: 0px;
      box-shadow: none;
      background-color: #0a243e;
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

  h1,
  p {
    margin: 0px;
  }


  .system-config-bottom {
    flex: 1;
    background: #01172e;
    display: flex;
    flex-direction: column;

    // border: 1px solid #00F7FF;
    .singal-test-content {
      flex: 1;
      display: flex;
      padding: 20px;

      .singal-test {
        display: flex;
        height: 100%;

        .singal-test-form {
          display: flex;
          flex-direction: column;
          font-size: 16px;
          position: relative;
          width: 420px;

          .singal-test-form-mask {
            background-color: rgba(0, 0, 0, 0.5);
            width: 100%;
            height: 100%;
            position: absolute;
            z-index: 99;
          }

          .singal-test-line {
            display: flex;
            margin-bottom: 20px;

            .singal-test-label {
              width: 120px;
              line-height: 32px;
            }

            .singal-test-value {
              flex: 1;
              flex-direction: column;

              .singal-test-bearlist {
                display: flex;
                flex-wrap: wrap;

                li {
                  padding: 7px 5px;
                  margin-right: 5px;
                  margin-bottom: 5px;
                  background-color: #0a243e;
                  cursor: pointer;

                  &.active {
                    background-color: #0066d3;
                  }
                }
              }

              .bear-upload-file {
                display: flex;
                margin-top: 5px;

                .el-upload-list--text {
                  width: 116px;

                  .el-upload-list__item {
                    margin-bottom: 0px;
                    line-height: 33px;
                  }
                }

                .el-upload-list__item-name {
                  color: #fff;

                  .el-icon {
                    color: #fff;
                  }

                  &:hover {
                    color: chocolate;

                    .el-icon {
                      color: chocolate;
                    }

                  }
                }
              }
            }
          }
        }

        .singal-test-output {
          margin-left: 20px;
          background-color: #000;
          border: 1px solid #0a243e;
          display: flex;
          flex-direction: column;
          width: calc(100% - 400px);
          height: 500px;

          .test-head {
            height: 30px;
            background-color: #0a243e;
            font-size: 14px;
            font-weight: bold;
            line-height: 30px;
            padding: 0px 10px;
          }

          .test-output {
            padding: 5px;
            flex: 1;
            height: calc(100% - 40px);

            p {
              margin-bottom: 5px;
              font-size: 14px;
              color: #0bef0b;
              word-break: break-all;

            }
          }
        }
      }


      .el-tabs {
        width: 100%;
        background-color: #0b4b8f;
        border: 0px;
        display: flex;

        .el-tabs__header {
          background-color: #0a243e;
          border: 0px;
        }

        .el-tabs__content {
          flex: 1;

          .el-tab-pane {
            height: 100%;
          }
        }


        .el-tabs__nav-scroll {
          .el-tabs__item {
            color: #fff;

            &.is-active {
              background-color: #0b4b8f;
              color: #fff;
              border: 0px;
            }
          }
        }
      }

    }
  }
}
</style>