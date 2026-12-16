import { createStore } from "vuex";
import UserManager from "./MaintenanceViews/UserManager";
import {
  getUserPermissionApi,
  getUserApi,
} from "@/api/HomeViews/MaintenanceViews/UserManager";
import { getDeviceLocation } from "@/api/HomeViews/SituationalViews/SituationalViews1";
import SystemConfig from "./MaintenanceViews/SystemConfig";
import WebsocketData from "./WebsocketView/WebsocketData";
import ControlView1 from "@/store/ControlViews/ControlView1";
import SituationConfig from "@/store/SituationalViews/SituationConfig.js";
import * as turf from "@turf/turf";

export default createStore({
  //数据
  state: {
    userPermission: [],
    userState: {},
    userDetail: {},
    citys: [],
    city: {},
    deviceLocation: {}, //设备位置
    sysConfig: {},
    formFilter: {},
  },
  //可以包含异步操作
  getters: {},
  //唯一可以修改state数据的场所
  mutations: {
    setFormFilter(state, data) {
      state.formFilter = data || {};
    },
    setUserPermission(state, data) {
      state.userPermission = data;
    },
    setUserState(state, data) {
      state.userState = data;
    },
    setUserDetail(state, data) {
      state.userDetail = data;
    },
    setCitys(state, data) {
      state.citys = data;
    },
    setCity(state, data) {
      //根据经纬度算出城市
      let point = turf.point([data.longitude, data.latitude]);
      // let city = {}
      let obj = {};
      state.citys.forEach((city) => {
        let range = city.geometry;
        range.coordinates.forEach((c) => {
          if (c[0].length > 4) {
            let polygon = turf.polygon(c);
            if (turf.booleanPointInPolygon(point, polygon)) {
              obj = city;
            }
          }
        });
      });
      state.city = obj;
    },
    setDeviceLocation(state, data) {
      state.deviceLocation = data || {};
    },
    setSysConfig(state, data) {
      state.sysConfig = data;
    },
  },
  //对state数据进行计算
  actions: {
    getUser({ commit }, data) {
      return new Promise(function (resolve, reject) {
        getUserApi(data)
          .then((res) => {
            commit("setUserDetail", res.data);
            resolve();
          })
          .catch((err) => reject(err));
      });
    },
    getUserPermission({ commit }, data) {
      return new Promise(function (resolve, reject) {
        getUserPermissionApi(data)
          .then((res) => {
            commit("setUserState", res.data);
            commit("setUserPermission", res.data.permissionIds || []);
            resolve();
          })
          .catch((err) => reject(err));
      });
    },
    getCityJSON({ commit }, data) {
      return new Promise(async function (resolve, reject) {
        let data = await fetch("/json/citys.json");
        data
          .json()
          .then((res) => {
            commit("setCitys", res.features);
            resolve();
          })
          .catch((err) => reject(err));
      });
    },
    getPosition({ commit }, data) {
      return new Promise(function (resolve, reject) {
        getDeviceLocation(data)
          .then((res) => {
            if (res.data) {
              commit("setCity", res.data);
              commit("setDeviceLocation", res.data);
            }
            resolve();
          })
          .catch((err) => reject(err));
      });
    },
    getSysJsonConfig({ commit }, data) {
      return new Promise(async function (resolve, reject) {
        let data = await fetch("/config/web.json");
        data
          .json()
          .then((res) => {
            commit("setSysConfig", res);
            // 地图全局地址服务路径
            window.apiConfig = {
              mapUrlV: `http://${
                res.mapAddressIp || window.location.hostname
              }:7050/v10`,
              mapUrlS: `http://${
                res.mapAddressIp || window.location.hostname
              }:7050/s10`,
            };

            resolve();
          })
          .catch((err) => reject(err));
      });
    },
  },
  //模块化管理store（仓库）
  modules: {
    userManager: UserManager,
    systemConfig: SystemConfig,
    websocketData: WebsocketData,
    controlView1: ControlView1,
    situationConfig: SituationConfig,
  },
});
