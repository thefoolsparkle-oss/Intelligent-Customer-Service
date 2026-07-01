<template>
  <div class="home-swiper">
    <van-swipe :autoplay="3000" indicator-color="#FF8000">
      <van-swipe-item v-for="(item, index) in bannerList" :key="index">
        <img :src="item.image" class="swiper-img" />
      </van-swipe-item>
    </van-swipe>
  </div>
</template>

<script setup>
const bannerList = [
  { image: '/images/banner1.jpg' },
  { image: '/images/banner2.jpg' }
]
</script>

<style lang="scss" scoped>
.home-swiper {
  width: 100%;
}

.swiper-img {
  display: block;
  width: 100%;
  height: auto;
}
</style>
