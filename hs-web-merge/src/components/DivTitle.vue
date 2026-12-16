<template>
  <div class="title-bg">
    <div class="font-bg">
      <div class="title-font">
        <span>{{ props.titleName }}</span>
        <el-popover v-if="props.titleTip">
          <template #reference>
            <el-icon class="popover-prompt">
              <svg-icon name="prompt"/>
            </el-icon>
          </template>
          <div>
            <el-text>{{ props.titleTip }}</el-text>
          </div>
        </el-popover>
      </div>
      <div class="trilateral"/>
    </div>
  </div>
</template>
<script setup>
import SvgIcon from "@/components/SvgIcon/index.vue";

const props = defineProps({
  titleName: String,
  titleTip: String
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
    width: 100%;
    display: flex;

    .title-font {
      background: var(--bgColor2);
      width: auto;
      font-size: 1.5rem;
      font-weight: 600;
      line-height: 40px;
      padding: 0 10px;
      display: flex;
      justify-content: center;
      align-items: center;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }

    .popover-prompt {
      margin-left: 5px;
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