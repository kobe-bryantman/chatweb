<!--
  文件：chatweb-web/src/App.vue
  作用：根组件。整个应用的顶层只放一个 <router-view>。
  <router-view> 是"路由出口"：当前 URL 对应哪个页面组件，就渲染哪个在这里。
  例如访问 /login 显示登录页，访问 /chat 显示聊天页。
-->
<template>
  <router-view />
</template>

<script setup>
// 根组件无需额外逻辑
</script>

<style>
/* 全局重置：去掉默认外边距，保证页面撑满 */
html, body, #app {
  margin: 0;
  padding: 0;
  height: 100%;
}
</style>
