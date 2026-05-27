<template>
  <div class="my-books-container">
    <!-- 直接使用router-view显示子路由内容 -->
    <router-view />
  </div>
</template>

<script setup>
// 不需要任何逻辑，直接使用router-view
</script>

<style scoped>
.my-books-container {
  height: 100%;
}
</style>
