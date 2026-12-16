<template>
  <ControlMap :mapData="mapData" @mapOperate="mapOperate"/>
</template>
<script setup>
import ControlMap from "@/components/HomeViews/ControlViews/ControlView1/ControlMap.vue";
import {reactive} from "vue";

const emits = defineEmits(['componentOperate'])

const mapData = reactive({
  attackData: [],//任务列表
  id: -1
})

const mapOperate = (id) => {

}
</script>

<style scoped lang="scss">

</style>