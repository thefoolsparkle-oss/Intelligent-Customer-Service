<template>
  <div class="orders-page">
    <van-nav-bar title="我的订单" left-text="返回" left-arrow @click-left="router.back()" />

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多了"
        :error="error"
        error-text="请求失败，点击重新加载"
        @load="onLoad"
      >
        <div class="order-card" v-for="order in orderList" :key="order.id">
          <div class="order-header">
            <span class="order-no">订单号：{{ order.order_no }}</span>
            <van-tag :color="statusColor(order.status)">
              {{ statusText(order.status) }}
            </van-tag>
          </div>
          <van-card
            v-for="item in order.goodsList"
            :key="item.id"
            :thumb="item.picture"
            :title="item.name"
            :price="'¥' + item.price"
            :num="item.quantity"
          />
          <div class="order-footer">
            <span class="order-amount">合计：¥{{ order.total_amount }}</span>
            <span class="order-time">{{ formatTime(order.create_time) }}</span>
            <van-button
              v-if="order.status === 0"
              size="small"
              round
              type="primary"
              color="#FF8000"
              @click="handlePay(order.id)"
            >
              去支付
            </van-button>
          </div>
        </div>
        <van-empty v-if="!loading && finished && orderList.length === 0" description="暂无订单" />
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getOrderList, payOrder } from '@/api'

const router = useRouter()

const orderList = ref([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const error = ref(false)

function onLoad() {
  fetchOrders()
}

function onRefresh() {
  finished.value = false
  orderList.value = []
  nextTick(() => {
    fetchOrders()
  })
}

async function fetchOrders() {
  try {
    const res = await getOrderList()
    orderList.value = res || []
  } catch (e) {
    showToast('网络错误')
    error.value = true
  } finally {
    loading.value = false
    finished.value = true
    refreshing.value = false
  }
}

async function handlePay(orderId) {
  console.log('[Pay] orderId value:', orderId, 'type:', typeof orderId)
  try {
    const res = await payOrder({ orderId })
    if (res) {
      showToast('支付成功')
      fetchOrders()
    } else {
      showToast('支付失败')
    }
  } catch (e) {
    showToast('网络错误')
  }
}


function formatTime(timestamp) {
  if (!timestamp) return ''
  const d = new Date(timestamp)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

function statusText(status) {
  const map = ['待付款', '待发货', '待收货', '已完成', '已取消']
  return map[status] || '未知'
}

function statusColor(status) {
  const map = ['#FF8000', '#1989FA', '#07C160', '#999', '#999']
  return map[status] || '#999'
}

onMounted(() => {
  fetchOrders()
})
</script>

<style lang="scss" scoped>
.orders-page {
  min-height: 100vh;
  background: #f7f8fa;
}

.order-card {
  background: #fff;
  margin: 12px 16px;
  border-radius: 8px;
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px 0;
  font-size: 12px;
  color: #999;

  .order-no {
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.order-footer {
  display: flex;
  align-items: center;
  padding: 8px 16px 12px;
  font-size: 12px;
  color: #999;

  .order-amount {
    color: #333;
    font-weight: bold;
    font-size: 14px;
    margin-right: auto;
  }

  .order-time {
    margin-right: 12px;
  }
}
</style>
