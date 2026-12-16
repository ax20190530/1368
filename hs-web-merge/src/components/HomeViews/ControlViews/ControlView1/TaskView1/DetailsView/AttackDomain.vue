<template>
  <DivTitle :titleName="titleName"/>
  <div class="domain-bg">

  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {ref} from "vue";

const titleName = ref('时域图')

</script>
<style scoped lang="scss">
.domain-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  box-sizing: border-box;
  background-image: url("@/assets/images/bxt.png");
  background-repeat: no-repeat;
  background-position: center;
  background-size: cover;
}
</style>