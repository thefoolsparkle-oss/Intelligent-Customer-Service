<template>
  <van-tabbar
    :route="true"
    active-color="#FF8000"
    :fixed="true"
    :safe-area-inset-top="false"
  >
    <van-tabbar-item icon="home-o" :to="{ name: 'home' }">首页</van-tabbar-item>
    <van-tabbar-item icon="apps-o" :to="{ name: 'homeCategory' }">分类</van-tabbar-item>
    <van-tabbar-item icon="service-o" :to="{ name: 'chat' }">客服</van-tabbar-item>
    <van-tabbar-item icon="shopping-cart-o" :to="{ name: 'cart' }">购物车</van-tabbar-item>
    <van-tabbar-item icon="user-o" :to="{ name: 'user' }">我的</van-tabbar-item>
  </van-tabbar>
</template>

<script setup>
</script>

<style lang="scss" scoped>
</style>
