<template>
  <div class="attack3-bg">
    <div class="view-left">
      <div class="view-heard">

      </div>
      <AttackDetails/>
    </div>
    <div class="view-middle">
      <div class="view-heard">

      </div>
      <AttackProcess :processData="processData"/>
    </div>
    <div class="view-right">
      <div class="right-upper">
        <CommunicationTable :processData="processData"/>
      </div>
      <div class="right-below">
        <div class="view-heard">

        </div>
        <AttackControl @queryData="processData.query++"/>
      </div>
    </div>
  </div>
</template>
<script setup>
import {onMounted, reactive} from "vue";
import AttackControl
  from "@/components/HomeViews/ControlViews/ControlView1/ReconnoitreView/DetailsView/AttackControl.vue";
import AttackDetails
  from "@/components/HomeViews/ControlViews/ControlView1/ReconnoitreView/DetailsView/AttackDetails.vue";
import AttackProcess from "@/components/HomeViews/ControlViews/ControlView1/AttackProcess.vue";
import CommunicationTable
  from "@/components/HomeViews/ControlViews/ControlView1/ReconnoitreView/DetailsView/CommunicationTable.vue";

import {useStore} from "vuex";

const store = useStore();

const processData = reactive({
  taskId: ''
})

const initView = async () => {
  const taskId = await store.dispatch('getTaskId')
  if (!taskId) return
  processData.taskId = taskId
}

onMounted(() => {
  initView()
})

</script>

<style lang="scss" scoped>
.attack3-bg {
  width: 100%;
  height: 100%;
  display: flex;

  .view-left {
    width: calc(25% - 10px);
    margin-right: 10px;
    position: relative;
    min-width: 365px;
  }

  .view-middle {
    width: calc(30% - 10px);
    margin-right: 10px;
    position: relative;
  }

  .view-right {
    width: 45%;

    .right-upper {
      height: 50%;
      position: relative;


    }

    .right-below {
      height: calc(50% - 10px);
      margin-top: 10px;
      position: relative;
    }
  }
}

:deep(.page-dialog) {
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
}

.situation-dialog-bg {
  width: 100%;
  height: 100%;

  .view-left {
    height: calc(50% - 10px);
    margin-bottom: 10px;
  }

  .view-right {
    height: 50%;
  }
}

.button-end {
  display: flex;
  width: 100%;
  justify-content: end;
}
</style>