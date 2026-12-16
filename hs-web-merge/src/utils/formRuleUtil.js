import {reactive} from "vue";

const regExp = {
    isNumberLetter: function (value) {
        //匹配数字和字母
        let reg = new RegExp(/^[a-zA-z0-9]+$/);
        return reg.test(value);
    },
    isIp: function (value) {
        //匹配数字和字母
        let reg = new RegExp(/\b(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\b/);
        return reg.test(value);
    },
    isPort: function (value) {
        let reg = new RegExp(/\b(?:[1-9]|[1-5]?[0-9]{2,4}|6[0-4][0-9]{3}|65[0-4][0-9]{2}|655[0-2][0-9]|6553[0-5])\b/);
        return reg.test(value);
    },
    isNumber: function (value) {
        let reg = new RegExp(/^-?\d+$/);
        return reg.test(value);
    }
}


const rulesLogin = reactive({
    account: [
        {required: true, message: '请输入账号', trigger: ['blur', 'change']}
    ],
    password: [
        {required: true, message: '请输入密码', trigger: ['blur', 'change']}
    ]
})

const rulesAddControl = reactive({
    type: [
        {required: true, message: '请选择严控类型', trigger: ['blur', 'change']}
    ],
    content: [
        {required: true, message: '请输入严控内容', trigger: ['blur', 'change']}
    ],
    gradle: [
        {required: true, message: '请选择严控等级', trigger: ['blur', 'change']}
    ]
})


const rulesAddRole = reactive({
    name: [
        {required: true, message: '请输入角色名称', trigger: ['blur', 'change']}
    ],
    permissionIds: [
        {required: true, message: '请选择权限', trigger: ['blur', 'change']}
    ]
})


//校验ip
function checkIp(rule, value, callback) {
    if (!regExp.isIp(value)) {
        return callback(new Error('请输入正确的ip'));
    }
    return callback();
}

//校验端口
function checkPort(rule, value, callback) {
    if (!regExp.isNumber(value)) {
        return callback(new Error('请输入正确的端口'));
    }
    if (!regExp.isPort(value)) {
        return callback(new Error('请输入正确的端口'));
    }
    return callback();
}


//收发机配置校验
const transSceiverForm = reactive({
    ip: [
        {required: true, message: '请输入ip', trigger: ['blur']},
        {validator: checkIp, trigger: ['blur', 'change']}
    ],
    port: [
        {required: true, message: '请输入端口', trigger: ['blur']},
        {validator: checkPort, trigger: ['blur', 'change']}
    ],
    JSSJ: [
        {required: true, message: '请输入接收衰减值', trigger: ['blur']},
        {
            validator: function (rule, value, callback) {
                if (typeof value != 'number' || isNaN(value)) {
                    return callback(new Error('衰减值范围必须为数字'));
                }
                return callback();
            }, trigger: ['blur', 'change']
        },
        {
            validator: function (rule, value, callback) {
                if (value < 0 || value > 55) {
                    return callback(new Error('衰减值范围（0 - 55）'));
                }
                return callback();
            }, trigger: ['blur', 'change']
        }
    ],
    GFSJ: [
        {required: true, message: '请输入功放衰减值', trigger: ['blur']},
        {
            validator: function (rule, value, callback) {
                if (typeof value != 'number' || isNaN(value)) {
                    return callback(new Error('衰减值范围必须为数字'));
                }
                return callback();
            }, trigger: ['blur', 'change']
        },
        {
            validator: function (rule, value, callback) {
                if (value < 0 || value > 62) {
                    return callback(new Error('衰减值范围（0 - 62）'));
                }
                return callback();
            }, trigger: ['blur', 'change']
        }
    ]

})

//收发机配置校验
const antennaServiceForm = reactive({
    ipAddr: [
        {required: true, message: '请输入ip', trigger: ['blur']},
        {validator: checkIp, trigger: ['blur', 'change']}
    ],
    ipPort: [
        {required: true, message: '请输入端口', trigger: ['blur']},
        {validator: checkPort, trigger: ['blur', 'change']}
    ],
    longitude: [
        {required: true, message: '请输入经度', trigger: ['blur', 'change']}
    ],
    beaconFrequency: [
        {required: true, message: '请输入频率', trigger: ['blur', 'change']}
    ]
})

//数据备份任务校验
const rulesCreateDataTask = reactive({
    name: [
        {required: true, message: '请输入数据备份任务名称', trigger: ['blur']},
    ],
    url: [
        {required: true, message: '请输入数据备份路径', trigger: ['blur']},
    ],
    databaseList: [
        {
            validator: function (rule, value, callback) {
                if (value.length == 0) {
                    return callback(new Error('请选择要备份的数据类型'));
                }
                return callback();
            }, trigger: ['blur', 'change']
        }
    ]
})


//校验密钥
const rulesUpdateKey = reactive({
    phoneNumber: [
        {required: true, message: '请输入电话号码', trigger: ['blur']},
    ],
    details: [
        {required: true, message: '请输入备注信息', trigger: ['blur']},
    ]
})

//校验目标
const rulesCreateTarget = reactive({
    name: [
        {required: true, message: '请输入目标名称', trigger: ['blur']},
    ],
    importantLevel: [
        {required: true, message: '请选择严控等级', trigger: ['blur', 'change']}
    ]
})


//校验自动创建任务
const autoAttackRule = reactive({
    imsi: [
        {required: true, message: '请输入IMSI', trigger: ['blur']},
        {
            validator: function (rule, value, callback) {
                if (String(value).length != 15) {
                    return callback(new Error('IMSI格式不为15位'));
                }
                return callback();
            }, trigger: ['blur', 'change']
        }
    ]
})


export {
    rulesLogin,
    rulesAddControl,
    rulesAddRole,
    transSceiverForm,
    antennaServiceForm,
    regExp,
    rulesCreateDataTask,
    rulesUpdateKey,
    rulesCreateTarget,
    autoAttackRule
}