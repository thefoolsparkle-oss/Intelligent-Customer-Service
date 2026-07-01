<template>
  <div class="cart-page" v-if="cartStore.items.length > 0">
    <div class="cart-list">
      <div class="cart-item" v-for="item in cartStore.items" :key="item.id">
        <van-image :src="item.picture" class="item-img" />
        <div class="item-info">
          <p class="item-name">{{ item.name }}</p>
          <p class="item-price">¥{{ item.price }}</p>
        </div>
        <div class="item-actions">
          <van-button size="small" round plain @click="cartStore.updateQuantity(item.id, -1)">−</van-button>
          <span class="item-qty">{{ item.quantity }}</span>
          <van-button size="small" round plain @click="cartStore.updateQuantity(item.id, 1)">+</van-button>
        </div>
      </div>
    </div>

    <div class="cart-footer">
      <span class="cart-total">合计: ¥{{ cartStore.totalPrice.toFixed(2) }}</span>
      <van-button round type="danger" color="#FF8000" @click="checkout">结算</van-button>
    </div>
  </div>

  <div class="cart-empty" v-else>
    <img :src="emptyImg" class="cart-empty-img" />
    <p class="cart-empty-text">购物车是空的</p>
    <van-button type="primary" round color="#FF8000" @click="goHome">
      去逛逛
    </van-button>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { useCartStore } from '@/stores/cart'
import { createOrder } from '@/api'
import { useTracking } from '@/composables/useTracking'
import emptyImg from '@/assets/images/cart_empty.png'

const router = useRouter()
const cartStore = useCartStore()

function goHome() {
  router.push({ name: 'home' })
}

async function checkout() {
  if (cartStore.items.length === 0) {
    showToast('购物车为空')
    return
  }
  const data = cartStore.items.map(item => ({
    goodsId: item.id,
    quantity: item.quantity
  }))
  const { trackEvent } = useTracking()
  trackEvent('create_order_pre', {
    items: cartStore.items.map(i => ({ goodsId: i.id, goodsName: i.name, quantity: i.quantity }))
  })
  try {
    const res = await createOrder(data)
    if (res) {
      showToast('下单成功')
      cartStore.clearCart()
      router.push({ name: 'orders' })
    } else {
      showToast('下单失败')
    }
  } catch (e) {
    showToast('网络错误')
  }
}
</script>

<style lang="scss" scoped>
.cart-list {
  padding: 10px;
  padding-bottom: 70px;
}

.cart-item {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 8px;
  padding: 10px;
  margin-bottom: 10px;
}

.item-img {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  flex-shrink: 0;
}

.item-info {
  flex: 1;
  padding: 0 12px;
  min-width: 0;
}

.item-name {
  font-size: 14px;
  color: #333;
  margin: 0 0 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-price {
  font-size: 16px;
  font-weight: bold;
  color: #FF8000;
  margin: 0;
}

.item-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.item-qty {
  font-size: 16px;
  color: #333;
  min-width: 24px;
  text-align: center;
}

.cart-footer {
  position: fixed;
  bottom: 50px;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  padding: 10px 16px;
  box-shadow: 0 -2px 6px rgba(0,0,0,0.05);
}

.cart-total {
  font-size: 16px;
  font-weight: bold;
  color: #FF8000;
}

.cart-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding-top: 100px;
}

.cart-empty-img {
  width: 120px;
  height: 120px;
  margin-bottom: 20px;
}

.cart-empty-text {
  font-size: 14px;
  color: #999;
  margin-bottom: 20px;
}
</style>
