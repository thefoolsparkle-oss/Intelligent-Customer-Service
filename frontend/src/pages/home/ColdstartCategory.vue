<template>
  <div class="coldstart-category-page">
    <div class="header">
      <h2>选择你喜欢的商品类别</h2>
      <p>选择感兴趣的类别，为你推荐精选好物</p>
    </div>

    <div class="category-grid">
      <div
        v-for="cat in topCategories"
        :key="cat.id"
        class="category-chip"
        :class="{ selected: selectedIds.includes(cat.id) }"
        @click="toggleCategory(cat.id)"
      >
        <div class="chip-icon">{{ cat.name.charAt(0) }}</div>
        <div class="chip-name">{{ cat.name }}</div>
      </div>
    </div>

    <div class="bottom-bar">
      <van-button plain type="default" class="skip-btn" @click="handleSkip">跳过</van-button>
      <van-button type="primary" :disabled="selectedIds.length === 0" class="next-btn" @click="handleNext">
        下一步
      </van-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast } from 'vant'
import { getCategoryList, saveColdstartPreferences } from '@/api'
import { useTracking } from '@/composables/useTracking'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const { trackEvent } = useTracking()
const userStore = useUserStore()

const topCategories = ref([])
const selectedIds = ref([])

function toggleCategory(id) {
  const idx = selectedIds.value.indexOf(id)
  if (idx === -1) {
    selectedIds.value.push(id)
  } else {
    selectedIds.value.splice(idx, 1)
  }
}

async function handleNext() {
  if (selectedIds.value.length === 0) {
    showToast('请至少选择一个类别')
    return
  }

  try {
    await saveColdstartPreferences({ category_ids: selectedIds.value })
  } catch (e) {
    console.error('Failed to save preferences', e)
  }

  // Mark coldstart complete once preferences saved
  userStore.coldstartDone = true
  trackEvent('coldstart_category_select', { category_ids: selectedIds.value })
  router.push({
    name: 'coldstartRecommend',
    query: { from: 'register', category_ids: selectedIds.value.join(',') }
  })
}

async function handleSkip() {
  trackEvent('coldstart_category_skip', {})
  router.push({ name: 'coldstartRecommend', query: { from: 'register' } })
}

onMounted(async () => {
  trackEvent('coldstart_category_view', { from: route.query.from })
  try {
    const res = await getCategoryList()
    if (res && res.length) {
      topCategories.value = res.filter(item => item.pid === 0)
    }
  } catch (e) {
    console.error('Failed to load categories', e)
  }
})
</script>

<style lang="scss" scoped>
.coldstart-category-page {
  min-height: 100vh;
  background: #fff;
  padding: 40px 20px 80px;

  .header {
    text-align: center;
    margin-bottom: 32px;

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

  .category-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
  }

  .category-chip {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 16px 8px;
    border-radius: 12px;
    background: #f5f6fa;
    cursor: pointer;
    transition: all 0.2s;
    border: 2px solid transparent;

    &:active {
      transform: scale(0.96);
    }

    &.selected {
      background: #fff6e5;
      border-color: #ff8000;

      .chip-icon {
        background: #ff8000;
        color: #fff;
      }

      .chip-name {
        color: #ff8000;
        font-weight: 600;
      }
    }

    .chip-icon {
      width: 44px;
      height: 44px;
      border-radius: 50%;
      background: #e8e8e8;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 18px;
      color: #666;
      margin-bottom: 8px;
    }

    .chip-name {
      font-size: 13px;
      color: #333;
    }
  }

  .bottom-bar {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    display: flex;
    padding: 12px 20px;
    padding-bottom: calc(12px + env(safe-area-inset-bottom));
    background: #fff;
    box-shadow: 0 -2px 10px rgba(0,0,0,0.05);
    gap: 12px;

    .skip-btn {
      flex: 1;
    }

    .next-btn {
      flex: 2;
    }
  }
}
</style>
