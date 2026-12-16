import axios from "axios"

axios.interceptors.request.use((config) => {
    const token = sessionStorage.getItem(process.env.VUE_APP_USER_TOKEN) || null;
    if (token) config.headers.Authorization = token;
    return config;
});
axios.defaults.timeout = 8000

axios.interceptors.response.use((res) => {
    return res.data;
}, (err) => {
    return Promise.reject(err);
});

export default axios;
