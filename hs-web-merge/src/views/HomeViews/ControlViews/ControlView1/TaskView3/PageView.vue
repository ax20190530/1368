<template>
  <keep-alive :include="['MainView']">
    <component :is="workingPage.component" />
  </keep-alive>
</template>
<script setup>
import { computed, onMounted, reactive, shallowRef, watch } from "vue";
import MainView from "@/views/HomeViews/ControlViews/ControlView1/TaskView3/MainView.vue";
import DetailsView from "@/views/HomeViews/ControlViews/ControlView1/TaskView3/DetailsView.vue";
import { useStore } from "vuex";

const store = useStore();

const workingPage = reactive({
  component: null
})

const pageView = computed(() => store.state.controlView1.pageView)

watch(pageView, value => {
  changePage(value)
}, { deep: true })

const changePage = (type) => {
  if (type === 'main') workingPage.component = shallowRef(MainView)
  if (type === 'details') workingPage.component = shallowRef(DetailsView)
}

onMounted(async () => {
  const taskId = await store.dispatch('getTaskId')
  if (taskId) store.commit('setPageView', 'details')
  // if (!taskId)store.commit('setPageView','details')
  else store.commit('setPageView', 'main')
  changePage(pageView.value)
})

</script>

<style lang="scss" scoped></style>