<template>
  <el-dialog width="1250" destroy-on-close draggable v-model="props.visible"
             :title="`${form.data.id ? '编辑' : '创建'}目标`" @close="emits('close')">
    <el-form :model="form.data" label-position="left" ref="formRef" :rules="rulesCreateTarget">
      <el-form-item label="名称" label-width="120" required prop="name">
        <el-input v-model="form.data.name" placeholder="请输入目标名称"/>
      </el-form-item>
      <el-form-item label="严控等级" label-width="120" required prop="importantLevel">
        <el-select class="form-select" v-model="form.data.importantLevel" placeholder="请选择严控等级"
                   style="width: 100%;">
          <el-option v-for="item in controlGradle.options" :value="item.value" :label="item.label"
                     :key="item"/>
        </el-select>
      </el-form-item>
      <el-form-item label="国家" label-width="120" prop="country">
        <el-input v-model="form.data.country" placeholder="请输入目标所属国家"/>
      </el-form-item>
      <el-form-item label="描述" label-width="120" prop="description">
        <el-input v-model="form.data.description" placeholder="请输入目标描述"/>
      </el-form-item>
      <el-form-item label="关联目标" label-width="120" prop="target">
        <div class="add-target-manager">
          <div class="target-manager-results">
            <div style="width: 50%;">
              <el-input class="target-manager-input" @input="filterImsiTarget" placeholder="请输入IMSI查询推荐内容"
                        style="margin-top:-1px" v-model="searchTargetImsiKey"/>
              <p style="width: 100%;margin: 0px;font-size:18px;font-weight: bold;height: 24px;line-height: 24px;color:#fff">
                IMSI推荐：</p>
              <el-scrollbar height="200">
                <div class="target-manager-result">
                <span v-for="(item, index) in targetImsiResult.list" @click="addImsi(item)"
                      :class="[item.type, form.data.imsiList.indexOf(item.value) > -1 && 'active']"
                      :index="index">{{ item.value }}</span>
                </div>
              </el-scrollbar>
            </div>
            <div style="width: 50%;">
              <el-input class="target-manager-input" @input="filterImeiTarget" placeholder="请输入IMEI查询推荐内容"
                        style="margin-top:-1px" v-model="searchTargetImeiKey"/>
              <p style="width: 100%;margin: 0px;font-size:18px;font-weight: bold;height: 24px;line-height: 24px;color:#fff">
                IMEI推荐：</p>
              <el-scrollbar height="200">
                <div class="target-manager-result">
                <span v-for="(item, index) in targetImeiResult.list" @click="addImei(item)"
                      :class="[item.type, form.data.imeiList.indexOf(item.value) > -1 && 'active']"
                      :index="index">{{ item.value }}</span>
                </div>
              </el-scrollbar>
            </div>
          </div>
          <div class="target-manager-list">
            <div class="target-manager-line" style="margin-right:10px;">
              <h2>已选择</h2>
              <div class="target-manager-block">
                                <span class="imsi" v-for="(item, index) in form.data.imsiList" :key="index">
                                    {{ item }}
                                    <el-icon class="icon-close" @click="form.data.imsiList.splice(index, 1)">
                                        <svg-icon name="close"/>
                                    </el-icon>
                                </span>

              </div>
            </div>
            <div class="target-manager-line">
              <h2>已选择</h2>
              <div class="target-manager-block">
                                <span class="imei" v-for="(item, index) in form.data.imeiList" :key="index">
                                    {{ item }}
                                    <el-icon class="icon-close" @click="form.data.imeiList.splice(index, 1)">
                                        <svg-icon name="close"/>
                                    </el-icon>
                                </span>
              </div>
            </div>
          </div>
        </div>

      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="emits('close')">取消</el-button>
      <el-button type="primary" @click="createTarget(formRef)">保存</el-button>
    </template>
  </el-dialog>
</template>
<script setup>
import {computed, onMounted, onUnmounted, reactive, ref} from "vue";
import {ElMessage} from "element-plus";
import {
  getIMSITargetApi,
  getIMEITargetApi,
  createTargetManagerApi
} from '@/api/HomeViews/SituationalViews/SituationalViews1.js'
import {debounce} from '@/utils/commonUtil.js'

let userDetail = computed(() => store.state.userDetail);
const emits = defineEmits(['tableReload', 'close'])
import {rulesCreateTarget} from "@/utils/formRuleUtil.js"

import {useStore} from "vuex";

const store = useStore();

const props = defineProps({
  visible: Boolean,
  updateRow: Object
})

let formRef = ref();

let form = reactive({
  data: props.updateRow.data.id ? JSON.parse(JSON.stringify(props.updateRow.data)) : {
    description: "",
    imeiList: [],
    imsiList: [],
    name: "",
    country: "",
    importantLevel: 1
  }
})

//严控等级
const controlGradle = reactive({
  options: [
    {
      label: '一般',
      value: 1
    },
    {
      label: '重要',
      value: 2
    },
    {
      label: '白名单',
      value: -1
    }
  ]
})


function getIMSI() {
  return new Promise(function (resolve, reject) {
    getIMSITargetApi().then(res => {
      resolve(res.data.map(v => {
        return {
          type: 'imsi',
          value: v
        }
      }) || []);
    }).catch(err => {
      console.log(err);
      reject(res);
    })
  })
}

function getIMEI() {
  return new Promise(function (resolve, reject) {
    getIMEITargetApi().then(res => {
      resolve(res.data.map(v => {
        return {
          type: 'imei',
          value: v
        }
      }) || []);
    }).catch(err => {
      console.log(err);
      reject(res);
    })
  })
}

//查询imsi imei的列表
let searchTargetImsiKey = ref('');
let searchTargetImeiKey = ref('');
let imsi = [];
let imei = [];

async function getTargetList() {
  imsi = await getIMSI();
  imei = await getIMEI();
  filterImsi()
  filterImei()
}

//根据条件过滤imsi imei
let targetImsiResult = reactive({
  list: []
})
let targetImeiResult = reactive({
  list: []
})

//添加imsi imei到form
function addImsi(item) {
  let index = form.data.imsiList.findIndex(v => v == item.value);
  if (index > -1) {
    form.data.imsiList.splice(index, 1);
  } else {
    form.data.imsiList.push(item.value);
  }
}

function addImei(item) {
  let index = form.data.imeiList.findIndex(v => v == item.value);
  if (index > -1) {
    form.data.imeiList.splice(index, 1);
  } else {
    form.data.imeiList.push(item.value);
  }
}


let dbImsiUpdate = debounce(filterImsi, 500);
let dbImeiUpdate = debounce(filterImei, 500);

function filterImsiTarget() {
  dbImsiUpdate()
}

function filterImeiTarget() {
  dbImeiUpdate()
}

function filterImsi() {
  let is = imsi.filter(v => String(v.value).indexOf(searchTargetImsiKey.value) > -1) || [];
  if (!is.find(item => item.value === searchTargetImsiKey.value)) is.push({type: 'imsi', value: searchTargetImsiKey})
  targetImsiResult.list = is
}

function filterImei() {
  let ie = imei.filter(v => String(v.value).indexOf(searchTargetImeiKey.value) > -1) || [];
  if (!ie.find(item => item.value === searchTargetImeiKey.value)) ie.push({type: 'imei', value: searchTargetImeiKey})
  targetImeiResult.list = ie
}

//保存目标
function createTarget(formRef) {
  formRef.validate((valid) => {
    if (valid) {
      let data = {
        ...form.data,
        createUserId: userDetail.value.userId,
      }
      createTargetManagerApi(data).then(res => {
        ElMessage.success(`${form.data.id ? '编辑' : '创建'}目标成功`)
        emits('tableReload')
        emits('close')
      }).catch(err => {
        ElMessage.error("添加目标失败")
      })
    }
  })
}

const keyDown = (e) => {
  if ((e.key === 'Enter' || e.keyCode === 13) && props.visible === true) createTarget(formRef.value)
}

onMounted(() => {
  window.addEventListener("keydown", keyDown)
})

onUnmounted(() => {
  window.removeEventListener("keydown", keyDown)
})

onMounted(() => {
  getTargetList();
})

</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');

.add-target-manager {
  background-color: var(--bgColor1);
  border: 1px solid var(--borderBgColor);
  width: 100%;
  min-height: 300px;
  display: flex;
  flex-direction: column;

  :deep(.target-manager-input) {
    background-color: var(--bgColor3);

    .el-input__wrapper {
      border-radius: 0px;
    }
  }

  .target-manager-results {
    display: flex;

    .target-manager-result {
      display: flex;
      padding: 0px 10px 10px 10px;
      max-height: 300px;
      display: flex;
      flex-wrap: wrap;
      color: #41dce1;

      span {
        margin-right: 5px;
        margin-bottom: 5px;
        line-height: 16px;
        cursor: pointer;


        // &.imsi {
        //     background-color: #0063c3;
        // }

        // &.imei {
        //     background-color: #0f930f;
        // }

        &.active {
          color: goldenrod;
        }
      }
    }

  }

  .target-manager-list {
    display: flex;
    flex: 1;
    padding: 10px;

    .target-manager-line {
      display: flex;
      flex-direction: column;
      flex: 1;

      h2 {
        background-color: var(--bgColor2);
        width: 100%;
        margin: 0px;
        box-sizing: border-box;
        padding-left: 10px;
      }

      .target-manager-block {
        flex: 1;
        border: 1px solid var(--borderBgColor);
        padding: 10px;
        display: flex;
        flex-wrap: wrap;
        cursor: pointer;

        span {
          line-height: 16px;
          height: 16px;
          margin-right: 5px;
          margin-bottom: 5px;
          color: #41dce1;

          .icon-close {
            padding-top: 1px;
            float: right;
            margin-left: 3px;

            &:hover {
              background-color: #f00;
            }
          }

          // &.imsi {
          //     background-color: #0063c3;
          // }

          // &.imei {
          //     background-color: #0f930f;
          // }
        }
      }
    }

  }
}
</style>
