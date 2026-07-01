<template>
  <div class="home-page">
    <van-search
      shape="round"
      placeholder="请输入搜索关键词"
      @search="onSearch"
      @cancel="onCancel"
    />

    <HomeSwiper />

    <HomeGrid />

    <HomeProduct />

    <HomeNewRecommend />

    <HomeHot />
  </div>
</template>

<script setup>
import { showToast } from 'vant'
import HomeSwiper from '@/components/home/HomeSwiper.vue'
import HomeGrid from '@/components/home/HomeGrid.vue'
import HomeProduct from '@/components/home/HomeProduct.vue'
import HomeNewRecommend from '@/components/home/HomeNewRecommend.vue'
import HomeHot from '@/components/home/HomeHot.vue'
import { useTracking } from '@/composables/useTracking'

function onSearch(val) {
  const { trackEvent } = useTracking()
  trackEvent('search', { keyword: val })
  showToast('搜索: ' + val)
}

function onCancel() {
  showToast('取消搜索')
}
</script>

<style lang="scss" scoped>
.home-page {
  padding-bottom: 50px;
}
</style>
