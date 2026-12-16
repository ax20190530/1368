import {saveWebTableConfig, selectWebTableConfig} from '@/api/HomeViews/MaintenanceViews/SystemConfig.js'
import {debounce} from '@/utils/commonUtil.js'

//处理表格的更新
function tableUpdate(el, value) {
    setTimeout(function () {
        let tableColumns = el.querySelector('thead tr');

        //先找出prop和label的关系表，后边要用
        let labels = {}
        value.columns.forEach(item => {
            labels[item.label] = item.prop;
        })


        let tableColumnsList = Array.from(tableColumns.childNodes);
        //table各个column的宽度
        let tableWidth;
        if (el.querySelector('.el-table__header').style.width) {
            tableWidth = el.querySelector('.el-table__header').style.width
            tableWidth = tableWidth.split('px')[0];
        } else {
            tableWidth = el.querySelector('.el-table__header').clientWidth;
        }
        // tableColumnsList.forEach(tc => {
        //     tableWidth += tc.offsetWidth;
        // })

        el.columnWidthList = {}
        let columnWidth = 0;
        let otherWidth = 0;
        tableColumnsList.map((c, ci) => {
            // return `${c.offsetWidth / Number(tableWidth) * 100}`;
            if (labels[c.innerText]) {
                el.columnWidthList[labels[c.innerText]] = c.offsetWidth
                columnWidth += c.offsetWidth;
            } else {
                //操作和selector的其他值的宽度

                otherWidth += c.offsetWidth;
            }

        });


        let scale = 1;
        if ((otherWidth + columnWidth) < el.clientWidth) {
            scale = (el.clientWidth + 10) / (otherWidth + columnWidth);
            let num = 0;
            value.columns = value.columns.map(v => {
                num += el.columnWidthList[v.prop] * scale;
                v.minWidth = el.columnWidthList[v.prop] * scale;
                return v;
            })
            return
        }


        //当update监听之后则开始提交
        //处理table数据
        let newColumn = {
            field: value.sortData.map((item, index) => {
                item.minWidth = el.columnWidthList[item.prop];
                return item
            }),
            width: tableWidth,
            otherWidth: otherWidth
        }

        //TODO暂时不考虑重复提交的问题
        //通过路由 + tableKey 组成唯一id
        if (JSON.stringify(newColumn) != JSON.stringify(el.newColumn)) {
            if (!el.newColumn.field) {
                el.newColumn = JSON.parse(JSON.stringify(newColumn));
            }
            saveWebTableConfig({
                field: JSON.stringify(newColumn),
                tableId: `route:${window.location.pathname}-tableKey:${value.tableKey}${value.tableId ? `-tableId:${value.tableId}` : ``}`
            }).then(res => {
                // getTableConfig(el, value);
                ev = null;
            }).catch(err => {
                console.log(err);
            })
        }
    }, 0)
}

function getTableConfig(el, value) {
    return new Promise((resolve, reject) => {
        selectWebTableConfig({
            tableId: `route:${window.location.pathname}-tableKey:${value.tableKey}${value.tableId ? `-tableId:${value.tableId}` : ``}`
        }).then(res => {
            if (res.data) {
                value._field = JSON.parse(res.data.field);

                //将所有列相加
                let allColumnWidth = 0;
                value._field.field.forEach(item => {
                    if (item.show) {
                        allColumnWidth += item.minWidth;
                    }
                })
                allColumnWidth += value._field.otherWidth;
                //如果相加小于列表宽度，则通过逻辑等比例放大
                let scale = 1;
                if (allColumnWidth < el.clientWidth) {
                    scale = el.clientWidth / allColumnWidth;
                }
                value.sortData = value._field.field.map(v => {
                    v.minWidth = v.minWidth * scale;
                    return v;
                });
                let columns = [];
                value.sortData.filter(v => v.show).map(v => {
                    let index = value.columns.findIndex(vv => vv.prop === v.prop);
                    let _field = value._field.field.findIndex(vv => vv.prop === v.prop);
                    if (index > -1) {
                        value.columns[index].minWidth = value._field.field[_field].minWidth;
                        columns.push(value.columns[index]);
                    }
                });

                value.columns = columns;
            }

            resolve();
        }).catch(err => {
            console.log(err);
            reject();
        })
    })
}

let ev;
let userStart;
let dbUpdate = debounce(tableUpdate, 500);
export default {
    // mounted(el, binding) {
    //     //查询用户的喜好
    //     el.newColumn = [];
    //     setTimeout(() => userStart = true, 500)
    //
    // },
    // updated(el, binding) {
    //     if (binding.value.tableKey) {
    //         //只查一次
    //         if (!binding.value._getField) {
    //             binding.value._getField = true;
    //             getTableConfig(el, binding.value);
    //         }
    //         if (userStart) {
    //             dbUpdate(el, binding.value)
    //         }
    //
    //     }
    //
    // }
}
