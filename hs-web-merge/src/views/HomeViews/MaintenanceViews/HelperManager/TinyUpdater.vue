<template>
  <div class="tinyupdater-container">
    <div class="tinyupdater-head z-flex-spacebetween">
      <h2 style="line-height:34px;display: flex;white-space: nowrap;">
        <p style="margin-right:10px">主题:</p>
        <span>/{{ menuList[updateUrl.id]?.label }}</span>/
        <el-input class="z-input" style="border-radius: 0px;" v-model="updateData.title"/>
      </h2>
      <span>
                <el-button class="z-btn info" @click="goback">返回</el-button>
                <el-button class="z-btn" @click="saveElement">保存</el-button>
            </span>
    </div>
    <div class="tinyupdater-head">
      <h2 style="margin-right:10px">简介:</h2>
      <el-input class="z-input" :ros="5" style="height:100px;" type="textarea" v-model="details"/>
    </div>
    <Editor class="tinyupdater-editor" :init="initEditor" ref="tinymce" v-model="updateData.content"/>
  </div>
</template>
<script setup>
import {reactive, ref, onMounted, computed, watch} from 'vue';
import Editor from '@tinymce/tinymce-vue';
import router from "@/router";
import {saveOrUpdateHelpInfoApi} from '@/api/HomeViews/MaintenanceViews/SystemConfig'
import {ElMessage} from "element-plus";
import {useStore} from "vuex";

const store = useStore();
let updateUrl = computed(() => {
  if (store.state.systemConfig.updateUrl == "") {
    router.push(`/home/devops/helper/deviceCompose`);
  }
  return store.state.systemConfig.updateUrl;
});
let menuList = computed(() => store.state.systemConfig.menuList);

let details = ref();
let updateData = computed(() => {
  if (!store.state.systemConfig.updateData || !store.state.systemConfig.updateData.details) {
    details.value = '';
  } else {
    details.value = store.state.systemConfig.updateData.details.replaceAll('<br/>', '\n');
  }
  return store.state.systemConfig.updateData;
});


let tinymce = ref();

let initEditor = {
  language_url: "/tinymce/langs/js/zh_CN.js",
  language: "zh_CN",
  content: updateData.value.content,
  skin: 'oxide-dark',
  content_css: 'dark',
  plugins: "powerpaste preview importcss searchreplace autolink autosave save directionality visualblocks visualchars fullscreen image link media codesample table charmap pagebreak nonbreaking anchor insertdatetime advlist lists wordcount charmap quickbars emoticons",
  toolbar: "bold italic underline strikethrough | fontsizeselect | forecolor backcolor | alignleft aligncenter alignright alignjustify|bullist numlist |outdent indent blockquote | undo redo | link unlink image code | removeformat",
  // external_plugins: {
  //     powerpaste: '/tinymce/plugins/powerpaste/plugin.min.js'
  // },
  powerpaste_word_import: 'prompt',
  powerpaste_html_import: 'prompt',
  powerpaste_allow_local_image: true
}

//获取富文本内容
function saveElement() {
  let content = tinymce.value.getEditor().getContent();
  saveOrUpdateHelpInfoApi({
    content,
    details: details.value,
    id: updateData.value.id,
    infoType: updateUrl.value.id,
    title: updateData.value.title
  }).then(res => {
    if (res.data) {
      updateData.value.id = res.data;
    }
    ElMessage.success('保存成功');
  }).catch(err => {
    ElMessage.error('保存失败')
  });
}

//返回
function goback() {
  router.back(-1);
}

onMounted(function () {
  // setTimeout(function () {
  //     // console.log(tinymce.value.getEditor())
  //     tinymce.value.getEditor().setContent({
  //         content: '12312'
  //     })
  // }, 1000)
})
</script>

<style lang="scss" scoped>
h2,
p {
  margin: 0px;
}

.tinyupdater-container {
  height: calc(100% - 60px);

  .tinyupdater-head {
    white-space: pre;
    display: flex;
    padding: 10px;
  }

}
</style>