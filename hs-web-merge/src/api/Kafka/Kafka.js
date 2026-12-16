import request from "@/config/axios.config";

export function commandControlChannel(data) {
    return request({
        url: window.url + '/kafka/producer/commandControlChannel',
        method: 'post',
        data
    })
}


//指令下发（kafka）
export function commandControlSpotBeam(data) {
    return request({
        url: window.url + '/kafka/producer/commandControlSpotBeam',
        method: 'post',
        data
    })
}