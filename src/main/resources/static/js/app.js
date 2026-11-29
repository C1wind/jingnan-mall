/* 京南百货 · 交互脚本 */
(function () {
    'use strict';

    // 数量步进器
    document.querySelectorAll('.qty-stepper').forEach(function (stepper) {
        var input = stepper.querySelector('input[type="number"]');
        if (!input) return;
        stepper.querySelectorAll('button[data-step]').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var step = parseInt(btn.getAttribute('data-step'), 10) || 0;
                var min = parseInt(input.getAttribute('min') || '1', 10);
                var max = parseInt(input.getAttribute('max') || '999', 10);
                var next = (parseInt(input.value, 10) || min) + step;
                input.value = Math.min(Math.max(next, min), Math.max(max, min));
            });
        });
    });

    // 危险操作二次确认
    document.querySelectorAll('form.js-confirm').forEach(function (form) {
        form.addEventListener('submit', function (event) {
            var message = form.getAttribute('data-confirm') || '确定执行该操作吗？';
            if (!window.confirm(message)) {
                event.preventDefault();
            }
        });
    });

    // 图片加载失败时保留版式，不显示破图
    document.querySelectorAll('img').forEach(function (img) {
        img.addEventListener('error', function () {
            img.style.opacity = '0';
            img.style.background = '#EFE9DC';
        });
    });

    // Flash 提示 5 秒后淡出（鼠标移入则不自动消失）
    document.querySelectorAll('.flash').forEach(function (flash) {
        var timer = window.setTimeout(function () {
            flash.style.transition = 'opacity .5s ease';
            flash.style.opacity = '0';
            window.setTimeout(function () { flash.style.display = 'none'; }, 500);
        }, 5000);
        flash.addEventListener('mouseenter', function () { window.clearTimeout(timer); });
    });
})();
