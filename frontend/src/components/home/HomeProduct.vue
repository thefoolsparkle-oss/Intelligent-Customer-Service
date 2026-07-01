<template>
  <div class="home-product" v-if="items.length > 0">
    <div class="section-title">推荐商品</div>
    <div v-if="loading" class="loading-wrap">
      <van-loading type="spinner" size="24px" color="#FF8000">加载中...</van-loading>
    </div>
    <div class="product-list">
      <router-link
        class="product-item"
        v-for="(item, index) in items"
        :key="index"
        :to="{ path: '/goodsDetail', query: { id: item.goods_id } }"
      >
        <img :src="item.picture" class="product-img" />
        <p class="product-name">{{ item.goods_name }}</p>
      </router-link>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getHomeRecommendProduct } from '@/api'

const items = ref([])
const loading = ref(false)

onMounted(() => {
  loading.value = true
  getHomeRecommendProduct({ top_n: 8 })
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
    })
})
</script>

<style lang="scss" scoped>
.home-product {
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

.product-list {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
}

.product-item {
  width: 49%;
  margin-bottom: 8px;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-sizing: border-box;
}

.product-img {
  display: block;
  width: 100%;
  height: auto;
}

.product-name {
  margin: 0;
  padding: 8px 10px;
  font-size: 14px;
  color: #333;
  text-align: center;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
