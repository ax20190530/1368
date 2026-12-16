import request from "@/config/axios.config";

export function saveOrUpdateControl(data){
    return request({
        url: window.url + '/bgan/strict_control/saveOrUpdateControl',
        method: 'POST',
        data
    })
}

export function getControlPage(data){
    return request({
        url: window.url + '/bgan/strict_control/getControlPage',
        method: 'POST',
        data
    })
}

export function exportControl(){
    return request({
        url: window.url + '/bgan/strict_control/exportControl',
        method: 'GET',
        responseType:'blob'
    })
}

export function importControl(data){
    return request({
        url: window.url + '/bgan/strict_control/importControl',
        method: 'POST',
        data
    })
}
