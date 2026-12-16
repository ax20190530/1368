// utils/openTab.js
import router from '@/router'

/**
 * 切换或弹出新tab
 * @param route
 * @param name
 */
export const openOrFocusTab = (route,name) => {
    //TODO:还需要修改
    const url = router.resolve(route).href
    const win = window.open(url,name) // name 决定了是否复用 tab
    if (win) win.focus()
}