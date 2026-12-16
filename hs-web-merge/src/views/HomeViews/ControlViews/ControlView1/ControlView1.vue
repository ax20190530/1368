<template>
  <component :is="controlPage.component"/>
</template>
<script setup>
import {onMounted, reactive, shallowRef} from "vue";
import TaskView1 from "@/views/HomeViews/ControlViews/ControlView1/TaskView1/PageView.vue";
import TaskView2 from "@/views/HomeViews/ControlViews/ControlView1/TaskView2/PageView.vue";
import TaskView3 from "@/views/HomeViews/ControlViews/ControlView1/TaskView3/PageView.vue";
import {useStore} from "vuex";

const store = useStore();

const controlPage = reactive({
  component: null
})

const changeControlPage = (value) => {
  switch (value) {
    case 1:
      controlPage.component = shallowRef(TaskView1)
      return;
    case 2:
      controlPage.component = shallowRef(TaskView2)
      return;
    case 3:
      controlPage.component = shallowRef(TaskView3)
      return;
  }
}

onMounted(async () => {
  const {workingMode} = await store.dispatch('getWorkingMode')
  await store.commit('setWorkingMode', workingMode)
  changeControlPage(workingMode || 1)
})

</script>

<style lang="scss" scoped>

</style>