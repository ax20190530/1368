import request from "@/config/axios.config";

//查询角色列表
export function getRoleListApi() {
    return request({
        url: window.url + '/role/query',
        method: 'get'
    })
}

//添加角色
export function addRoleApi(data) {
    return request({
        url: window.url + '/role/add',
        method: 'post',
        data
    })
}
//编辑角色
export function updateRoleApi(data) {
    return request({
        url: window.url + '/role/update',
        method: 'post',
        data
    })
}

//删除角色
export function delRoleApi(data) {
    return request({
        url: window.url + '/role/delete',
        method: 'post',
        data
    })
}

//查询所有权限页面
export function getPermissionApi() {
    return request({
        url: window.url + '/permission/query',
        method: 'get'
    })
}

//查询所有权限的路由
export function getPermissionRouteApi() {
    return request({
        url: window.url + '/permission/queryUrl',
        method: 'get'
    })
}

//查询某个用户的权限
export function getUserPermissionApi(params) {
    return request({
        url: window.url + '/role/query/id',
        method: 'get',
        params
    })
}

//查询用户列表
export function getUserListApi() {
    return request({
        url: '/api/sys_user/user/query',
        method: 'get'
    })
}

//查询指定用户
export function getUserApi(data) {
    return request({
        url: `/api/sys_user/user/query/id`,
        method: 'get',
        params: {
            userId: data.id
        }
    })
}

//添加用户
export function addUserApi(data) {
    return request({
        url: '/api/sys_user/user/add',
        method: 'post',
        data
    })
}

//编辑用户
export function updateUserApi(data) {
    return request({
        url: '/api/sys_user/user/update',
        method: 'post',
        data
    })
}

//修改用户密码
export function updateUserPasswordApi(data) {
    return request({
        url: '/api/sys_user/user/resetPassword',
        method: 'post',
        data
    })
}

//删除用户
export function delUserApi(data) {
    return request({
        url: '/api/sys_user/user/delete',
        method: 'post',
        data
    })
}


//查询用户日志
export function getUserLogApi(data) {
    return request({
        url: window.url + '/operator_log/query',
        method: 'post',
        data
    })
}

//查询系统日志
export function getSystemLogApi(data) {
    return request({
        url: window.url + '/sys_log/query',
        method: 'post',
        data
    })
}


//日志导出
export function exportLogApi(data) {
    return request({
        url: window.url + '/operator_log/export',
        method: 'post',
        data,
        responseType: 'blob'
    })
}


