<template>
  <div class="attack3-bg">
    <div class="view-left">
      <AttackDetails/>
    </div>
    <div class="view-middle">
      <AttackProcess :processData="processData"/>
    </div>
    <div class="view-right">
      <div class="right-upper">
        <CommunicationTable :processData="processData"/>
      </div>
      <div class="right-below">
        <AttackControl/>
      </div>
    </div>
  </div>

</template>
<script setup>
import {onMounted, reactive} from "vue";
import AttackControl from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/DetailsView/AttackControl.vue";
import AttackDetails from "@/components/HomeViews/ControlViews/ControlView1/TaskView2/DetailsView/AttackDetails.vue";
import AttackProcess from "@/components/HomeViews/ControlViews/ControlView1/AttackProcess.vue";
import CommunicationTable from "@/components/HomeViews/ControlViews/ControlView1/CommunicationTable.vue";

import {useStore} from "vuex";

const store = useStore();


const processData = reactive({
  taskId: ''
})


const initView = async () => {
  processData.taskId = await store.dispatch('getTaskId') || ''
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

.button-end {
  display: flex;
  width: 100%;
  justify-content: end;
}
</style>