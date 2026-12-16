import request from "@/config/axios.config";

export function getMessagePage(data) {
    return request({
        url: window.url + '/bgan/message_view/getMessagePage',
        method: 'post',
        data
    })
}

export function getSignalPage(data) {
    return request({
        url: window.url + '/bgan/signal_data/getSignalPage',
        method: 'post',
        data
    })
}

//查询通信信令
export function getSignalAllPage(data) {
    return request({
        url: window.url + '/signal-data-all/page',
        method: 'post',
        data
    })
}

//查询侦察信令imsi
export function selectImsiList1(params) {
    return request({
        url: window.url + '/bgan/signal_data/selectImsiList',
        method: 'get',
        params
    })
}
//通讯信令imsi
export function selectImsiList2(params) {
    return request({
        url: window.url + '/signal-data-all/selectImsiList',
        method: 'get',
        params
    })
}

export function getFileData(fileUrl) {
    return request({
        url: fileUrl,
        method: 'get',
        responseType: "blob"
    })
}


//导出日志
export function downloadMessage(data) {
    return request({
        url: window.url + '/bgan/message_view/downloadMessage',
        method: 'post',
        data,
        responseType: 'blob'
    })
}

//查询信令波束号合集
export function getSignalSpotBeamIdList(params) {
    return request({
        url: window.url + '/bgan/signal_data/selectSpotBeamIdList',
        method: 'get',
        params
    })
}
//查询通讯信令波束号合集
export function getSignalSpotBeamIdList1(params) {
    return request({
        url: window.url + '/signal-data-all/selectSpotBeamIdList',
        method: 'get',
        params
    })
}

//查询历史报文波束号合集
export function getSignalSpotBeamIdList2(params) {
    return request({
        url: window.url + '/bgan/message_view/selectSpotBeamIdList',
        method: 'get',
        params
    })
}

