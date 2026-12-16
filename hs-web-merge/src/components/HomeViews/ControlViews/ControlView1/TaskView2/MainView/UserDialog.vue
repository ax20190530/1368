<template>
  <div class="add-btn">
    <el-button class="add-btn-size" @click="openUserDialog">+</el-button>
  </div>
  <div>
    <el-dialog class="user-dialog" destroy-on-close title="目标终端" v-model="userDialog.model">
      <div>
        已选中：
        <div style="height: 20px">
          <span v-if="userDialog.adsorptionUser.length === 0">无</span>
          <div class="tags-bg">
            <el-popover placement="bottom" v-for="item in userDialog.adsorptionUser"
                        :key="item">
              <template #default>
                <div>
                  <div>IMSI：</div>
                  <div>{{ item?.imsi || '--' }}</div>
                  <div>手机号：</div>
                  <div>{{ item?.phoneNumber || '--' }}</div>
                  <div>备注：</div>
                  <div>{{ item?.details || '--' }}</div>
                </div>
              </template>
              <template #reference>
                <el-tag size="small" class="tag-size" closable @close="closeUser(item?.imsi)">{{ item?.imsi }}</el-tag>
              </template>
            </el-popover>
          </div>
        </div>
      </div>
      <el-divider/>
      <el-input placeholder="请输入关键词" v-model="userDialog.input"></el-input>
      <div style="height: calc(100% - 100px);">
        <el-scrollbar>
          <div v-for="item in userDialog.filterList" :key="item">
            <div style="margin-top: 10px;display: flex;justify-content: space-between;">
              <div class="user-info" style="display: flex;">
                <el-checkbox @change="handleUserList(item)" class="checkbox-style" v-model="item.select"/>
                <span :title="item?.imsi">IMSI：{{ item?.imsi }}</span></div>
              <div class="user-info"><span :title="item?.phoneNumber">手机号：{{ item?.phoneNumber }}</span></div>
              <div style="display: flex;">
                <el-input v-model="item.ipv4Address" placeholder="xxx.xxx.xxx.xxx"></el-input>
              </div>
              <div class="user-details"><span :title="item?.details">备注：{{ item?.details }}</span></div>
              <!--              权限-->
              <!--              上网：-->
              <!--              <el-checkbox class="checkbox-style" v-model="item.allowIp" :true-value="1" :false-value="0"/>-->
              <!--              短信：-->
              <!--              <el-checkbox class="checkbox-style" v-model="item.allowSMS" :true-value="1" :false-value="0"/>-->
              <!--              电话：-->
              <!--              <el-checkbox class="checkbox-style" v-model="item.allowCall" :true-value="1" :false-value="0"/>-->
            </div>
          </div>
        </el-scrollbar>
      </div>
      <template #footer>
        <el-button @click="userDialog.model = false">取消</el-button>
        <el-button type="primary" @click="saveUser">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import {onMounted, reactive, ref, watch} from "vue";
import {getImsiList} from "@/api/HomeViews/ControlViews/ControlViews1";
import {ElMessage} from "element-plus";
import {deepClone} from "@/utils/commonUtil";

const props = defineProps({
  formReady: Object
})

const emits = defineEmits(['userOperate'])

const userDialog = reactive({
  model: false,
  input: '',
  adsorptionUser: [],
  filterList: []
})

watch(() => userDialog.input, value => {
  filterUser(value)
})

const filterUser = (value) => {
  let list = imsiOptions.value
  if (value) {
    list = list.filter(item => {
      let checkImsi = false
      let checkDetails = false
      let checkPhoneNumber = false
      if (item?.imsi) checkImsi = item?.imsi.includes(value)
      if (item?.details) checkDetails = item?.details.includes(value)
      if (item?.phoneNumber) checkPhoneNumber = item?.phoneNumber.includes(value)
      return checkImsi || checkDetails || checkPhoneNumber
    })
  }
  userDialog.filterList = list
}

const imsiOptions = ref([])

const openUserDialog = () => {
  userDialog.input = ''
  userDialog.adsorptionUser = deepClone(props.formReady.adsorptionUser)
  imsiOptions.value = handleImsiDataByUser()
  filterUser('')
  userDialog.model = true
}

const saveUser = () => {
  let list = deepClone(imsiOptions.value)
  list = list.filter(item => item?.select)
  const adsorptionUser = list.map(item => {
    return {
      ...item,
      imsiKeyKi: item?.kiAes,
      imsiKeyOpc: item?.opcAes
    }
  })
  emits('userOperate', adsorptionUser)
  userDialog.model = false
}

const handleUserList = (item) => {
  const {select, imsi} = item
  const data = userDialog.adsorptionUser || []
  if (select) {
    let obj = {
      ...item,
      ipv4Address: '',
      imsiKeyKi: item?.kiAes,
      imsiKeyOpc: item?.opcAes
    }
    data.push(obj)
  } else {
    const index = data.findIndex(item => imsi === item?.imsi)
    if (index === -1) return;
    data.splice(index, 1)
  }
}

const handleImsiData = (data) => {
  data = data || []
  return data.map(item => {
    return {
      ...item,
      select: false,
      allowIp: 1,
      allowSMS: 1,
      allowCall: 1,
      imsiKeyKi: item?.kiAes,
      imsiKeyOpc: item?.opcAes
    }
  })
}

const closeUser = (imsi) => {
  if (!imsi) return;
  const data = userDialog.adsorptionUser || []
  const index = data.findIndex(item => imsi === item?.imsi)
  if (index === -1) return;
  data.splice(index, 1)
  imsiOptions.value = handleImsiDataByUser()
  filterUser(userDialog.input)
}

const handleImsiDataByUser = () => {
  const data = deepClone(imsiOptions.value) || []
  let adsorptionUser = deepClone(userDialog.adsorptionUser) || []
  if (adsorptionUser.length === 0) {
    data.map(item => {
      return {
        ...item,
        ipv4Address: '',
        imsiKeyKi: item?.kiAes,
        imsiKeyOpc: item?.opcAes,
      }
    })
  }
  return data.map(item => {
    const obj = adsorptionUser.find(user => user?.imsi === item?.imsi)
    if (obj) {
      return {
        ...item,
        select: true,
        ipv4Address: obj?.ipv4Address || '',
        imsiKeyKi: item?.kiAes,
        imsiKeyOpc: item?.opcAes
      }
    } else {
      return {
        ...item,
        select: false,
        ipv4Address: '',
        imsiKeyKi: item?.kiAes,
        imsiKeyOpc: item?.opcAes
      }
    }
  })
}

const getImsiOptions = () => {
  getImsiList().then(res => {
    imsiOptions.value = handleImsiData(res.data || [])
  }).catch((e) => {
    console.log(e)
    ElMessage.error("getUeClassList 获取参照表异常")
  })
}
onMounted(() => {
  getImsiOptions()
})
</script>
<style scoped lang="scss">
.add-btn {
  height: 100%;
  width: 30px;

  .add-btn-size {
    width: 100%;
  }

  .icon-size {
    height: 20px;
    width: 20px;
  }
}

:deep(.user-dialog) {
  height: 80%;
  width: 70%;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  margin: 0;

  .el-dialog__body {
    height: calc(100% - 116px);
    box-sizing: border-box;
    color: #FFFFFF;
  }

  .search-bg {
    display: flex;
  }

  .search-btn {
    width: 200px;
    margin-left: 10px;
  }
}

.checkbox-style {
  margin: 0 5px 0 0;
}

.tag-size {
  margin: 5px 0 0 5px;
}

.user-info {
  width: 220px;
  min-width: 220px;
  max-width: 220px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  padding: 0 10px;
  box-sizing: border-box;
}

.user-details {
  width: 190px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  padding: 0 10px;
  box-sizing: border-box;
}
</style>