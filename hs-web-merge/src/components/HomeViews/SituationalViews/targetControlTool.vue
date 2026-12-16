<template>
  <DivTitle :titleName="titleName"/>
  <div class="tool-bg">
    <div class="search-bg">
      <div class="search-title">查询条件</div>
      <div class="search-content">
        <el-form>
          <el-form-item label="目标名称:" label-width="100px">
            <el-input v-model="formTool.name" placeholder="请输入目标名称" @keydown.enter="serach"/>
          </el-form-item>
          <el-form-item label="描述:" label-width="100px">
            <el-input v-model="formTool.description" placeholder="请输入描述" @keydown.enter="serach"/>
          </el-form-item>
          <el-form-item label="国家:" label-width="100px">
            <el-input v-model="formTool.country" placeholder="请输入国家" @keydown.enter="serach"/>
          </el-form-item>
          <el-form-item label="严控等级:" label-width="100px">
            <el-select class="form-select" v-model="formTool.importantLevel" placeholder="请选择严控等级"
                       style="width: 100%;"
                       :teleported="false">
              <el-option v-for="item in controlGradle.options" :value="item.value" :label="item.label" :key="item"/>
            </el-select>
          </el-form-item>
          <el-form-item label="IMEI:" label-width="100px">
            <el-select-v2 callapse-tags-tooltip filterable style="width: 100%;" :options="imeiSearchList.list"
                          v-model="formTool.imeiList"
                          multiple placeholder="请选择"
                          collapse-tags :max-collapse-tags="2" :teleported="false"/>
          </el-form-item>
          <el-form-item label="IMSI:" label-width="100px">
            <el-select-v2 callapse-tags-tooltip filterable style="width: 100%;" :options="imsiSearchList.list"
                          v-model="formTool.imsiList"
                          multiple placeholder="请选择"
                          collapse-tags :max-collapse-tags="2" :teleported="false"/>
          </el-form-item>
        </el-form>
        <el-button class="resetting-btn" @click="clearForm">重置</el-button>
        <el-button class="search-btn" type="primary" @click="serach">查询</el-button>
      </div>
    </div>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {computed, onMounted, reactive, ref, watch} from "vue";
import {pageListAttack} from "@/api/HomeViews/ControlViews/ControlViews1";
import {getIMSITargetApi, getIMEITargetApi} from '@/api/HomeViews/SituationalViews/SituationalViews1.js'
import {ElMessage} from "element-plus";

const emits = defineEmits(['sendSearchOption', 'clearSearchOption'])


const props = defineProps({
  toolData: Object
})


const titleName = ref('工具栏')

const formTool = computed(() => props.toolData.data);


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

//查询imsi
let imsiSearchList = reactive({
  list: []
})

function getIMSI() {
  getIMSITargetApi().then(res => {
    if (res.data) {
      let data = res.data || [];
      data = data.map(item => {
        return {
          label: item,
          value: item
        }
      })
      imsiSearchList.list = data;
    }
  }).catch(err => {
    console.log(err);
  })
}

getIMSI();
//查询imei
let imeiSearchList = reactive({
  list: []
})

function getIMEI() {
  getIMEITargetApi().then(res => {
    if (res.data) {
      let data = res.data || [];
      data = data.map(item => {
        return {
          label: item,
          value: item
        }
      })
      imeiSearchList.list = data;
    }
  }).catch(err => {
    console.log(err);
  })
}

getIMEI();


const clearForm = () => {
  let obj = {
    name: '',
    description: '',
    country: '',
    importantLevel: '',
    imeiList: '',
    imsiList: '',
  }
  emits('clearSearchOption', obj)
}

//查询
function serach() {
  emits('sendSearchOption', formTool.value)
}

onMounted(() => {
})

</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');

.tool-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  //background: rgba(41, 85, 252, .2);
  box-sizing: border-box;

  .search-bg {
    .search-title {
      font-size: 1.4rem;
      font-weight: 600;
      color: var(--txColor);
      border-bottom: 1px solid var(--borderBgColor);
      text-align: center;
      line-height: 2.6rem;
      margin-bottom: 10px;
    }

    .search-content {
      padding: 0 10px 10px 10px;

      .form-row {
        width: 50%;
        display: inline-flex;
      }

      .form-select {
        width: 100%;
      }

      .tag {
        margin-right: 5px;
        cursor: pointer;
      }

      .resetting-btn {
        width: calc(50% - 6px);
        margin-right: 6px;
      }

      .search-btn {
        width: calc(50% - 6px);
        margin-left: 6px;
      }
    }
  }
}
</style>
