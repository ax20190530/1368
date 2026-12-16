import request from "@/config/axios.config";

export function login(params) {
    return request({
        url: window.url + '/sys_user/user/login',
        method: 'get',
        params
    })
}

// export function selectUserByToken(params) {
//     return request({
//         url: window.url + '/bgan/sys_user/selectUserByToken',
//         method: 'get',
//         params
//     })
// }


export function selectUserByToken(params) {
    return request({
        url: window.url + '/bgan/sys_user/selectUserByToken',
        method: 'get',
        params
    })
}



