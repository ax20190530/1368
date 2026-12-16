export default {
    mounted(el, binding) {
        document.addEventListener('mousemove', function (e) {
            let parentList = [];

            function getParent(el) {
                parentList = [...el.classList, ...parentList];
                if (el.parentElement) getParent(el.parentElement)
            }

            getParent(e.target);
            //排除的class
            let classList = binding.value.class;
            if (parentList.filter(v => classList.indexOf(v) > -1).length == 0) {
                binding.value.cb()
            }
        })
    }
}
