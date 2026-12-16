export default {
    mounted(el, binding) {
        let dropEl = document.querySelector('.drop-ev');
        let dropKey = false;
        //记录开始点
        let start = {};
        if (!dropEl) {
            return;
        }
        dropEl.addEventListener('mousedown', function (ev) {
            start.x = ev.x;
            start.y = ev.y;

            start.marginLeft = parseInt(el.style.marginLeft) || 0;
            start.marginBottom = parseInt(el.style.marginBottom) || 0;
            dropKey = true;
        })

        dropEl.addEventListener('mousemove', function (ev) {
            if (dropKey) {
                el.style.marginLeft = `${start.marginLeft + ev.x - start.x}px`;
                el.style.marginBottom = `${start.marginBottom - (ev.y - start.y)}px`;
            }
        })
        dropEl.addEventListener('mouseleave', function (ev) {
            if (dropKey) {
                el.style.marginLeft = `${start.marginLeft + ev.x - start.x}px`;
                el.style.marginBottom = `${start.marginBottom - (ev.y - start.y)}px`;
            }
        })
        dropEl.addEventListener('mouseup', function (ev) {
            //清楚开始点
            start = {};
            dropKey = false;
        })
    }
}
