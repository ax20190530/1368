<template>
  <DivTitle :titleName="props.modeData.titleName"/>
  <div class="mode-bg">
    <div v-if="props.modeData.mode === 1">
      <el-button>1型</el-button>
    </div>
    <div v-else-if="props.modeData.mode === 2">
      <el-button>2型</el-button>
    </div>
    <div class="mode-box-bg" v-else-if="props.modeData.mode === 3">
      <div class="mode-box" v-for="(item,index) in attack3.content" :key="index" @click="toAttack3Page(index)">
        <el-popover :title="item.label" :content="item.intro" placement="top">
          <template #reference>
            <el-icon class="popover-prompt">
              <svg-icon name="prompt"/>
            </el-icon>
          </template>
        </el-popover>
        <svg-icon class="icon-size" :name="item.svgName"/>
      </div>
    </div>
    <el-empty v-else/>
  </div>
</template>
<script setup>
import DivTitle from "@/components/DivTitle.vue";
import {reactive} from "vue";
import SvgIcon from "@/components/SvgIcon/index.vue";

const emits = defineEmits(['modeOperate'])

const props = defineProps({
  modeData: Object
})

const attack3 = reactive({
  content: [
    {
      label: '前向链路信号',
      svgName: 'attack-front',
      intro: '前向链路信号介绍'
    },
    {
      label: '返向链路信号',
      svgName: 'attack-rebellion',
      intro: '返向链路信号介绍'
    },
    {
      label: '注册',
      svgName: 'attack-register',
      intro: '注册介绍'
    },
    {
      label: '短信',
      svgName: 'attack-text',
      intro: '短信介绍'
    },
    {
      label: '电话',
      svgName: 'attack-phone',
      intro: '电话介绍'
    },
    {
      label: '上网',
      svgName: 'attack-online',
      intro: '上网介绍'
    }
  ]
})

const indexConvertType = (index) => {
  let typeJson = {
    0: 1,
    1: 2,
    2: 5,
    3: 6,
    4: 7,
    5: 8
  }
  return typeJson[index]
}

const toAttack3Page = (index) => {
  const data = {
    type: indexConvertType(index)
  }
  emits("modeOperate", data)
}

</script>
<style scoped lang="scss">
@import url('@/assets/css/vars.css');

.mode-bg {
  position: relative;
  height: calc(100% - 40px);
  width: 100%;
  border: 2px solid #1a3f72;
  //background: rgba(41, 85, 252, .2);
  background: #FFFFFF;
  box-sizing: border-box;

  .mode-box-bg {
    height: 100%;
    width: 100%;
    display: flex;
    flex-wrap: wrap;
    justify-content: space-evenly;
    align-content: space-evenly;

    .mode-box {
      position: relative;
      width: 30%;
      height: 40%;
      background: var(--bgColor1);
      box-shadow: 0px -2px 10px 1px var(--bgColor2);
      border: 1px solid rgb(0, 49, 101);;
      padding: 10px;
      box-sizing: border-box;
      cursor: pointer;

      .icon-size {
        height: 100%;
        width: 100%;
      }

      .popover-prompt {
        position: absolute;
        right: 10px;
        top: 10px;
      }
    }

    .mode-box:hover {
      background: var(--bgColor1);
    }

    .mode-box:active {
      background: var(--bgColor1);
    }
  }
}
</style>