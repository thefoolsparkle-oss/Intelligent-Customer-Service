<template>
  <div class="home-hot" v-if="items.length > 0">
    <div class="section-title">人气推荐</div>
    <div v-if="loading" class="loading-wrap">
      <van-loading type="spinner" size="24px" color="#FF8000">加载中...</van-loading>
    </div>
    <router-link
      v-for="(item, index) in items"
      :key="index"
      :to="{ path: '/goodsDetail', query: { id: item.goods_id } }"
    >
      <van-card
        :tag="mapReason(item.reason)"
        :price="item.price ? item.price.toString() : '0.00'"
        :title="item.goods_name"
        :thumb="item.picture"
        :tag-color="'#FF8000'"
      >
        <template #tags>
          <van-tag plain color="#FF8000">{{ mapReason(item.reason) }}</van-tag>
        </template>
      </van-card>
    </router-link>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useTracking } from '@/composables/useTracking'
import { getHomeRecommendHot } from '@/api'

const { trackEvent } = useTracking()

const items = ref([])
const loading = ref(false)

function mapReason(reason) {
  if (reason === '热门推荐') return '热销'
  return '推荐'
}

onMounted(() => {

  loading.value = true
  getHomeRecommendHot({ top_n: 6 })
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
      trackEvent('home_hot_view', { count: items.value.length })
    })
})
</script>

<style lang="scss" scoped>
.home-hot {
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

::deep(.van-card) {
  background: #fff;
  border-radius: 8px;
  margin-bottom: 10px;
}

::deep(.van-card__thumb) {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
}

::deep(.van-card__title) {
  font-size: 14px;
  font-weight: bold;
  color: #333;
}

::deep(.van-card__price) {
  color: #FF8000;
  font-size: 18px;
  font-weight: bold;
}
</style>
