import request from "@/config/axios.config";

/**
 * Minio文件上传
 * @param data
 * @returns {Promise<AxiosResponse<any>> | *}
 */
export function upload(data) {
    return request({
        url: window.url + '/minio/upload',
        method: 'post',
        data
    })
}

/**
 * Minio文件下载
 * @param params
 * @returns {Promise<AxiosResponse<any>> | *}
 */
export function download(params) {
    return request({
        url: window.url + '/minio/download',
        method: 'GET',
        responseType:'blob',
        params
    })
}