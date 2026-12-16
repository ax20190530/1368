const channelTypeLabel = (type) => {
    if (type === '') return ""
    if (type === 0) return "返向区域"
    if (type > 0 && type < 12) return "返向窄点"
    if (type === 12) return "全球波束"
    if (type === 13 || type === 14) return "区域波束"
    if (type === 15) return "窄点波束"
    if (type > 15) return "未知波束"
}

const numToExponential = (num) => {
    try {
        return num.toExponential(2);
    } catch (e) {
        console.log("NumToExponential e", e)
    }
}

const numToFixed = (num,len) => {
    try {
        return num.toFixed(len);
    } catch (e) {
        console.log("NumToExponential e", e)
    }
}

export {
    channelTypeLabel,
    numToExponential,
    numToFixed
}
