import {
    getCollectDataStatus,
    getBearTypeListApi,
    getSendDataByBearTypeStatusApi,
    getFPGAProcessApi,
    getDeviceStatusApi,
    getChipStatusApi,
    getwarnListApi,
    getServiceStatusApi,
    getFileListByBearTypeApi,
    getBasicConfigApi,
    getHelpInfoListByKeyWordApi,
    selectFPGAProcessInfoVOListApi,
    getSysConfigApi,
    getTrainingModeApi,
    getDataManageTimeConfigApi,
    getKeyListApi,
    selectUserStatusApi,
    backupsTaskListApi,
    getBackupFileUrlApi,
    getSatelliteListApi,
    getSignalChainStatusApi, getFleetAntennaStatusApi, getSpotBeamControlModeApi, getADDAInfoApi
} from '@/api/HomeViews/MaintenanceViews/SystemConfig';

export default {
    //数据
    state: {
        backupsTaskStatus: 0,
        tinyEl: '',
        menuList: [{
            label: '设备组成',
            value: 'deviceCompose',
            icon: 'shebeizucheng',
        }, {
            label: '工作模式',
            value: 'deviceMode',
            icon: 'gongzuomoshi',
        }, {
            label: '使用说明',
            value: 'deviceExplain',
            icon: 'shiyongshuoming',
        }],
        collectDataList: [],
        collectDataIndex: 0,
        collectColorList: ['#FFB6C1', '#CCCCFF', '#CCFFCC', '#75c9e5', '#e3d484', '#E0FFFF', '#FFE4E1', '#FFFF66'],
        bearForward: [],
        bearReverse: [],
        bearTypeStatus: {},
        deviceStatus: {
            workStationDetail: [{
                label: '网口',
                value: 'networkInfoList',
                list: [],
                icon: 'wangkou',
                all: 0,
                unUse: 0,
                x: 110,
                y: 50
            }, {
                value: 'memInfo',
                label: '内存',
                list: [],
                icon: 'neicun',
                all: 0,
                unUse: 0,
                x: 110,
                y: 53
            }, {
                value: 'cpuInfoList',
                label: 'CPU',
                list: [],
                icon: 'cpu',
                use: 0,
                unUse: 0,
                x: 110,
                y: 56
            }, {
                value: 'diskInfoList',
                label: '磁盘',
                icon: 'cipan',
                all: 0,
                unUse: 0,
                list: [],
                x: 110,
                y: 59
            }],
            cpuDetails: {}
        },
        chipStatus: [{
            chipId: 'D2000',
            voltage: 80,
        }, {
            chipId: 'VU13P',
            voltage: 80,
        }, {
            chipId: '7045',
            voltage: 80,
        },],
        serviceNameList: {
            Others: '其他模式',
            OTHERS: '其他模块',
            BGAN_FPGA: 'FPGA 载荷',
            BGAN_SIGNAL_DECODE: ' 信令解析',
            BganSignalDecode: '信令解析',
            MAINTENANCE: '运维运控',
            Maintenance: '运维运控',
            BGAN_ATTACK: '装填瞄准',
            Attack: '装填瞄准',
            BGAN_DC_MANAGEMENT: '显控后台管理',
            DC_MANAGEMENT: '显控后台管理',
            DATA_RESTORE: '信息还原模块',
            DATA_EVALUATION: '评估',
            WEAPON_TASK_MANAGER: '哨位软件',
            SIGNAL_CHAIN: '信号链路',
            CHIP_INFO: 'FPGA 载荷',
            POWER_AMPLIFIER: '功放'
        },
        serviceStatusList: {
            UNKNOWN: '未知',
            RUN_STATUS: '运行中',
            STOP_STATUS: '停止',
            RESETTING_STATUS: '重启中',
            INIT_STATUS: '初始化',
            STOPPING_STATUS: '停止中'
        },
        warnList: [],
        serviceStatus: [],
        signalChainStatus: [],
        ADDAInfo: '',
        fleetAntennaStatus: [],
        fileListByBearType: [],
        imgList1: [{
            x: 32,
            y: 87,
            width: 50,
            height: 50,
            value: 'banzi',
            imgType: 'png',
            style: 'transform:matrix3d(1, 0, 0, 0, 0, 0.5, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1)'
        }],
        imgList2: [{
            x: 32,
            y: 87,
            width: 50,
            height: 50,
            value: 'banzi',
            imgType: 'png',
            style: 'transform:matrix3d(1, 0, 0, 0, 0, 0.5, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1)'
        }, {
            x: 50,
            y: 31,
            width: 12,
            height: 18,
            value: 't-fenliu',
            imgType: 'jpeg',
        }],
        imgList3: [{
            x: 32,
            y: 87,
            width: 50,
            height: 50,
            value: 'banzi',
            imgType: 'png',
            style: 'transform:matrix3d(1, 0, 0, 0, 0, 0.5, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1)'
        }],
        svgList2: [{
            y: 38.5,
            x: 42,
            width: 4,
            height: 17,
            value: 5,
            rotate: 140
        }, {
            x: 14,
            y: 10,
            width: 12,
            height: 12,
            rotate: 0,
            value: 9
        }, {
            x: 28,
            y: 16.5,
            width: 18,
            height: 18,
            value: 12,
            id: 0
        }, {
            x: 24,
            y: 8.5,
            width: 4,
            height: 4,
            value: 'antenna',
            id: 0
        }, {
            x: 81,
            y: 6,
            width: 18,
            height: 18,
            value: 3
        }, {
            y: 39.2,
            x: 53.3,
            width: 4,
            height: 12,
            value: 4
        }, {
            y: 32.5,
            x: 44.8,
            width: 4,
            height: 12,
            value: 4,
            rotate: 90
        }, {
            y: 32.5,
            x: 61,
            width: 4,
            height: 12,
            value: 4,
            rotate: 90
        }, {
            y: 36.5,
            x: 68,
            width: 4,
            height: 17,
            value: 5,
            rotate: 40
        }, {
            x: 80,
            y: 27.5,
            height: 50,
            width: 4,
            value: 5,
            rotate: 85
        }, {
            x: 90,
            y: 48,
            width: 18,
            value: 8,
        }, {
            x: 23,
            y: 30,
            width: 18,
            height: 18,
            value: 11,
            id: 0,
        }, {
            x: 37,
            y: 35,
            width: 4,
            height: 4,
            value: 'setting',
            id: 0
        }, {
            x: 68,
            y: 30,
            width: 18,
            height: 18,
            value: 11,
            id: 1,
        }, {
            x: 82.5,
            y: 35,
            width: 4,
            height: 4,
            value: 'setting',
            id: 1
        }, {
            x: 10,
            y: 42.5,
            width: 8,
            height: 18,
            value: 'gps'
        }],
        svgLineList2: [{
            point: '20,17 20,38 22,38',
            color: '#00f900'
        }, {
            point: '90,24.5 90,39 87,39',
            color: '#00f900'
        }, {
            point: '87,38  89,38, 89,25',
            color: '#ff3939'
        }, {
            point: '20,52 43,52'
        }],
        svgTextList2: [{
            x: 16.5,
            y: 11,
            width: 5,
            height: 0,
            size: 1.5,
            text: '船载天线',
            fill: '#fff'
        }, {
            x: 0,
            y: 27,
            width: 5,
            height: 0,
            size: 1.5,
            text: '收1518MHMHz~1559MHz',
            fill: '#00f900'
        }, {
            x: 40,
            y: 8,
            width: 5,
            height: 0,
            size: 3.5,
            text: '系统信号生成模式',
            fill: '#fff'
        }, {
            x: 96,
            y: 15,
            width: 5,
            height: 0,
            size: 1.5,
            text: '全向收发天线',
            fill: '#fff'
        }, {
            x: 92,
            y: 18,
            width: 5,
            height: 0,
            size: 1.5,
            text: '(便携式射波卫星收发天线)',
            fill: '#fff'
        }, {
            x: 53,
            y: 47,
            width: 5,
            height: 0,
            size: 1.5,
            text: '集束电缆',
            fill: '#fff'
        }, {
            x: 65,
            y: 45,
            width: 5,
            height: 0,
            size: 1.5,
            text: '网线',
            fill: '#fff'
        }, {
            x: 44,
            y: 45,
            width: 5,
            height: 0,
            size: 1.5,
            text: '网线',
            fill: '#fff'
        }, {
            x: 95,
            y: 46,
            width: 5,
            height: 0,
            size: 1.5,
            text: '军用加固笔记本',
            fill: '#fff'
        }, {
            x: 91,
            y: 27,
            width: 5,
            height: 0,
            size: 1.5,
            text: '收1626.5MHz ~ 1675MHz',
            fill: '#00f900'
        }, {
            x: 91,
            y: 29,
            width: 5,
            height: 0,
            size: 1.5,
            text: '发1518MHz ~ 1559MHz',
            fill: '#ff3939'
        }, {
            x: 51,
            y: 51,
            width: 5,
            height: 0,
            size: 1.5,
            text: '收发设备主机',
            fill: '#fff'
        }, {
            x: 32,
            y: 38,
            width: 5,
            height: 0,
            size: 1.5,
            text: '功放',
            id: 0,
            fill: '#fff'
        }, {
            x: 77.5,
            y: 38,
            width: 5,
            height: 0,
            size: 1.5,
            text: '功放',
            fill: '#fff',
            id: 1,
        }, {
            x: 19,
            y: 17,
            width: 5,
            height: 0,
            size: 1.5,
            text: '天线',
            fill: '#fff',
            id: 0,
        }, {
            x: 80,
            y: 50,
            width: 5,
            height: 0,
            size: 1.5,
            text: '网线',
            fill: '#fff'
        }, {
            x: 12,
            y: 59,
            width: 5,
            height: 0,
            size: 1.5,
            text: 'GPS',
            fill: '#fff'
        }],
        svgList1: [
            {
                x: 12,
                y: 10,
                width: 12,
                height: 12,
                rotate: 45,
                value: 2
            }, {
                x: 81,
                y: 6,
                width: 18,
                height: 18,
                value: 3
            }, {
                y: 39.2,
                x: 48,
                width: 4,
                height: 12,
                value: 4
            }, {
                y: 40.2,
                x: 58,
                width: 4,
                height: 13,
                value: 5
            }, {
                x: 80,
                y: 27.5,
                height: 50,
                width: 4,
                value: 5,
                rotate: 85
            }, {
                x: 90,
                y: 48,
                width: 18,
                value: 8,
            }, {
                x: 46,
                y: 30,
                width: 18,
                height: 18,
                value: 11,
                id: 0
            }, {
                x: 58,
                y: 35,
                width: 4,
                height: 4,
                value: 'setting',
                id: 0
            }, {
                x: 10,
                y: 42.5,
                width: 8,
                height: 18,
                value: 'gps'
            }],
        svgLineList1: [
            {
                point: '20,17 20,38 45,38',
                color: '#00f900'
            }, {
                point: '90,24.5 90,38 65,38',
                color: '#00f900'
            }, {
                point: '46,37 21,37 21,17',
                color: '#ff3939'
            }, {
                point: '20,52 43,52'
            }],
        svgTextList1: [
            {
                x: 9,
                y: 10,
                width: 5,
                height: 0,
                size: 1.5,
                text: '便携式收发天线',
                fill: '#fff'
            }, {
                x: 0,
                y: 27,
                width: 5,
                height: 0,
                size: 1.5,
                text: '收1518MHMHz~1559MHz',
                fill: '#00f900'
            }, {
                x: 40,
                y: 10,
                width: 5,
                height: 0,
                size: 3.5,
                text: '返向链路信号生成模式',
                fill: '#fff'
            }, {
                x: 96,
                y: 15,
                width: 5,
                height: 0,
                size: 1.5,
                text: '全向接收天线',
                fill: '#fff'
            }, {
                x: 43,
                y: 45,
                width: 5,
                height: 0,
                size: 1.5,
                text: '集束电缆',
                fill: '#fff'
            }, {
                x: 61,
                y: 45,
                width: 5,
                height: 0,
                size: 1.5,
                text: '网线',
                fill: '#fff'
            }, {
                x: 95,
                y: 46,
                width: 5,
                height: 0,
                size: 1.5,
                text: '军用加固笔记本',
                fill: '#fff'
            }, {
                x: 91,
                y: 27,
                width: 5,
                height: 0,
                size: 1.5,
                text: '收1626.5MHz ~ 1675MHz',
                fill: '#00f900'
            }, {
                x: 0,
                y: 30,
                width: 5,
                height: 0,
                size: 1.5,
                text: '发 1626.5MHz~1675MHz',
                fill: '#ff3939'
            }, {
                x: 51,
                y: 51,
                width: 5,
                height: 0,
                size: 1.5,
                text: '收发设备主机',
                fill: '#fff'
            }, {
                x: 53.4,
                y: 38,
                width: 5,
                height: 0,
                size: 1.5,
                text: '功放',
                fill: '#fff',
                id: 0
            }, {
                x: 80,
                y: 50,
                width: 5,
                height: 0,
                size: 1.5,
                text: '网线',
                fill: '#fff'
            }, {
                x: 12,
                y: 59,
                width: 5,
                height: 0,
                size: 1.5,
                text: 'GPS',
                fill: '#fff'
            }],
        svgList3: [{
            x: 12,
            y: 10,
            width: 12,
            height: 12,
            rotate: 45,
            value: 2
        }, {
            x: 81,
            y: 6,
            width: 18,
            height: 18,
            value: 3
        }, {
            y: 39.2,
            x: 48,
            width: 4,
            height: 12,
            value: 4
        }, {
            y: 40.2,
            x: 58,
            width: 4,
            height: 13,
            value: 5
        }, {
            x: 80,
            y: 27.5,
            height: 50,
            width: 4,
            value: 5,
            rotate: 85
        }, {
            x: 90,
            y: 48,
            width: 18,
            value: 8,
        }, {
            x: 46,
            y: 30,
            width: 18,
            height: 18,
            value: 11,
            id: 0
        }, {
            x: 57,
            y: 35,
            width: 4,
            height: 4,
            value: 'setting',
            id: 0
        }, {
            x: 10,
            y: 42.5,
            width: 8,
            height: 18,
            value: 'gps'
        }],
        svgLineList3: [{
            point: '20,17 20,38 45,38',
            color: '#00f900'
        }, {
            point: '90,24.5 90,38 65,38',
            color: '#00f900'
        }, {
            point: '46,37 21,37 21,17',
            color: '#ff3939'
        }, {
            point: '20,52 43,52'
        }],
        svgTextList3: [{
            x: 9,
            y: 10,
            width: 5,
            height: 0,
            size: 1.5,
            text: '便携式收发天线',
            fill: '#fff'
        }, {
            x: 0,
            y: 27,
            width: 5,
            height: 0,
            size: 1.5,
            text: '收1518MHMHz~1559MHz',
            fill: '#00f900'
        }, {
            x: 40,
            y: 10,
            width: 5,
            height: 0,
            size: 3.5,
            text: '终端信号生成模式',
            fill: '#fff'
        }, {
            x: 96,
            y: 15,
            width: 5,
            height: 0,
            size: 1.5,
            text: '全向接收天线',
            fill: '#fff'
        }, {
            x: 43,
            y: 45,
            width: 5,
            height: 0,
            size: 1.5,
            text: '集束电缆',
            fill: '#fff'
        }, {
            x: 61,
            y: 45,
            width: 5,
            height: 0,
            size: 1.5,
            text: '网线',
            fill: '#fff'
        }, {
            x: 95,
            y: 46,
            width: 5,
            height: 0,
            size: 1.5,
            text: '军用加固笔记本',
            fill: '#fff'
        }, {
            x: 91,
            y: 27,
            width: 5,
            height: 0,
            size: 1.5,
            text: '收1626.5MHz ~ 1675MHz',
            fill: '#00f900'
        }, {
            x: 0,
            y: 30,
            width: 5,
            height: 0,
            size: 1.5,
            text: '发 1626.5MHz~1675MHz',
            fill: '#ff3939'
        }, {
            x: 51,
            y: 51,
            width: 5,
            height: 0,
            size: 1.5,
            text: '收发设备主机',
            fill: '#fff'
        }, {
            x: 53.4,
            y: 38,
            width: 5,
            height: 0,
            size: 1.5,
            text: '功放',
            fill: '#fff',
            id: 0
        }, {
            x: 80,
            y: 50,
            width: 5,
            height: 0,
            size: 1.5,
            text: '网线',
            fill: '#fff'
        }, {
            x: 12,
            y: 59,
            width: 5,
            height: 0,
            size: 1.5,
            text: 'GPS',
            fill: '#fff'
        }],
        basicConfig: {},
        collectState: {},
        updateUrl: '',
        updateData: {},
        ExlainList: {
            nav: {
                total: 0,
                pageSize: 20,
                pageNum: 1
            },
            list: []
        },
        helperLogList: [],
        modelList: [],
        selectFPGAProcessInfoVOList: [],
        workingModeList: {
            1: {
                code: 'Ⅰ型',
                label: '返向链路信号生成模式'
            },
            2: {
                code: 'Ⅱ型',
                label: '系统信号生成模式'
            },
            3: {
                code: 'Ⅲ型',
                label: '终端信号生成模式'
            },
            4: {
                code: '侦察行动',
                label: '侦察行动'
            }
        },
        trainingMode: null,
        spotBeamControlMode: null,
        dataManageTimeConfig: {},
        keyList: [],
        selectUserStatus: [],
        backupsTaskNav: {
            pageNum: 1,
            pageSize: 20,
            layout: 'total,prev,pager,next',
            total: 0
        },
        backupsTaskData: [],
        backupFileUrl: {},
        satelliteList: [],
        loadFPGAStatus: false
    },
    //可以包含异步操作
    getters: {},
    //唯一可以修改state数据的场所
    mutations: {
        setBackupsTaskStatus(state) {
            state.backupsTaskStatus++
        },
        setCollectDataList(state, data) {
            if (!data.channelList) {
                state.collectDataList = [];
                return;
            }
            let filterKey = ['RetSBB', 'RetHDR', 'FFT'];
            data.list = data.channelList.filter(v => filterKey.indexOf(v.type) < 0);
            state.collectDataList = data;
        },
        setCollectDataIndex(state, data) {
            state.collectDataIndex = data;
        },
        setBearTypeList(state, data) {
            state.bearForward = [];
            state.bearReverse = [];
            data.forEach(item => {
                item.label = item.bearName;
                item.value = item.bearId;
                if (item.bearName && item.bearName[0] === 'F') {
                    state.bearForward.push(item);
                } else {
                    state.bearReverse.push(item);
                }
            })
        },
        setSendDataByBearTypeStatus(state, data) {
            state.bearTypeStatus = data;
        },
        setDeviceStatus(state, data) {
            //工作站的数据
            let workStation = data.SG_STATION;

            for (let ws in workStation) {
                state.deviceStatus.workStationDetail.forEach(dws => {
                    if (dws.value === ws) {
                        if (ws == 'cpuInfoList') {
                            dws.unUse = `${(workStation[ws][0].idleRate * 100).toFixed(2)}%`;
                            dws.use = `${((1 - workStation[ws][0].idleRate) * 100).toFixed(2)}%`;
                        }
                        if (ws === 'diskInfoList') {
                            dws.all = 0;
                            dws.unUse = 0;
                            workStation[ws].forEach(disk => {
                                dws.all += disk.diskSize;
                                dws.unUse += disk.availableSize;
                            })
                        }
                        if (ws == 'memInfo') {
                            dws.all = workStation[ws].totalSize;
                            dws.unUse = workStation[ws].availableSize;
                        }
                        dws.list = workStation[ws];
                    }
                })
            }
            if (data.D2000Info && data.D2000Info.cpuInfoList) {
                state.deviceStatus.cpuDetails = data.D2000Info;

                state.deviceStatus.cpuDetails.networkInfoList = data.D2000Info.networkInfoList;
                if (data.D2000Info.cpuInfoList.length > 0) state.deviceStatus.cpuDetails.cpuAverage = 100 - (data.D2000Info.cpuInfoList.map((v) => v?.idleRate).reduce(function (prev, cur) {
                    return prev + cur;
                }) / 8);
            }

            state.updateTime = new Date();
        },

        setChipStatus(state, data) {
            state.chipStatus = data;
        },
        setwarnList(state, data) {
            state.warnList = data;
        },
        setServiceStatus(state, data) {
            let arr = [];
            for (let key in data) {
                arr.push({
                    label: key,
                    ...data[key]
                })
            }
            ;
            state.serviceStatus = arr;
        },
        setSignalChainStatus(state, data) {
            state.signalChainStatus = data || [];
        },
        setADDAInfo(state, data) {
            state.ADDAInfo = data || '';
        },
        setFleetAntennaStatus(state, data) {
            state.fleetAntennaStatus = data || [];
        },
        setFileListByBearType(state, data) {
            state.fileListByBearType = data.map(item => {
                item.data = JSON.parse(item.data);
                return item;
            });
        },
        setBasicConfig(state, data) {
            state.basicConfig = data;
        },
        setCollectDataStatus(state, data) {
            state.collectState = data;
        },
        setUpdateUrl(state, data) {
            state.updateUrl = data;
        },
        setUpdateData(state, data) {
            !data.content && (data.content = '');
            !data.details && (data.details = '');
            state.updateData = data;
        },
        setHelperExlainList(state, data) {
            state.ExlainList.nav = {
                total: data.total,
                pageSize: data.size,
                pageNum: data.current
            };
            state.ExlainList.list = data.records;
        },
        setHelperLogList(state, data) {
            state.helperLogList = data.map(item => {
                item.details = item.details.replaceAll('\n', '<br/>')
                return item;
            });
        },
        setModelList(state, data) {
            state.modelList = data.map(item => {
                item.details = item.details.replaceAll('\n', '<br/>')
                item.img = '/img/workmode.png';
                item.imgList = ['/img/workmode.png'];
                return item;
            });
        },
        setSelectFPGAProcessInfoVOList(state, data) {
            state.selectFPGAProcessInfoVOList = data || [];
        },
        setTrainingMode(state, data) {
            state.trainingMode = data === 1 ? true : false;
        },
        setSpotBeamControlMode(state, data) {
            state.spotBeamControlMode = data === 1 ? true : false;
        },
        setDataManageTimeConfig(state, data) {
            state.dataManageTimeConfig = data;
        },
        setKeyList(state, data) {
            state.keyList = data;
        },
        setSelectUserStatus(state, data) {
            state.selectUserStatus = data;
        },
        setBackupsTaskNav(state, data) {
            // state.backupsTaskData.nav.total = data.total;
            state.backupsTaskNav.total = data.total;
            // state.backupsTaskData = {
            //     nav: nav,
            //     data: data.records
            // };
        },
        setBackupsTaskList(state, data) {
            // state.backupsTaskData.nav.total = data.total;
            state.backupsTaskData = data;
            // state.backupsTaskData = {
            //     nav: nav,
            //     data: data.records
            // };
        },
        setBackupFileUrl(state, data) {
            state.backupFileUrl = data;
        },
        setSatelliteList(state, data) {
            state.satelliteList = data;
        },
        setLoadFPGAStatus(state, data) {
            state.loadFPGAStatus = data;
        },
    },
    //对state数据进行计算
    actions: {
        getFPGAProcess({commit}) {
            return new Promise(function (resolve, reject) {
                getFPGAProcessApi().then(res => {
                    commit('setCollectDataList', res.data);
                    resolve();
                }).catch(err => {
                    reject();
                    throw err;
                })
            })
        },
        getBearTypeList({commit}) {
            return new Promise(function (resolve, reject) {
                getBearTypeListApi().then(res => {
                    commit('setBearTypeList', res.data);
                    resolve();
                }).catch(err => {
                    reject();
                    throw err;
                })
            })
        },

        getSendDataByBearTypeStatus({commit}) {
            return new Promise(function (resolve, reject) {
                getSendDataByBearTypeStatusApi().then(res => {
                    commit('setSendDataByBearTypeStatus', res.data);
                    resolve();
                }).catch(err => {
                    reject();
                    throw err;
                })
            })
        },
        getDeviceStatus({commit}) {
            getDeviceStatusApi().then(res => {
                commit('setDeviceStatus', res.data);
            }).catch(err => {
                throw err;
            })
        },
        getChipStatus({commit}) {
            getChipStatusApi().then(res => {
                commit('setChipStatus', res.data);
            }).catch(err => {
                throw err;
            })
        },
        getwarnList({commit}) {
            getwarnListApi({
                level: ["WARN", "ERROR"],
                pageNum: 0,
                pageSize: 20,
            }).then(res => {
                commit('setwarnList', res.data.records);
            }).catch(err => {
                throw err;
            })
        },
        getServiceStatus({commit}) {
            getServiceStatusApi().then(res => {
                commit('setServiceStatus', res.data);
            }).catch(err => {
                throw err;
            })
        },
        getSignalChainStatus({commit}) {
            getSignalChainStatusApi().then(res => {
                commit('setSignalChainStatus', res.data);
            }).catch(err => {
                throw err;
            })
        },
        getADDAInfo({commit}){
            getADDAInfoApi().then(res => {
                commit('setADDAInfo', res.data);
            }).catch(err => {
                throw err;
            })
        },
        getFleetAntennaStatus({commit}) {
            getFleetAntennaStatusApi().then(res => {
                commit('setFleetAntennaStatus', res.data);
            }).catch(err => {
                throw err;
            })
        },
        getFileListByBearType({commit}, data) {
            getFileListByBearTypeApi(data).then(res => {
                commit('setFileListByBearType', res.data);
            }).catch(err => {
                throw err;
            })
        },
        getBasicConfig({commit}) {
            return new Promise((resolve, reject) => {
                getBasicConfigApi().then(res => {
                    commit('setBasicConfig', res.data);
                    resolve();
                }).catch(err => {
                    reject();
                    throw err;
                })
            })
        },
        getWorkingMode() {
            return new Promise((resolve) => {
                getBasicConfigApi().then(res => {
                    resolve(res?.data)
                }).catch(() => {
                    resolve('')
                })
            })
        },
        getCollectDataStatus({commit}) {
            getCollectDataStatus().then(res => {
                commit('setCollectDataStatus', res.data);
            }).catch(err => {
                throw err;
            })
        },
        getSelectFPGAProcessInfoVOList({commit}) {

            return new Promise(function (resolve, reject) {
                selectFPGAProcessInfoVOListApi().then(res => {
                    commit('setSelectFPGAProcessInfoVOList', res.data);
                    commit('setCollectDataIndex', 0);
                    if (res.data && res.data.length) {
                        res.data.map((item, index) => {
                            //从列表中找出已启用的数据
                            if (item.isUse) {
                                commit('setCollectDataList', JSON.parse(item.fpgaProcessInfo));
                                commit('setCollectDataIndex', index);
                            }
                        })
                    }
                    resolve(res.data);
                }).catch(err => {
                    throw err;
                })
            })
        },
        getHelpInfoListByKeyWord({commit}, data) {
            getHelpInfoListByKeyWordApi({
                infoType: 0,
                pageNum: 1,
                pageSize: 10000
            }).then(res => {
                if (res.data) {
                    commit('setHelperLogList', res.data.records);
                }
            }).catch(err => {
                throw err;
            })
        },
        getHelpExlainListByKeyWord({commit}, data) {
            getHelpInfoListByKeyWordApi(data).then(res => {
                if (res.data) {
                    commit('setHelperExlainList', res.data);
                }
            }).catch(err => {
                throw err;
            })
        },
        getModelList({commit}, data) {
            getHelpInfoListByKeyWordApi({
                infoType: 1,
                pageNum: 1,
                pageSize: 10000
            }).then(res => {
                if (res.data) {
                    commit('setModelList', res.data.records);
                }
            }).catch(err => {
                throw err;
            })
        },
        getTrainingMode({commit}, data) {
            getTrainingModeApi().then(res => {
                if (res.data) {
                    commit('setTrainingMode', Number(res.data));
                }
            }).catch(err => {
                throw err;
            })
        },
        getSpotBeamControlMode({commit}, data) {
            getSpotBeamControlModeApi().then(res => {
                if (res.data) {
                    commit('setSpotBeamControlMode', Number(res.data));
                }
            }).catch(err => {
                throw err;
            })
        },
        getDataManageTimeConfig({commit}, data) {
            getDataManageTimeConfigApi().then(res => {
                if (res.data) {
                    commit('setDataManageTimeConfig', res.data);
                }
            }).catch(err => {
                throw err;
            })
        },
        getKeyList({commit}, data) {
            getKeyListApi(data).then(res => {
                if (res.data) {
                    commit('setKeyList', res.data);
                }
            }).catch(err => {
                throw err;
            })
        },
        selectUserStatus({commit}, data) {
            selectUserStatusApi(data).then(res => {
                if (res.data) {
                    commit('setSelectUserStatus', res.data);
                }
            }).catch(err => {
                throw err;
            })
        },
        getBackupsTaskList({commit}, data) {
            backupsTaskListApi(data).then(res => {
                if (res.data) {
                    const dayjs = require('dayjs')
                    let data = res.data.records.map(v => {
                        v.createTime = dayjs(v.createTime).format('YYYY-MM-DD HH:mm:ss')
                        return v;
                    })
                    commit('setBackupsTaskList', data);
                    commit('setBackupsTaskNav', res.data)
                }
            }).catch(err => {
                throw err;
            })
        },
        getBackupFileUrl({commit}, data) {
            getBackupFileUrlApi(data).then(res => {
                if (res.data) {
                    commit('setBackupFileUrl', res.data);
                }
            }).catch(err => {
                throw err;
            })
        },
        getSatelliteList({commit}, data) {
            getSatelliteListApi(data).then(res => {
                if (res.data) {
                    commit('setSatelliteList', res.data);
                }
            }).catch(err => {
                throw err;
            })
        },


    }
}
