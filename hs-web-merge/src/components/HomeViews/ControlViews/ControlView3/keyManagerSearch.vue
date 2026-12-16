<template>
  <DivTitle :titleName="'工具栏'"/>
  <div class="tool-bg">
    <div class="search-bg">
      <div class="search-title">查询条件</div>
      <div class="search-content">
        <el-form>
          <el-form-item class="form-row" label="IMSI:" label-width="90" prop="imsi">
            <el-input placeholder="请输入" v-model="form.data.imsi" @keydown.enter="search"/>
          </el-form-item>
          <el-form-item class="form-row" label="电话号码:" label-width="90" prop="phone">
            <el-input placeholder="请输入" v-model="form.data.phoneNumber" @keydown.enter="search"/>
          </el-form-item>
          <el-form-item class="form-row" label="备注:" label-width="90" prop="details">
            <el-input placeholder="请输入" v-model="form.data.details" @keydown.enter="search"/>
          </el-form-item>
        </el-form>
        <el-button class="resetting-btn" @click="clearForm">重置</el-button>
        <el-button class="search-btn" type="primary" @click="search">查询</el-button>
      </div>
    </div>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {onMounted, reactive, ref, watch} from "vue";
import {ElMessage} from "element-plus";

const emits = defineEmits(['toolOperate'])

let form = reactive({
  data: {
    imsi: '',
    phoneNumber: '',
    details: ''
  }
});

//重置
function clearForm() {
  form.data = {
    imsi: '',
    phoneNumber: '',
    details: ''
  }
}


//查询
function search() {
  emits('toolOperate', form);
}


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
        width: 100%;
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
