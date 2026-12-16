<template>
  <router-view/>
  <WebsocketView/>
</template>
<script setup>
import WebsocketView from '@/views/WebsocketView/WebSocketView.vue'
import { provide, ref } from 'vue';
const refresh = ref(true)


const debounce = (fn, delay) => {
  let timer = null;
  return function () {
    let context = this;
    let args = arguments;
    clearTimeout(timer);
    timer = setTimeout(function () {
      fn.apply(context, args);
    }, delay);
  }
}

const _ResizeObserver = window.ResizeObserver;
window.ResizeObserver = class ResizeObserver extends _ResizeObserver {
  constructor(callback) {
    callback = debounce(callback, 16);
    super(callback);
  }
}

const reload = () => {
  refresh.value = false
  setTimeout(() => {
    refresh.value = true
  }, 0)
}

provide('reload', reload)
</script>
