<template>
  <div class="goods-list-page">
    <div class="goods-grid" v-if="goodsList.length > 0">
      <div
        class="goods-item"
        v-for="item in goodsList"
        :key="item.id"
        @click="goDetail(item.id)"
      >
        <van-image :src="item.picture" class="goods-img" />
        <p class="goods-title">{{ item.name }}</p>
        <p class="goods-spec">{{ item.spec }}</p>
        <p class="goods-price">
          <span class="price-symbol">¥</span>
          <span class="price-value">{{ item.price }}</span>
          <span class="goods-stock">库存: {{ item.stock }}</span>
        </p>
      </div>
    </div>

    <div class="goods-empty" v-else-if="!loading && !hasMore">
      <van-empty description="暂无商品" />
    </div>

    <div class="load-more-wrap">
      <van-button
        v-if="hasMore"
        round
        block
        plain
        color="#FF8000"
        :loading="loading"
        @click="loadMore"
      >
        加载更多
      </van-button>
      <p class="bottom-tip" v-else-if="goodsList.length > 0">没有更多了</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getGoodsList } from '@/api'
import { useTracking } from '@/composables/useTracking'

const route = useRoute()
const router = useRouter()
const categoryId = ref(route.query.category_id || 0)
const goodsList = ref([])
const loading = ref(false)
const hasMore = ref(true)
const lastId = ref(0)
const pageSize = 10

watch(
  () => route.query.category_id,
  (newVal) => {
    categoryId.value = newVal || 0
    goodsList.value = []
    lastId.value = 0
    hasMore.value = true
    loadGoods(true)
  }
)

async function loadGoods(reset = false) {
  if (loading.value) return
  loading.value = true

  try {
    const params = {
      last_id: lastId.value,
      pagesize: pageSize
    }
    if (categoryId.value) {
      params.category_id = categoryId.value
    }

    const res = await getGoodsList(params)
    if (res && res.length) {
      if (reset) {
        goodsList.value = res
        if (categoryId.value) {
          const { trackEvent } = useTracking()
          trackEvent('browse_category', { categoryId: Number(categoryId.value) })
        }
      } else {
        goodsList.value = [...goodsList.value, ...res]
      }
      lastId.value = res[res.length - 1].id
      hasMore.value = res.length >= pageSize
    } else {
      hasMore.value = false
      if (reset) {
        goodsList.value = []
      }
    }
  } catch (e) {
    console.error('Failed to load goods', e)
    hasMore.value = false
  } finally {
    loading.value = false
  }
}

function loadMore() {
  loadGoods()
}

function goDetail(id) {
  router.push({ name: 'goodsDetail', query: { id } })
}

onMounted(() => {
  loadGoods(true)
})
</script>

<style lang="scss" scoped>
.goods-list-page {
  padding: 10px;
}

.goods-grid {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
}

.goods-item {
  width: 49%;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 10px;
  box-sizing: border-box;
  cursor: pointer;
}

.goods-img {
  display: block;
  width: 100%;
  height: 180px;
  object-fit: cover;
}

.goods-title {
  margin: 0;
  padding: 8px 10px 2px;
  font-size: 14px;
  font-weight: bold;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.goods-spec {
  margin: 0;
  padding: 0 10px;
  font-size: 12px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.goods-price {
  margin: 0;
  padding: 5px 10px 10px;
  display: flex;
  align-items: baseline;
}

.price-symbol {
  font-size: 12px;
  color: #FF8000;
}

.price-value {
  font-size: 18px;
  font-weight: bold;
  color: #FF8000;
}

.goods-stock {
  margin-left: auto;
  font-size: 12px;
  color: #999;
}

.load-more-wrap {
  padding: 15px 20px;
}

.bottom-tip {
  text-align: center;
  font-size: 14px;
  color: #999;
  padding: 10px 0;
}

.goods-empty {
  padding-top: 50px;
}
</style>
