const constantRoutes = [
  {
    path: "/",
    redired: "/login",
    component: () => import("@/views/Index.vue"),
  },
  {
    name: "登录",
    path: "/login",
    component: () => import("@/views/LoginViews/LoginView.vue"),
  },
  {
    name: "主页",
    path: "/home",
    component: () => import("@/views/HomeViews/HomeView.vue"),
    children: [
      {
        name: "态势感知",
        path: "/home/posture/situational",
        component: () =>
          import("@/views/HomeViews/SituationalViews/SituationalView.vue"),
      },
      {
        name: "行动控制",
        path: "/home/action",
        children: [
          {
            name: "生成发射",
            path: "/home/action/makeLaunch",
            component: () =>
              import(
                "@/views/HomeViews/ControlViews/ControlView1/ControlView1.vue"
              ),
          },
          {
            name: "侦察行动",
            path: "/home/action/reconnoitre",
            component: () =>
              import(
                "@/views/HomeViews/ControlViews/ControlView1/ReconnoitreView/PageView.vue"
              ),
          },
          {
            name: "严控管理",
            path: "/home/action/strictControl",
            component: () =>
              import("@/views/HomeViews/ControlViews/ControlView2.vue"),
          },
          {
            name: "任务评估",
            path: "/home/action/train",
            component: () =>
              import("@/views/HomeViews/ControlViews/ControlView3.vue"),
          },
          {
            name: "频谱分析",
            path: "/home/action/signalChart",
            component: () =>
              import("@/components/ChartViews/WidthWaterfall/index.vue"),
          },
          {
            name: "安全参数",
            path: "/home/action/keyManager",
            component: () =>
              import("@/views/HomeViews/ControlViews/keyManager.vue"),
          },
          {
            name: "目标态势",
            path: "/home/action/targetSituation",
            component: () =>
              import(
                "@/views/HomeViews/ControlViews/ControlView1/TaskView1/TargetSituationView.vue"
              ),
          },
        ],
      },
      {
        name: "综合阅览",
        path: "/home/message",
        children: [
          {
            name: "信令阅览",
            path: "/home/message/historySignalling",
            component: () =>
              import("@/views/HomeViews/NewspaperViews/NewspaperView1.vue"),
          },
          {
            name: "报文阅览",
            path: "/home/message/historyMessage",
            component: () =>
              import("@/views/HomeViews/NewspaperViews/NewspaperView2.vue"),
          },
          {
            name: "目标阅览",
            path: "/home/message/targetManager",
            component: () =>
              import("@/views/HomeViews/SituationalViews/targetManager.vue"),
          },
        ],
      },
      {
        name: "运维运控",
        path: "/home/devops",
        children: [
          {
            name: "设备管理",
            path: "/home/devops/device",
            component: () =>
              import(
                "@/views/HomeViews/MaintenanceViews/SystemConfig/index.vue"
              ),
            children: [
              {
                name: "配置",
                path: "/home/devops/device/config",
                component: () =>
                  import(
                    "@/views/HomeViews/MaintenanceViews/SystemConfig/SystemConfigView.vue"
                  ),
              },
              {
                name: "监控",
                path: "/home/devops/device/monitor",
                component: () =>
                  import(
                    "@/views/HomeViews/MaintenanceViews/SystemConfig/SystemMonitorView.vue"
                  ),
              },
              {
                name: "调试",
                path: "/home/devops/device/test",
                component: () =>
                  import(
                    "@/views/HomeViews/MaintenanceViews/SystemConfig/SystemTestView.vue"
                  ),
              },
              {
                name: "数据管理",
                path: "/home/devops/helper/dataManager",
                component: () =>
                  import(
                    "@/views/HomeViews/MaintenanceViews/SystemConfig/SystemDataManager.vue"
                  ),
              },
            ],
          },
          {
            name: "系统管理",
            path: "/home/devops/user",
            component: () =>
              import(
                "@/views/HomeViews/MaintenanceViews/UserManager/Index.vue"
              ),
            children: [
              {
                name: "用户管理",
                path: "/home/devops/user/userManager",
                component: () =>
                  import(
                    "@/views/HomeViews/MaintenanceViews/UserManager/UserManager.vue"
                  ),
              },
              {
                name: "角色管理",
                path: "/home/devops/user/roleManager",
                component: () =>
                  import(
                    "@/views/HomeViews/MaintenanceViews/UserManager/RoleManager.vue"
                  ),
              },
              {
                name: "操作日志",
                path: "/home/devops/user/optionLog",
                component: () =>
                  import(
                    "@/views/HomeViews/MaintenanceViews/UserManager/OptionLog.vue"
                  ),
              },
            ],
          },
          {
            name: "帮助",
            path: "/home/devops/helper",
            component: () =>
              import(
                "@/views/HomeViews/MaintenanceViews/HelperManager/Index.vue"
              ),
            children: [
              {
                name: "设备组成",
                path: "/home/devops/helper/deviceCompose",
                component: () =>
                  import(
                    "@/views/HomeViews/MaintenanceViews/HelperManager/DeviceCompose.vue"
                  ),
              },
              {
                name: "设备的工作模式",
                path: "/home/devops/helper/deviceMode",
                component: () =>
                  import(
                    "@/views/HomeViews/MaintenanceViews/HelperManager/DeviceMode.vue"
                  ),
              },
              {
                name: "使用说明",
                path: "/home/devops/helper/deviceExplain",
                component: () =>
                  import(
                    "@/views/HomeViews/MaintenanceViews/HelperManager/DeviceExplain.vue"
                  ),
              },
              {
                name: "编辑文本",
                path: "/home/devops/helper/editor",
                component: () =>
                  import(
                    "@/views/HomeViews/MaintenanceViews/HelperManager/TinyUpdater.vue"
                  ),
              },
            ],
          },
        ],
      },
    ],
  },
  {
    name: "加载中",
    path: "/loading",
    component: () => import("@/views/LoginViews/Loading.vue"),
  },
];

export default constantRoutes;
