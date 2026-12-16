import { isTimeout, mergeObjects, strTimeToYMDHms } from "@/utils/commonUtil";
import {
  getKafkaRunnerStatus,
  getSystemListApi,
} from "@/api/HomeViews/ControlViews/ControlViews1";
import { isEmptyArray } from "@/utils/ChecksUtils";

export default {
  //数据
  state: {
    sysStatus: {}, //服务器状态
    localDate: "", //服务器时间
    localTimeStamp: "", //服务器时间戳
    utcDate: "", //UTC时间
    signalList: [], //信令列表
    systemList: [], //系统信令列表
    targetList: [], //目标列表
    messageList: [], //报文列表
    channelList: [], //0x61
    narrowFreqInfoData: null, //窄点信息
    powerAmplifierInfo: "", //0x6B
    spotBeamControl: {}, //0x210
    attackChannel: [], //0x211
    targetUnitList: {},
    batData: {}, //0x1111
  },
  //可以包含异步操作
  getters: {},
  //唯一可以修改state数据的场所
  mutations: {
    setSysStatus(state, data) {
      state.sysStatus = data || {};
    },
    setPowerAmplifierInfo(state, data) {
      state.powerAmplifierInfo = data || "";
    },
    setAttackChannel(state, data) {
      state.attackChannel = data || [];
    },
    setSpotBeamControl(state, data) {
      state.spotBeamControl = data || {};
    },
    setLocalDate(state, data) {
      state.localDate = data?.date || "";
      state.localTimeStamp = data?.timeStamp || "";
    },
    setControlChannelData(state, data) {
      const { channelList, utcDate } = data;
      if (channelList.length) {
        state.channelList = channelList;
      }
      state.utcDate = strTimeToYMDHms(utcDate) || "";
    },
    setNarrowFreqInfo(state, data) {
      state.narrowFreqInfoData = data;
    },
    setSignalData(state, data) {
      data = data || [];
      if (isEmptyArray(data)) return;
      let list = [...data, ...state.signalList];
      state.signalList = list.filter(
        (item) => !isTimeout(state.localDate, item?.createTime, 5)
      );
      if (state.signalList.length >= 2000)
        state.signalList = state.signalList.splice(0, 2000);
    },
    setSystemList(state, data) {
      state.systemList = data || [];
    },
    setSystemData(state, data) {
      data = data || [];
      if (isEmptyArray(data)) return;
      state.systemList = [...data, ...state.systemList];
      if (state.systemList.length >= 2000)
        state.systemList = state.systemList.splice(0, 2000);
    },
    setTargetData(state, data) {
      data = data || [];
      if (isEmptyArray(data)) return;
      const list = state.targetList || [];
      data.forEach((item) => {
        if (!item) return;
        const { imsi, userId } = item;
        if (imsi) {
          // const uIndex = list.findIndex(item => item?.userId === userId)
          // if (uIndex !== -1) {
          //     const target = list[uIndex]
          //     list[uIndex] = mergeObjects(target, item)
          //     return;
          // }
          const index = list.findIndex((item) => item?.imsi === imsi);
          if (index !== -1) {
            const target = list[index];
            list[index] = mergeObjects(target, item);
          } else state.targetList.unshift(item);
        } else {
          const index = list.findIndex((item) => item?.userId === userId);
          if (index !== -1) {
            const target = list[index];
            list[index] = mergeObjects(target, item);
          } else state.targetList.unshift(item);
        }
      });
      state.targetList = list.filter(
        (item) => !isTimeout(state.localDate, item?.createTime, 30)
      );
      if (state.targetList.length >= 2000)
        state.targetList = state.targetList.splice(0, 2000);
    },
    setTargetList(state, data) {
      state.targetList = data;
    },
    setTargetUnitList(state, data) {
      state.targetUnitList = data;
    },
    setMessageList(state, data) {
      state.messageList = data || [];
    },
    setBatData(state, data) {
      state.batData = data || {};
    },
  },
  //对state数据进行计算
  actions: {
    getSystemList({ commit }) {
      return new Promise((resolve) => {
        getSystemListApi()
          .then((res) => {
            const data = res?.data;
            commit("setSystemList", data);
            resolve(data);
          })
          .catch(() => {
            commit("setSystemList", []);
            resolve();
          });
      });
    },
  },
  //模块化管理store（仓库）
  modules: {},
};
