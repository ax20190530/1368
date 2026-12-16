import {
  getRoleListApi,
  getPermissionApi,
  getUserListApi,
  getPermissionRouteApi,
  getUserLogApi,
  getSystemLogApi,
} from "@/api/HomeViews/MaintenanceViews/UserManager";

export default {
  //数据
  state: {
    permission: [],

    permissionRoute: false,
    modularList: [
      {
        label: "模块一",
        value: 1,
      },
      {
        label: "模块二",
        value: 2,
      },
      {
        label: "模块三",
        value: 3,
      },
    ],
    statusList: [
      {
        label: "状态一",
        value: 1,
      },
      {
        label: "状态二",
        value: 2,
      },
      {
        label: "状态三",
        value: 3,
      },
    ],
    roleTable: {
      tableKey: "roleTable",
      tableName: "角色管理",
      data: [],
      columns: [
        {
          label: "角色名称",
          prop: "name",
        },
        {
          label: "角色信息",
          prop: "details",
        },
        {
          label: "创建时间",
          prop: "createTime",
        },
      ],
    },
    userTable: {
      tableName: "用户管理",
      data: [],
      columns: [
        {
          label: "账户",
          prop: "account",
        },
        {
          label: "用户名",
          prop: "userName",
        },
        {
          label: "详情",
          prop: "details",
        },
        {
          label: "角色",
          prop: "roleName",
        },
        {
          label: "上次登录时间",
          prop: "lastLogin",
        },
        {
          label: "加入时间",
          prop: "createTime",
        },
        {
          label: "修改时间",
          prop: "updateTime",
        },
      ],
    },
    userLogTable: {
      tableName: "操作日志",
      data: [],
      page: {
        pageSize: 20,
        pageNum: 1,
        total: 0,
      },
      columns: [
        {
          label: "创建时间",
          prop: "createTime",
          width: "200",
        },
        {
          label: "操作人",
          prop: "userName",
        },
        {
          label: "工作模式",
          prop: "workingMode",
          filter: "working_mode",
        },
        {
          label: "服务模块",
          prop: "modularId",
        },
        {
          label: "操作内容",
          prop: "operatorDetails",
        },
        {
          label: "任务类型",
          prop: "taskTypeId",
        },
        {
          label: "任务状态",
          prop: "status",
        },
      ],
    },
    systemLogTable: {
      tableName: "系统日志",
      data: [],
      page: {
        pageSize: 20,
        pageNum: 1,
        total: 0,
      },
      columns: [
        {
          label: "创建时间",
          prop: "createTime",
          width: "200",
        },
        {
          label: "服务模块",
          prop: "modular",
          width: "200",
        },
        {
          label: "级别",
          prop: "level",
          width: "80",
        },
        {
          label: "内容",
          prop: "message",
        },
      ],
    },
    userLogEnum: {},
    systemLogEnum: {},
    permissionRouteData: [],
  },
  //可以包含异步操作
  getters: {},
  //唯一可以修改state数据的场所
  mutations: {
    setRoleList(state, data) {
      state.roleTable.data = data;
    },
    setUserList(state, data) {
      state.userTable.data = data;
    },
    setPermission(state, data) {
      state.permission = data;
      // let arr = [];
      // if (data) {
      //     let unfold = function (data) {
      //         data.forEach(item => {
      //             arr.push(item);
      //             if (item.subPermissions.length) {
      //                 unfold(item.subPermissions)
      //             }
      //         })

      //     }
      //     unfold(data);
      //     state.permissionExpand = arr;
      // }
    },
    setPermissionRoute(state, data) {
      state.permissionRoute = data;
      sessionStorage.setItem(
        process.env.VUE_APP_PERMISSION_ROUTE,
        JSON.stringify(data)
      );
    },
    setUserLogList(state, data) {
      state.userLogTable.data = data.records;
      state.userLogTable.page.total = data.total;
    },
    setSystemLogList(state, data) {
      state.systemLogTable.data = data.records;
      state.systemLogTable.page.total = data.total;
    },
    setUserLogEnum(state, data) {
      state.userLogEnum = data;
    },
    setSystemLogEnum(state, data) {
      state.systemLogEnum = data;
    },
    setPermissionRouteData(state, data) {
      state.permissionRouteData = data;
    },
  },
  //对state数据进行计算
  actions: {
    getRoleList({ commit }) {
      getRoleListApi()
        .then((res) => {
          commit("setRoleList", res.data);
        })
        .catch((err) => {
          throw err;
        });
    },
    getUserList({ commit }, nav) {
      getUserListApi()
        .then((res) => {
          commit("setUserList", res.data);
        })
        .catch((err) => {
          throw err;
        });
    },
    getPermission({ commit, state }) {
      getPermissionApi()
        .then((res) => {
          commit("setPermission", res.data);
        })
        .catch((err) => {
          throw err;
        });
    },
    getPermissionRoute({ commit, state, rootState }) {
      return new Promise(function (resolve, reject) {
        getPermissionRouteApi()
          .then((res) => {
            let allRoute = res.data;
            let route = allRoute
              .filter((v) => rootState.userPermission.indexOf(v.id) > -1)
              .map((v) => v.url);
            commit("setPermissionRouteData", allRoute);
            commit("setPermissionRoute", route);
            resolve();
          })
          .catch((err) => reject(err));
      });
    },
    getUserLogList({ commit }, data) {
      getUserLogApi(data)
        .then((res) => {
          commit("setUserLogList", res.data);
        })
        .catch((err) => {
          throw err;
        });
    },
    getSystemLogList({ commit }, data) {
      getSystemLogApi(data)
        .then((res) => {
          commit("setSystemLogList", res.data);
        })
        .catch((err) => {
          throw err;
        });
    },
    async getlogEnum({ commit, state }) {
      let data = await fetch("/json/logEnum.json");
      data.json().then((res) => {
        commit("setUserLogEnum", res.userLog);
        commit("setSystemLogEnum", res.systemLog);
      });
    },
  },
};
