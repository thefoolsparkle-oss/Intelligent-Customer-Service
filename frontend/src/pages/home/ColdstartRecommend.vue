<template>
  <div class="coldstart-recommend-page">
    <div class="header">
      <h2>为你推荐</h2>
      <p>基于你的选择，精选以下好物</p>
    </div>

    <div v-if="groups.length === 0 && !loading" class="empty-state">
      <van-empty description="暂无推荐">
        <van-button type="primary" size="small" @click="goHome">进入首页</van-button>
      </van-empty>
    </div>

    <div v-if="loading" class="loading-state">
      <van-loading size="24px">加载中...</van-loading>
    </div>

    <div v-for="group in groups" :key="group.category_id" class="section">
      <div class="section-title">{{ group.category_name }} · 为你推荐</div>
      <div class="goods-grid">
        <div
          v-for="goods in group.goods"
          :key="goods.id"
          class="goods-card"
          @click="goDetail(goods.id)"
        >
          <van-image :src="goods.picture" class="goods-img" />
          <div class="goods-info">
            <div class="goods-name">{{ goods.name }}</div>
            <div class="goods-price">¥{{ goods.price }}</div>
          </div>
        </div>
      </div>
    </div>

    <div class="bottom-bar">
      <van-button plain type="default" class="skip-btn" @click="handleSkip">跳过</van-button>
      <van-button type="primary" class="enter-btn" @click="goHome">进入首页</van-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getColdstartRecommend } from '@/api'
import { useUserStore } from '@/stores/user'
import { useTracking } from '@/composables/useTracking'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const { trackEvent } = useTracking()

const groups = ref([])
const loading = ref(true)

function goDetail(id) {
  router.push({ name: 'goodsDetail', query: { id } })
}

function goHome() {
  trackEvent('coldstart_complete', { category_ids: route.query.category_ids || '' })
  userStore.coldstartDone = true
  router.push({ name: 'home' })
}

function handleSkip() {
  trackEvent('coldstart_recommend_skip', {})
  userStore.coldstartDone = true
  router.push({ name: 'home' })
}

onMounted(async () => {
  trackEvent('coldstart_recommend_view', { category_ids: route.query.category_ids })
  try {
    const res = await getColdstartRecommend({ category_ids: route.query.category_ids || '' })
    if (res && res.groups) {
      groups.value = res.groups
    }
  } catch (e) {
    console.error('Failed to load recommendations', e)
  } finally {
    loading.value = false
  }
})
</script>

<style lang="scss" scoped>
.coldstart-recommend-page {
  min-height: 100vh;
  background: #f5f6fa;
  padding: 40px 16px 80px;

  .header {
    text-align: center;
    margin-bottom: 24px;

    h2 {
      font-size: 22px;
      font-weight: 600;
      color: #333;
      margin: 0 0 8px;
    }

    p {
      font-size: 14px;
      color: #999;
      margin: 0;
    }
  }

  .loading-state {
    display: flex;
    justify-content: center;
    padding: 60px 0;
  }

  .section {
    margin-bottom: 20px;

    .section-title {
      font-size: 16px;
      font-weight: 600;
      color: #333;
      margin-bottom: 12px;
      padding-left: 4px;
    }

    .goods-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 10px;
    }

    .goods-card {
      background: #fff;
      border-radius: 10px;
      overflow: hidden;
      box-shadow: 0 1px 4px rgba(0,0,0,0.06);
      cursor: pointer;

      &:active {
        opacity: 0.85;
      }

      .goods-img {
        width: 100%;
        height: 160px;
        display: block;

        :deep(img) {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }
      }

      .goods-info {
        padding: 8px 10px 10px;
      }

      .goods-name {
        font-size: 13px;
        color: #333;
        line-height: 1.3;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
        margin-bottom: 4px;
      }

      .goods-price {
        font-size: 16px;
        font-weight: 600;
        color: #ff8000;
      }
    }
  }

  .bottom-bar {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    display: flex;
    padding: 12px 16px;
    padding-bottom: calc(12px + env(safe-area-inset-bottom));
    background: #fff;
    box-shadow: 0 -2px 10px rgba(0,0,0,0.05);
    gap: 12px;

    .skip-btn {
      flex: 1;
    }

    .enter-btn {
      flex: 2;
    }
  }
}
</style>
