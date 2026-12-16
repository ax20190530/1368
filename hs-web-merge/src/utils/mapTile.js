import TileLayer from "ol/layer/Tile";
import {XYZ} from "ol/source";
import {ElMessage} from "element-plus";
import store from "@/store";

/**
 * 地图底图模式
 * local  ：本地/内网瓦片服务（web.json 的 mapLocal）
 * online ：互联网在线底图（web.json 的 mapOnline）
 */
const MODE_LOCAL = "local";
const MODE_ONLINE = "online";
const MODE_URL_KEY = "map";
const MODE_STORAGE_KEY = "MAP_TILE_MODE";
// 本地瓦片连续加载失败多少次后自动降级到在线底图
const FALLBACK_ERROR_THRESHOLD = 6;

/**
 * 地图地址模式（代码层面切换，日常只改这一行即可）
 * local  ：线下 —— 内网 / 离线瓦片服务（默认取 web.json 的 mapAddressIp 的 7050 端口）
 * online ：线上 —— 互联网在线底图（ArcGIS 在线瓦片）
 * 生效优先级：运行时（?map= 参数 / localStorage / 本地瓦片自动降级）> web.json 的 mapMode > 本常量
 */
const MAP_TILE_MODE = MODE_ONLINE;

// 线下（内网）与线上（互联网）两套底图地址，均可直接在本文件按需修改；
// {host} 会被替换为 web.json 的 mapAddressIp，未配置时取当前页面域名
const DEFAULT_LOCAL = {
    urlV: "http://{host}:7050/v10/{z}/{x}/{y}.png",
    urlS: "http://{host}:7050/s10/{z}/{x}/{y}.png"
};
const DEFAULT_ONLINE = {
    urlV: "https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/{z}/{y}/{x}",
    urlS: "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"
};

// 已创建的底图数据源，切换模式时统一替换地址，无需重建地图
const baseSources = [];
let runtimeMode = "";
let tileErrorCount = 0;

const isValidMode = (mode) => mode === MODE_LOCAL || mode === MODE_ONLINE;

// URL 参数指定的模式会写入本地缓存，便于现场一次性切换后长期生效
const getUrlMode = () => {
    const mode = new URLSearchParams(window.location.search).get(MODE_URL_KEY);
    if (!isValidMode(mode)) return "";
    localStorage.setItem(MODE_STORAGE_KEY, mode);
    return mode;
};

const getMapMode = () => {
    if (runtimeMode) return runtimeMode;
    const fromUrl = getUrlMode();
    if (fromUrl) return fromUrl;
    const fromStorage = localStorage.getItem(MODE_STORAGE_KEY);
    if (isValidMode(fromStorage)) return fromStorage;
    const fromConfig = (store.state.sysConfig || {}).mapMode;
    return isValidMode(fromConfig) ? fromConfig : MAP_TILE_MODE;
};

// 生成指定模式下的矢量/卫星瓦片地址
const getTileUrls = (mode) => {
    const config = store.state.sysConfig || {};
    const host = config.mapAddressIp || window.location.hostname;
    const merged = mode === MODE_ONLINE
        ? {...DEFAULT_ONLINE, ...(config.mapOnline || {})}
        : {...DEFAULT_LOCAL, ...(config.mapLocal || {})};
    return {
        urlV: String(merged.urlV || "").replace("{host}", host),
        urlS: String(merged.urlS || "").replace("{host}", host)
    };
};

// 把所有已创建底图的地址刷成当前模式
const applyTileUrls = () => {
    const urls = getTileUrls(getMapMode());
    baseSources.forEach(({source, key}) => {
        if (source.getUrl() !== urls[key]) source.setUrl(urls[key]);
    });
};

// 本地瓦片服务不可用时自动降级为在线底图（仅当前页面会话生效，不写入本地缓存）
const handleTileError = () => {
    if (getMapMode() !== MODE_LOCAL) return;
    tileErrorCount += 1;
    if (tileErrorCount < FALLBACK_ERROR_THRESHOLD) return;
    runtimeMode = MODE_ONLINE;
    tileErrorCount = 0;
    applyTileUrls();
    ElMessage.warning("本地地图瓦片服务不可用，已自动切换到在线底图");
};

const createTileLayer = (key, title, visible) => {
    const source = new XYZ({url: getTileUrls(getMapMode())[key]});
    source.on("tileloaderror", handleTileError);
    baseSources.push({source, key});
    return new TileLayer({title, type: "base", source, visible});
};

/**
 * 创建矢量底图（默认显示）
 */
export const createVectorLayer = () => createTileLayer("urlV", "矢量地图", true);

/**
 * 创建卫星/影像底图（默认隐藏）
 */
export const createSatelliteLayer = () => createTileLayer("urlS", "卫星地图", false);

/**
 * 手动切换底图模式并写入本地缓存
 */
export const setMapMode = (mode) => {
    if (!isValidMode(mode)) return false;
    runtimeMode = mode;
    tileErrorCount = 0;
    localStorage.setItem(MODE_STORAGE_KEY, mode);
    applyTileUrls();
    return true;
};

// web.json 异步加载完成后，让已创建的地图跟上配置的模式
store.subscribe((mutation) => {
    if (mutation.type === "setSysConfig") applyTileUrls();
});
