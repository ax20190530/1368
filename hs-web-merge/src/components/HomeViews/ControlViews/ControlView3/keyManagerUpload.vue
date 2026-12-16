<template>
  <DivTitle titleName="安全参数上传"/>
  <div class="tool-bg">
    <div class="upload-bg">
      <div class="upload-title">上传条件</div>
      <div class="upload-content">
        <el-form>
          <el-form-item class="form-row" label="Key:" label-width="90" prop="key">
            <el-input placeholder="请输入" v-model="form.data.key"/>
          </el-form-item>
          <el-form-item class="form-row" label="IV:" label-width="90" prop="iv">
            <el-input placeholder="请输入" v-model="form.data.iv"/>
          </el-form-item>
          <el-form-item class="form-row" label="文件:" label-width="90" prop="file">
            <el-upload v-model="form.data.file" :auto-upload="true" ref="collectFile" :show-file-list="false"
                       :http-request="uploadModel">
              <el-text type="primary">{{ form.data.file ? form.data.file.file.name : '上传'}}</el-text>
            </el-upload>
          </el-form-item>
        </el-form>
        <el-button class="resetting-btn" @click="clearForm">重置</el-button>
        <el-button class="upload-btn" type="primary" @click="upload">上传</el-button>
      </div>
    </div>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {reactive, ref} from "vue";
import {addKeyListApi} from "@/api/HomeViews/MaintenanceViews/SystemConfig";
import {ElMessage} from "element-plus";

const emits = defineEmits(['uploadOperate'])

let form = reactive({
  data: {
    key: '',
    iv: '',
    file: ''
  }
});

//重置
function clearForm() {
  form.data = {
    key: '',
    iv: '',
    file: ''
  }
}


let collectFile = ref();

//上传密钥
function uploadModel(data) {
  form.data.file = data
}


//上传
function upload() {
  const formData = new FormData();
  formData.append("key", form.data.key)
  formData.append("iv", form.data.iv)
  if (form.data.file)formData.append("file", form.data.file.file)
  addKeyListApi(formData).then(res => {
    if (res.code != 200) {
      ElMessage.error(res.msg);
    } else {
      ElMessage.success("上传完成");
      //查询列表
      emits('uploadOperate')
    }
  }).catch(err => {
    ElMessage.error(err.msg);
  });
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

  .upload-bg {
    .upload-title {
      font-size: 1.4rem;
      font-weight: 600;
      color: var(--txColor);
      border-bottom: 1px solid var(--borderBgColor);
      text-align: center;
      line-height: 2.6rem;
      margin-bottom: 10px;
    }

    .upload-content {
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

      .upload-btn {
        width: calc(50% - 6px);
        margin-left: 6px;
      }
    }
  }
}
</style>
