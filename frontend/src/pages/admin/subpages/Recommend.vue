<template>
  <div class="recommend-page">
    <!-- Top section: user selector + generate -->
    <el-card shadow="never" class="section-card">
      <template #header>
        <span class="card-header">推荐生成</span>
      </template>
      <div class="top-bar">
        <el-select v-model="selectedUserId" placeholder="选择用户" class="user-select">
          <el-option
            v-for="i in 8"
            :key="i"
            :label="'demo' + i"
            :value="i"
          />
        </el-select>
        <el-button type="primary" :loading="loading" @click="doGenerate">
          {{ loading ? '生成中...' : '生成推荐' }}
        </el-button>
      </div>
    </el-card>

    <!-- Middle section: mixed recommendation results -->
    <el-card v-if="mixedList.length" shadow="never" class="section-card">
      <template #header>
        <span class="card-header">混合推荐结果</span>
      </template>
      <el-row :gutter="20">
        <el-col
          v-for="item in mixedList"
          :key="item.goods_id"
          :xs="12"
          :sm="8"
          :md="6"
          :lg="4"
          class="goods-col"
        >
          <el-card shadow="hover" class="goods-card" :body-style="{ padding: '14px' }">
            <div class="goods-picture">
              <img v-if="item.picture" :src="item.picture" class="goods-img" />
              <el-empty v-else :image-size="60" description="暂无图片" />
            </div>
            <div class="goods-name">{{ item.goods_name }}</div>
            <div class="goods-meta">
              <span class="goods-price">¥{{ item.price }}</span>
              <el-tag :type="scoreType(item.score)" size="small">{{ item.score.toFixed(1) }}</el-tag>
            </div>
            <div class="goods-reason">{{ item.reason }}</div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <!-- Bottom section: strategy comparison -->
    <el-card shadow="never" class="section-card">
      <template #header>
        <span class="card-header">策略对比</span>
      </template>
      <el-button type="warning" :loading="compareLoading" @click="loadStrategies">
        {{ compareLoading ? '加载中...' : '对比各策略' }}
      </el-button>

      <el-row v-if="strategies.length" :gutter="20" class="strategy-row">
        <el-col
          v-for="s in strategies"
          :key="s.key"
          :span="6"
        >
          <el-card shadow="hover" class="strategy-card" :body-style="{ padding: '12px' }">
            <template #header>
              <div class="strategy-header">
                <span class="strategy-label">{{ s.label }}</span>
                <el-tag size="small" type="info">{{ s.weight }}</el-tag>
              </div>
            </template>
            <div v-if="s.items.length === 0" class="strategy-empty">暂无推荐</div>
            <div
              v-for="item in s.items"
              :key="item.goods_id"
              class="strategy-item"
            >
              <span class="strategy-item-name">{{ item.goods_name }}</span>
              <span class="strategy-item-score" :style="{ color: scoreColor(item.score) }">{{ item.score.toFixed(1) }}</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { generateRecommend, getRecommendStrategies } from '@/api/admin'

const selectedUserId = ref(1)
const loading = ref(false)
const compareLoading = ref(false)
const mixedList = ref([])

const strategies = ref([])

function scoreType(score) {
  if (score >= 0.8) return 'success'
  if (score >= 0.6) return 'primary'
  if (score >= 0.4) return 'warning'
  return 'danger'
}

function scoreColor(score) {
  if (score >= 0.8) return '#67c23a'
  if (score >= 0.6) return '#409eff'
  if (score >= 0.4) return '#e6a23c'
  return '#f56c6c'
}

async function generate() {
  loading.value = true
  try {
    const res = await generateRecommend(selectedUserId.value)
    mixedList.value = Array.isArray(res) ? res : []
  } catch {
    mixedList.value = []
  } finally {
    loading.value = false
  }
}

async function loadStrategies() {
  compareLoading.value = true
  try {
    const res = await getRecommendStrategies(selectedUserId.value)
    strategies.value = [
      { key: 'cf', label: '协同过滤 (CF)', weight: '0.3', items: res.cf || [] },
      { key: 'cb', label: '内容推荐 (CB)', weight: '0.3', items: res.cb || [] },
      { key: 'hot', label: '热门推荐', weight: '0.2', items: res.hot || [] },
      { key: 'mixed', label: '混合策略', weight: '1.0', items: res.mixed || [] }
    ]
  } catch {
    strategies.value = []
  } finally {
    compareLoading.value = false
  }
}

function doGenerate() {
  mixedList.value = []
  strategies.value = []
  generate()
}
</script>

<style scoped lang="scss">
.recommend-page {
  .section-card {
    margin-bottom: 20px;

    .card-header {
      font-weight: 600;
    }
  }

  .top-bar {
    display: flex;
    align-items: center;
    gap: 16px;

    .user-select {
      width: 200px;
    }
  }

  .goods-col {
    margin-bottom: 20px;
  }

  .goods-card {
    height: 100%;

    .goods-picture {
      height: 120px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: #fafafa;
      border-radius: 4px;
      margin-bottom: 10px;

      .goods-img {
        width: 100%;
        height: auto;
        max-height: 120px;
        object-fit: contain;
      }
    }

    .goods-name {
      font-size: 14px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 6px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .goods-meta {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 6px;

      .goods-price {
        font-size: 16px;
        font-weight: 700;
        color: #f56c6c;
      }
    }

    .goods-reason {
      font-size: 12px;
      color: #909399;
      line-height: 1.4;
    }
  }

  .strategy-row {
    margin-top: 20px;
  }

  .strategy-card {
    .strategy-header {
      display: flex;
      align-items: center;
      justify-content: space-between;

      .strategy-label {
        font-size: 13px;
        font-weight: 600;
      }
    }

    .strategy-empty {
      color: #c0c4cc;
      font-size: 13px;
      text-align: center;
      padding: 16px 0;
    }

    .strategy-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 6px 0;
      border-bottom: 1px solid #f0f0f0;

      &:last-child {
        border-bottom: none;
      }

      .strategy-item-name {
        font-size: 13px;
        color: #606266;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        flex: 1;
        margin-right: 8px;
      }

      .strategy-item-score {
        font-size: 13px;
        font-weight: 600;
        flex-shrink: 0;
      }
    }
  }
}
</style>
