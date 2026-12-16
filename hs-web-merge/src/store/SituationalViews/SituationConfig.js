import {getSpotBeamUserCountApi} from "@/api/HomeViews/SituationalViews/SituationalViews1.js"

export default {
    state: {
        spotBeamUserCount: []
    },
    //可以包含异步操作
    getters: {},
    //唯一可以修改state数据的场所
    mutations: {
        setSpotBeamUserCount(state, data) {
            state.spotBeamUserCount = data;
        },
    },
    //对state数据进行计算
    actions: {
        getSpotBeamUserCount({commit}, data) {
            getSpotBeamUserCountApi(data).then(res => {
                if (res.data) {
                    commit('setSpotBeamUserCount', res.data);
                }
            }).catch(err => {
                throw err;
            })
        },
    }
}
