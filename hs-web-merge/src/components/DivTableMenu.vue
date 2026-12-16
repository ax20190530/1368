<template>
  <div class="table-menu" v-if="option.visible" :style="{ 'left': `${option.left}`, 'top': `${option.top}` }"
       v-elHidden="{ class: ['table-menu'], cb: closeMenu }">
    <slot>

    </slot>
  </div>
</template>
<script setup>
import {ref} from 'vue';

const emits = defineEmits(['close'])

const props = defineProps({
  option: Object
})

function closeMenu() {
  emits('close')
}

</script>

<style lang="scss">
@import url('@/assets/css/vars.css');

.table-menu {
  position: fixed;
  background-color: var(--bgColor2);
  color: var(--txColor);
  list-style: none;
  padding: 0;
  margin: 0;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  z-index: 999;

  border: 2px solid rgb(0, 49, 101);
  border-bottom: 0px;
}

.table-menu .table-menu-line {
  width: 140px;
  height: 34px;
  line-height: 34px;
  cursor: pointer;
  transition: all .8s;
  display: flex;
  // justify-content: center;
  padding: 0px 20px;
  box-sizing: border-box;
  align-items: center;
  border-bottom: 2px solid rgb(0, 49, 101);

  .el-icon {
    font-size: 18px;
    float: left;
    margin-right: 12px;
  }

  &.disabled {
    background-color: var(--bgColor3);
    cursor: not-allowed;
  }
}

.table-menu .table-menu-line:hover {
  background-color: var(--bgColor3);
}
</style>