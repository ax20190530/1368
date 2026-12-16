import { createApp } from "vue";
import App from "./App.vue";
import router from "./router";
import store from "./store";
import ElementPlus from "element-plus";
import "element-plus/dist/index.css";
//element支持国际化
import ElementZhCN from "@/assets/js/zh-cn";

import "@/assets/css/theme-setting.scss";
import "leaflet/dist/leaflet.css";
import "ol/ol.css";

import "@/assets/css/main.scss";
import "@/assets/css/animate.scss";

import SvgIcon from "@/components/SvgIcon/index.vue";
import importAllSvgIcons from "@/components/SvgIcon";

import "vue-virtual-scroller/dist/vue-virtual-scroller.css";
import "element-plus/theme-chalk/dark/css-vars.css";

import createDirective from "@/directive";

//解决chrome warn的问题
// import 'default-passive-events';

const app = createApp(App);
//引入指令
createDirective(app);

window.url = "/api";

window.minio = "/minio";


app.component("svg-icon", SvgIcon);
importAllSvgIcons();

app.use(ElementPlus, {
  locale: ElementZhCN,
});
app.use(store);
app.use(router);
app.mount("#app");
