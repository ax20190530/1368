<template>
  <div class="span-bg" :title="props.spanContent">
    <el-text>{{ props.spanContent || '--' }}</el-text>
  </div>
</template>
<script setup>
const props = defineProps({
  spanContent: String
})
</script>

<style lang="scss" scoped>
.span-bg {
  overflow: hidden !important;
  white-space: nowrap !important;
  text-overflow: ellipsis !important;
  width: 98%;
}
</style>