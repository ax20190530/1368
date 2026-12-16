// 防抖工具
let timeoutId = null;
export const debounced = (target, time) => {
  if (timeoutId) {
    clearTimeout(timeoutId);
  }
  timeoutId = setTimeout(() => {
    target;
  }, time);
};

// 时间戳转换工具
export const formatDate = (data, format) => {
  const newData = new Date(data);
  const year = newData.getFullYear();
  const month = String(newData.getMonth() + 1).padStart(2, "0");
  const day = String(newData.getDate()).padStart(2, "0");
  const hours = String(newData.getHours()).padStart(2, "0");
  const minutes = String(newData.getMinutes()).padStart(2, "0");
  const seconds = String(newData.getSeconds()).padStart(2, "0");
  const milliseconds = String(newData.getMilliseconds()).padStart(2, "0");

  if (format == "YYYY-MM-DD") {
    return `${year}-${month}-${day}`;
  } else if (format == "MM-SS-SSS") {
    return `${minutes}:${seconds}.${Math.floor(milliseconds / 100)}`;
  }
};

