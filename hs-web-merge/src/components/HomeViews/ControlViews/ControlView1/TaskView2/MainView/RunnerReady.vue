<template>
  <DivTitle :titleName="titleName"/>
  <div class="ready-bg">
    <el-scrollbar>
      <div class="form-title" style="padding-top: 10px;">
        <el-text tag="b" size="large">网络配置</el-text>
      </div>
      <el-form :model="formReady">
        <el-form-item class="form-row" label="网关:" label-width="90" prop="ipv4AddressGateware">
          <el-input placeholder="请输入" :disabled="!props.readyData.isEdit" v-model="formReady.ipv4AddressGateware"/>
        </el-form-item>
        <el-form-item class="form-row" label="DNS1:" label-width="90" prop="primaryDNSServerAddress">
          <el-input placeholder="请输入" :disabled="!props.readyData.isEdit"
                    v-model="formReady.primaryDNSServerAddress"/>
        </el-form-item>
        <el-form-item class="form-row" label="DNS2:" label-width="90" prop="secondaryDNSServerAddress">
          <el-input placeholder="请输入" :disabled="!props.readyData.isEdit"
                    v-model="formReady.secondaryDNSServerAddress"/>
        </el-form-item>
      </el-form>
      <div class="form-title">
        <el-text tag="b" size="large">基本配置</el-text>
      </div>
      <el-form :model="formReady">
        <el-form-item class="form-row" label="全球波束:" label-width="90" prop="">
          <el-input placeholder="请输入" :disabled="!props.readyData.isEdit" type="number"
                    v-model="formReady.globalFreq"/>
        </el-form-item>
        <el-form-item class="form-row" label="发射功率:" label-width="90" prop="">
          <el-input placeholder="请输入" :disabled="!props.readyData.isEdit" type="number" v-model="formReady.txPower"/>
        </el-form-item>
        <el-form-item class="form-row row-size" label="波束配置：" label-width="90" prop="">
          <template #default>
            <div class="tags-bg">
              <el-popover placement="bottom" v-if="formReady?.regional">
                <template #default>
                  <div>
                    <div>波束ID：{{ formReady.regional?.spotBeamId }}</div>
                    <div>类型：区域波束</div>
                    <div v-if="formReady.regional?.fwd">
                      <div>前向频率：</div>
                      <div>{{ formReady.regional?.fwd }}</div>
                      <div v-if="titleShow(formReady.regional?.retList)">返向频率：</div>
                      <div v-for="ret in formReady.regional?.retList" :key="ret">{{ ret?.freq || '' }}</div>
                    </div>
                  </div>
                </template>
                <template #reference>
                  <el-tag size="small" class="tag-size" closable @close="closeSpotBeam(1)">
                    {{ formReady.regional?.spotBeamId }}
                  </el-tag>
                </template>
              </el-popover>
              <el-popover placement="bottom" v-if="formReady?.narrow">
                <template #default>
                  <div>
                    <div>波束ID：{{ formReady.narrow?.spotBeamId }}</div>
                    <div>类型：窄点波束</div>
                    <div v-if="formReady.narrow?.fwd">
                      <div>前向频率：</div>
                      <div>{{ formReady.narrow?.fwd }}</div>
                      <div v-if="titleShow(formReady.narrow?.retList)">返向频率：</div>
                      <div v-for="ret in formReady.narrow?.retList" :key="ret">{{ ret?.freq || '' }}</div>
                    </div>
                  </div>
                </template>
                <template #reference>
                  <el-tag type="success" size="small" class="tag-size" closable
                          @close="closeSpotBeam(2)">{{ formReady.narrow?.spotBeamId }}
                  </el-tag>
                </template>
              </el-popover>
              <div class="tip-text-bg" v-if="!formReady.regional && !formReady.narrow">
                <span class="tip-text">请编辑配置</span>
              </div>
            </div>
            <SpotBeamDialog
                :spotBeamData="{satelliteId:formReady.satelliteId,regional:formReady.regional,narrow:formReady.narrow}"
                @spotBeamOperate="spotBeamOperate"/>
          </template>
        </el-form-item>
        <!--        <el-form-item class="form-row" label="目标终端:" label-width="90" prop="">-->
        <!--          <template #default>-->
        <!--            <div class="tags-bg">-->
        <!--              <el-popover placement="bottom" v-for="item in formReady.adsorptionUser"-->
        <!--                          :key="item">-->
        <!--                <template #default>-->
        <!--                  <div>-->
        <!--                    <div>IMSI：</div>-->
        <!--                    <div>{{ item?.imsi || '&#45;&#45;' }}</div>-->
        <!--                    <div>手机号：</div>-->
        <!--                    <div>{{ item?.phoneNumber || '&#45;&#45;' }}</div>-->
        <!--                    <div>IP：</div>-->
        <!--                    <div>{{ item?.ipv4Address || '&#45;&#45;' }}</div>-->
        <!--                    <div>备注：</div>-->
        <!--                    <div>{{ item?.details || '&#45;&#45;' }}</div>-->
        <!--                  </div>-->
        <!--                </template>-->
        <!--                <template #reference>-->
        <!--                  <el-tag size="small" class="tag-size" closable @close="closeUser(item?.imsi)">{{item?.imsi }}({{ item?.ipv4Address }})-->
        <!--                  </el-tag>-->
        <!--                </template>-->
        <!--              </el-popover>-->
        <!--              <div class="tip-text-bg" v-if="formReady.adsorptionUser.length === 0">-->
        <!--                <span class="tip-text">请添加目标</span>-->
        <!--              </div>-->
        <!--            </div>-->
        <!--            <UserDialog :formReady="formReady" @userOperate="userOperate"/>-->
        <!--          </template>-->
        <!--        </el-form-item>-->
      </el-form>
    </el-scrollbar>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import SpotBeamDialog from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/MainView/SpotBeamDialog.vue";
import UserDialog from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/MainView/UserDialog.vue";
import {computed, onMounted, reactive, ref, watch} from "vue";
import {deepClone} from "@/utils/commonUtil";

import {useStore} from "vuex";

const store = useStore();

const runnerContent = computed(() => store.state.controlView1.runnerContent)

const emits = defineEmits(['readyOperate'])

const props = defineProps({
  readyData: Object
})

watch(() => props.readyData.globalFreq, value => {
  value = value || ''
  formReady.globalFreq = deepClone(value)
})

watch(() => props.readyData.satelliteId, value => {
  value = value || ''
  handleSpotBeam(value)
})

const titleName = ref('模式准备')

const formReady = reactive({
  satelliteId: null,
  ipv4AddressGateware: '',
  primaryDNSServerAddress: '',
  secondaryDNSServerAddress: '',
  globalFreq: '',
  txPower: '',
  regional: '',
  narrow: '',
  adsorptionUser: []
})

watch(formReady, () => {
  readyData()
})

const handleSpotBeam = (id) => {
  const {satelliteId, regional, narrow} = runnerContent.value
  if (id === satelliteId) {
    formReady.regional = regional || ''
    formReady.narrow = narrow || ''
    return
  }
  formReady.regional = ''
  formReady.narrow = ''
}

const spotBeamOperate = (data) => {
  data = data || {}
  const {regional, narrow} = data
  formReady.regional = regional || ''
  formReady.narrow = narrow || ''
}

const userOperate = (data) => {
  formReady.adsorptionUser = data || []
}

const closeSpotBeam = (type) => {
  if (!type) return;
  if (type === 1) formReady.regional = ''
  if (type === 2) formReady.narrow = ''
}

const closeUser = (imsi) => {
  if (!imsi) return;
  const data = formReady.adsorptionUser || []
  const index = data.findIndex(item => imsi === item?.imsi)
  if (index === -1) return;
  data.splice(index, 1)
}

const readyData = () => {
  emits('readyOperate', formReady)
}

const titleShow = (list) => {
  let show = false
  list.forEach(item => {
    if (item?.freq) show = true
  })
  return show
}

const initView = () => {
  const {
    satelliteId,
    ipv4AddressGateware,
    primaryDNSServerAddress,
    secondaryDNSServerAddress,
    globalFreq,
    txPower,
    regional,
    narrow,
    adsorptionUser
  } = runnerContent.value
  formReady.satelliteId = satelliteId
  formReady.ipv4AddressGateware = ipv4AddressGateware || ''
  formReady.primaryDNSServerAddress = primaryDNSServerAddress || ''
  formReady.secondaryDNSServerAddress = secondaryDNSServerAddress || ''
  formReady.globalFreq = globalFreq || ''
  formReady.txPower = txPower || ''
  formReady.regional = regional || ''
  formReady.narrow = narrow || ''
  formReady.adsorptionUser = adsorptionUser || []
}

onMounted(() => {
  initView()
})
</script>
<style scoped lang="scss">
.ready-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  box-sizing: border-box;
  padding: 10px;

  .form-title {
    padding-bottom: 20px;
  }

  .form-row {
    width: 50%;
    display: inline-flex;
  }

  .mode-map-bg {
    height: 360px;
    width: 100%;
  }

  .row-size {
    height: 100%;
    margin-bottom: 0;
  }

  .tags-bg {
    height: 100%;
    width: calc(100% - 40px);
    margin-right: 5px;
    border: 1px solid #0f437b;
    box-sizing: border-box;
    border-radius: 4px;
    line-height: 0;
    padding: 0 5px 5px 0;

    .tag-size {
      margin: 5px 0 0 5px;
    }

    .tip-text-bg {
      height: 100%;
      display: flex;
      align-items: center;

      .tip-text {
        color: #80858C;
        margin-left: 10px;
      }
    }

  }

  .select-user-bg {
    width: 100%;

    .user-box-bg {
      //height: calc(100% - 42px);
      height: 322px;
      width: 100%;
      margin-top: 10px;
      border: 2px solid #1a3f72;
      box-sizing: border-box;

      .user-box {
        height: 20px;
        padding: 10px;
        display: flex;
        border: 1px solid #1a3f72;
        margin: 5px;
      }
    }
  }
}

</style>