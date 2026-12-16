<template v-if="props.visible">
  <el-dialog style="height: 75vh" class="dialog-style role-dialog" :title="`${props.form.id ? '编辑角色' : '添加角色'}`"
             width="500"
             @close="emits('close')" v-model="props.visible">
    <el-scrollbar height="60vh">
      <el-form :model="form" :rules="rulesAddRole" ref="formRef" style="margin-top:20px">
        <el-form-item label="角色名称:" label-width="120" prop="name">
          <el-input placeholder="请输入" v-model="form.name" clearable/>
        </el-form-item>
        <el-form-item label="角色详情:" label-width="120" prop="details">
          <el-input type="textarea" placeholder="请输入" v-model="form.details" clearable/>
        </el-form-item>
        <el-form-item label="权限:" label-width="120" prop="permissionIds">
          <el-tree class="tree-style" :data="store.state.userManager.permission" :props="{
                    children: 'subPermissions',
                    label: 'name'
                }" show-checkbox default-expand-all node-key="id" ref="treeRef" :check-strictly="true"/>
        </el-form-item>

      </el-form>
    </el-scrollbar>
    <div class="z-flex-end">
      <el-button class="cancel-btn" @click="emits('close')">取消</el-button>
      <el-button class="confirm-btn" type="primary" @click="confirm(formRef)">确认</el-button>
    </div>
  </el-dialog>
</template>
<script setup>

import {rulesAddRole} from "@/utils/formRuleUtil"
import {ref, computed, onMounted, onUnmounted} from 'vue';
import {addRoleApi, updateRoleApi} from '@/api/HomeViews/MaintenanceViews/UserManager'
import {getUserPermissionApi} from '@/api/HomeViews/MaintenanceViews/UserManager'
import {useStore} from "vuex";
import {ElMessage} from "element-plus";

const emits = defineEmits(['close'])
const props = defineProps(['visible', 'form']);

const store = useStore();
//查询permission列表
store.dispatch('getPermission');

//如果是编辑，查询一次所编辑用户的权限
// let checkPermission = ref([]);
if (props.form.id) {
  getUserPermissionApi({
    id: props.form.id
  }).then(res => {
    // checkPermission.value = res.data.permissionIds;
    treeRef.value.setCheckedKeys(res.data.permissionIds)
  })
}

let form = computed(() => props.form);

//form的ref
let formRef = ref();
//tree的ref
let treeRef = ref();

//提交表单
function confirm(formRef) {
  //将树形控件参数手动赋给字段
  let permission = treeRef.value.getCheckedNodes(false, false);
  form.value.permissionIds = permission.map(v => v.id);

  formRef.validate((valid) => {
    if (valid) {
      if (valid) {
        if (props.form.id) {
          updateRoleApi({
            ...form.value, ...{
              id: props.form.id
            }
          }).then(res => {
            store.dispatch('getRoleList');
            ElMessage.success("编辑角色成功")
            emits('close')
          }).catch(err => {
            ElMessage.error("添加角色失败")
            console.log(err);
          })
        } else {
          addRoleApi(form.value).then(res => {
            store.dispatch('getRoleList');
            ElMessage.success("添加角色成功")
            emits('close')
          }).catch(err => {
            ElMessage.error("添加角色失败")
            console.log(err);
          })
        }
      }
    }
  })
}

const keyDown = (e) => {
  if ((e.key === 'Enter' || e.keyCode === 13) && props.visible === true) confirm(formRef.value)
}

onMounted(() => {
  window.addEventListener("keydown", keyDown)
})

onUnmounted(() => {
  window.removeEventListener("keydown", keyDown)
})

</script>

<style lang="scss" scoped>
:deep(.role-dialog .el-dialog__body) {

}
</style>
