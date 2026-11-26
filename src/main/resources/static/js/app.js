/* 京南百货 · 交互脚本 */
(function () {
    'use strict';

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
