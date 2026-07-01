<template>
  <div class="home-new-recommend" v-if="items.length > 0">
    <div class="section-title">每周上新</div>
    <div v-if="loading" class="loading-wrap">
      <van-loading type="spinner" size="24px" color="#FF8000">加载中...</van-loading>
    </div>
    <div class="new-list">
      <router-link
        class="new-item"
        v-for="(item, index) in items"
        :key="index"
        :to="{ path: '/goodsDetail', query: { id: item.goods_id } }"
      >
        <img :src="item.picture" class="new-img" />
        <p class="new-name">{{ item.goods_name }}</p>
        <p class="new-price">¥{{ item.price }}</p>
      </router-link>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useTracking } from '@/composables/useTracking'
import { getHomeRecommendNew } from '@/api'

const { trackEvent } = useTracking()

const items = ref([])
const loading = ref(false)

onMounted(() => {

  loading.value = true
  getHomeRecommendNew({ top_n: 4 })
    .then((res) => {
      if (res) {
        items.value = res
      }
    })
    .catch(() => {
      items.value = []
    })
    .finally(() => {
      loading.value = false
      trackEvent('home_new_recommend_view', { count: items.value.length })
    })
})
</script>

<style lang="scss" scoped>
.home-new-recommend {
  padding: 0 10px;
  margin-top: 10px;
}

.section-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  padding: 15px 0;
  border-top: 1px solid #eee;
  margin-bottom: 10px;
}

.loading-wrap {
  display: flex;
  justify-content: center;
  padding: 30px 0;
}

.new-list {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
}

.new-item {
  width: 49%;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 8px;
  box-sizing: border-box;
}

.new-img {
  display: block;
  width: 100%;
  height: auto;
}

.new-name {
  margin: 0;
  padding: 8px 10px 2px;
  font-size: 14px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.new-price {
  margin: 0;
  padding: 0 10px 10px;
  font-size: 16px;
  font-weight: bold;
  color: #FF8000;
}
</style>
