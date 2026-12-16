<template>
  <div class="title-bg">
    <div class="font-bg">
      <div class="re-trilateral"/>
      <div class="title-font">
        <span>{{ props.titleName }}</span>
      </div>
      <div class="trilateral"/>
    </div>
  </div>
</template>
<script setup>
const props = defineProps({
  titleName: String
})
</script>

<style lang="scss" scoped>
@import url('@/assets/css/vars.css');

.title-bg {
  background: var(--bgColor1);
  display: flex;
  align-items: center;
  justify-content: space-between;

  .font-bg {
    position: relative;
    display: flex;

    .re-trilateral {
      position: absolute;
      left: -60px;
      width: 0;
      height: 0;
      border-top: 15px solid var(--bgColor3);
      border-left: 30px solid transparent;
      border-right: 30px solid var(--bgColor3);
      border-bottom: 16px solid transparent;
    }

    .trilateral {
      width: 0;
      height: 0;
      border-top: 15px solid transparent;
      border-left: 30px solid var(--bgColor3);
      border-right: 30px solid transparent;
      border-bottom: 16px solid var(--bgColor3);
    }

    .title-font {
      background: var(--bgColor3);
      width: auto;
      font-size: 1.5rem;
      font-weight: 600;
      line-height: 40px;
      padding: 0 10px;
    }
  }

  .settings-bg {
    display: flex;

    .setting-icon {
      height: 30px;
      width: 30px;
      font-size: 1.5rem;
    }
  }
}
</style>