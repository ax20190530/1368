import request from "@/config/axios.config";

export function getTime(){
    return request({
        url: window.url + '/bgan/common/getTime',
        method: 'GET'
    })
}

