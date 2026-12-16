<template>
  <div class="loading-bg">
    <svg-icon class="loading-rotate" name="loading"/>
  </div>
</template>
<script setup>
</script>
<style lang="scss" scoped>
.loading-bg {
  width: 100%;
  height: 100%;
  padding: 10px;
  box-sizing: border-box;

  .loading-rotate {
    width: 100%;
    height: 100%;
    animation: loading-rotate 2s linear infinite;
  }

  @keyframes loading-rotate {
    0% {
      transform: rotate(0deg);
    }
    100% {
      transform: rotate(360deg);
    }
  }
}
</style>