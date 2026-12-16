import { getBearTypeById, getBearTypeByType } from "@/utils/bearTypeUtil";
import { deepClone } from "@/utils/commonUtil";
import { numToExponential, numToFixed } from "@/utils/bganUtil";

//处理控守通道数据
const handleChannelData = (data) => {
  let list = [];
  data = data || [];
  let channalNo = 0;
  data.forEach((item) => {
    const routeNum = item.count || 0;
    const bearType = getBearTypeByType(item.type);
    if (!bearType) return;
    const { id, type, label, index } = bearType;
    for (let i = 0; i < routeNum; i++) {
      list.push({
        index: index,
        channalNo: channalNo,
        bearTypeId: id,
        bearType: type,
        bearLabel: label,
      });
      channalNo++;
    }
  });
  return list;
};

const handleControlChannelData = (data, oData) => {
  data = data || [];
  data.forEach((items) => {
    if (!items.frequency) {
      return;
    }
    const findIndex = oData.findIndex(
      (item) => items.channalNo === item.channalNo
    );
    if (findIndex !== -1) {
      const bearType = getBearTypeById(items?.bearType);
      if (!bearType) return;
      const { type, label, index } = deepClone(bearType);
      items.errBitRateLabel = numToExponential(items?.errBitRate || 0);
      items.errFECRateLabel = numToExponential(items?.errFECRate || 0);
      items.errFECRateNum = Math.round(items?.errFECRate * items?.fecNum);
      items.sigAmp = numToFixed(items?.sigAmp || 0, 2);
      items.bearTypeId = items?.bearType;
      items.bearType = type;
      items.bearLabel = label;
      items.index = index;
      oData[findIndex] = items;
    }
  });
  return oData;
};

export { handleChannelData, handleControlChannelData };
