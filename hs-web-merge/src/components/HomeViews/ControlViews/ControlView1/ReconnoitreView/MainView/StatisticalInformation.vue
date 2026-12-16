<template>
  <DivTitle :titleName="titleName"/>
  <div class="information-bg">

  </div>
</template>
<script setup>
import {ref} from "vue";
import DivTitle from "@/components/DivTitle.vue";

const titleName = ref('统计信息')

</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');

.information-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  background: var(--bgColor1);
  box-sizing: border-box;
}
</style>