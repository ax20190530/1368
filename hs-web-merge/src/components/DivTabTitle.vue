<template>
  <div class="title-bg">
    <div class="font-bg" v-for="(item, index) in titleList" :key="index" :class="{ 'active': titleIndex == index }"
         @click="setIndex(index)">
      <div class="title-font">
        <span>{{ item.titleName }}</span>
        <el-popover v-if="item.titleTip">
          <template #reference>
            <el-icon class="popover-prompt">
              <svg-icon name="prompt"/>
            </el-icon>
          </template>
          <div>
            <el-text>{{ item.titleTip }}</el-text>
          </div>
        </el-popover>
      </div>
      <div class="trilateral"/>
    </div>
  </div>
</template>
<script setup>
import SvgIcon from "@/components/SvgIcon/index.vue";
import {ref} from 'vue';

const emits = defineEmits(['titleIndex'])

const props = defineProps({
  titleList: Array,
  titleIndex: {
    type: Number,
    default: 0
  }
})

function setIndex(index) {
  titleIndex.value = index;
  emits("titleIndex", index)
}


let titleIndex = ref(props.titleIndex);
</script>

<style lang="scss" scoped>
@import url('@/assets/css/vars.css');

.title-bg {
  background: var(--bgColor1);
  display: flex;
  z-index: 2;

  .font-bg {
    display: flex;
    cursor: pointer;
    opacity: 0.5;
    transition: all .1s;

    &.active {
      opacity: 1;
    }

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