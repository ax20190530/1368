import constantRoutes from './constantRoutes'
import {createRouter, createWebHistory} from 'vue-router'
import store from '../store'
import {ElMessage} from "element-plus";


const router = createRouter({
    history: createWebHistory(process.env.BASE_URL),
    routes: constantRoutes
})

router.beforeEach((to, from, next) => {
    const token = sessionStorage.getItem(process.env.VUE_APP_USER_TOKEN) || null;
    let promiseRoute = null
    const promiseRouteStr = sessionStorage.getItem(process.env.VUE_APP_PERMISSION_ROUTE) || null;
    if(promiseRouteStr)promiseRoute = JSON.parse(promiseRouteStr);
    if (to.path === '/login') next();
    else if (!token) next('/login')
    else if (to.path === '/loading') next()
    else if (!promiseRoute) next('/loading')
    else {
        if (promiseRoute.length === 0) {
            ElMessage.error("当前用户没有权限")
        } else if (promiseRoute.indexOf(to.path) < 0) {
            ElMessage.success("您没有访问权限，请联系系统管理员！")
        } else {
            sessionStorage.setItem("HOME_ACTIVE_MENU", to.path);
            next()
        }
    }

    document.title = to.name ? `海事-${to.name}` : '海事'
})

export default router
