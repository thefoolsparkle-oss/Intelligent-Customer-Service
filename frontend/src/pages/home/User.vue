<template>
  <div class="user-page">
    <div class="user-head-bg">
      <div class="user-info" v-if="user.isLogin">
        <img :src="userAvatar" class="user-avatar" />
        <div class="user-detail">
          <p class="user-name">{{ user.username }}</p>
          <van-button size="small" round plain color="#fff" @click="handleLogout">
            退出登录
          </van-button>
        </div>
      </div>
      <div class="user-info" v-else>
        <img :src="defaultAvatar" class="user-avatar" />
        <div class="user-detail">
          <router-link to="/login" class="login-link">登录</router-link>
          <span class="split">/</span>
          <router-link to="/register" class="login-link">注册</router-link>
        </div>
      </div>
    </div>

    <div class="order-status">
      <div
        class="order-item"
        v-for="(item, index) in orderStatus"
        :key="index"
        @click="goOrders(item.text)"
      >
        <van-icon :name="item.icon" class="order-icon" />
        <span class="order-text">{{ item.text }}</span>
      </div>
    </div>

    <van-cell-group>
      <van-cell title="全部订单" icon="orders-o" is-link @click="goOrders('all')" />
      <van-cell title="我的积分" icon="star-o" is-link @click="goPage('积分')" />
      <van-cell title="我的优惠券" icon="coupon-o" is-link @click="goPage('优惠券')" />
      <van-cell title="我的红包" icon="gem-o" is-link @click="goPage('红包')" />
    </van-cell-group>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useTokenStore } from '@/stores/token'
import { showToast } from 'vant'
import defaultAvatar from '@/assets/images/avatar_default.png'

const router = useRouter()
const userStore = useUserStore()
const tokenStore = useTokenStore()

console.log('[User] setup — user store:', JSON.parse(JSON.stringify(userStore.user)))
console.log('[User] setup — token:', tokenStore.token ? 'present' : 'empty')

const user = computed(() => userStore.user)
const userAvatar = computed(() => user.value.avatar || defaultAvatar)

const orderStatus = [
  { icon: 'clock-o', text: '待付款' },
  { icon: 'logistics', text: '待收货' },
  { icon: 'chat-o', text: '待评价' },
  { icon: 'exchange', text: '退换/售后' }
]

function handleLogout() {
  tokenStore.removeToken()
  userStore.removeUser()
  router.push({ name: 'userLogin' })
}

function goOrders(status) {
  router.push({ name: 'orders', query: { status } })
}

function goPage(name) {
  showToast(name + '功能待实现')
}
</script>

<style lang="scss" scoped>
.user-page {
  padding-bottom: 50px;
}

.user-head-bg {
  background: url('@/assets/images/user_head_bg.png') no-repeat center center;
  background-size: cover;
  padding: 40px 20px;
}

.user-info {
  display: flex;
  align-items: center;
}

.user-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.6);
  object-fit: cover;
}

.user-detail {
  margin-left: 15px;
}

.user-name {
  font-size: 20px;
  font-weight: bold;
  color: #fff;
  margin: 0 0 10px 0;
}

.login-link {
  font-size: 18px;
  color: #fff;
  text-decoration: none;
}

.split {
  color: #fff;
  font-size: 18px;
  margin: 0 5px;
}

.order-status {
  display: flex;
  justify-content: space-around;
  background: #fff;
  padding: 15px 0;
  margin-bottom: 10px;
}

.order-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
}

.order-icon {
  font-size: 24px;
  color: #333;
  margin-bottom: 5px;
}

.order-text {
  font-size: 12px;
  color: #666;
}
</style>
