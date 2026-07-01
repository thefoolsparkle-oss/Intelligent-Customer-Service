<template>
  <div class="goods-detail-page" v-if="goods">
    <div class="detail-swipe">
      <van-swipe indicator-color="#FF8000">
        <van-swipe-item v-for="img in albumList" :key="img">
          <van-image :src="img" class="detail-img" />
        </van-swipe-item>
        <van-swipe-item v-if="goods.picture && albumList.length === 0">
          <van-image :src="goods.picture" class="detail-img" />
        </van-swipe-item>
      </van-swipe>
    </div>

    <div class="detail-info">
      <p class="detail-name">{{ goods.name }}</p>
      <p class="detail-price">
        <span class="price-symbol">¥</span>
        <span class="price-value">{{ goods.price }}</span>
      </p>
      <p class="detail-spec" v-if="goods.spec">规格: {{ goods.spec }}</p>
      <p class="detail-stock">库存: {{ goods.stock }}</p>
    </div>

    <div class="detail-desc" v-if="goods.description">
      <div class="desc-title">商品描述</div>
      <div class="desc-content" v-html="goods.description"></div>
    </div>
  </div>

  <van-action-bar v-if="goods">
    <van-action-bar-icon icon="service-o" text="问AI" @click="router.push({ name: 'chat', query: { goodsId: goods.id, goodsName: goods.name } })" />
    <van-action-bar-icon icon="cart-o" text="购物车" @click="goCart" />
    <van-action-bar-button type="warning" text="加入购物车" @click="addCart" />
    <van-action-bar-button type="danger" text="立即购买" @click="buyNow" />
  </van-action-bar>

  <div class="not-found" v-else-if="!loading">
    <van-empty description="商品不存在" />
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getGoodsDetail, getGoodsAlbum } from '@/api'
import { useCartStore } from '@/stores/cart'
import { useTracking } from '@/composables/useTracking'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const goodsId = ref(route.query.id || '')
const goods = ref(null)
const albumList = ref([])
const loading = ref(true)

function goCart() {
  router.push({ name: 'cart' })
}

function addCart() {
  if (!goods.value) return
  cartStore.addItem({
    id: goods.value.id,
    name: goods.value.name,
    picture: goods.value.picture,
    price: Number(goods.value.price)
  })
  const { trackEvent } = useTracking()
  trackEvent('add_cart', { goodsId: goods.value.id, goodsName: goods.value.name, price: goods.value.price })
  showToast('已加入购物车')
}

function buyNow() {
  addCart()
  goCart()
}

watch(
  () => route.query.id,
  (newVal) => {
    if (newVal) {
      goodsId.value = newVal
      loadDetail()
    }
  }
)

async function loadDetail() {
  loading.value = true
  try {
    const res = await getGoodsDetail(goodsId.value)
    if (res) {
      goods.value = res
      const { trackEvent } = useTracking()
      trackEvent('browse_goods', { goodsId: res.id, goodsName: res.name })
    }

    const albumRes = await getGoodsAlbum({ goods_id: goodsId.value })
    if (albumRes && albumRes.length) {
      albumList.value = albumRes.map(item => item.picture)
    }
  } catch (e) {
    console.error('Failed to load goods detail', e)
    goods.value = null
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (goodsId.value) {
    loadDetail()
  } else {
    loading.value = false
  }
})
</script>

<style lang="scss" scoped>
.goods-detail-page {
  padding-bottom: 120px;
}

.detail-swipe {
  width: 100%;
}

.detail-img {
  display: block;
  width: 100%;
  height: 400px;
  object-fit: cover;
}

.detail-info {
  background: #fff;
  padding: 15px;
  margin-bottom: 10px;
}

.detail-name {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin: 0 0 10px 0;
}

.detail-price {
  margin: 0 0 10px 0;
}

.price-symbol {
  font-size: 14px;
  color: #FF8000;
}

.price-value {
  font-size: 28px;
  font-weight: bold;
  color: #FF8000;
}

.detail-spec {
  font-size: 14px;
  color: #666;
  margin: 0 0 5px 0;
}

.detail-stock {
  font-size: 14px;
  color: #999;
  margin: 0;
}

.detail-desc {
  background: #fff;
  padding: 15px;
  margin-bottom: 60px;
}

.desc-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.desc-content {
  font-size: 14px;
  line-height: 1.8;
  color: #666;

  :deep(img) {
    max-width: 100%;
    height: auto;
  }
}

.not-found {
  padding-top: 100px;
}
</style>
