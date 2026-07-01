<template>
  <div class="user-profile-page">
    <!-- Header with refresh button -->
    <el-card shadow="never" class="header-card">
      <div class="header-content">
        <span class="page-title">用户画像</span>
        <el-button type="primary" @click="handleRefresh" :loading="refreshing">
          刷新画像
        </el-button>
      </div>
    </el-card>

    <!-- User tags section -->
    <el-card shadow="never" class="section-card">
      <template #header>
        <div class="card-header">
          <span>用户标签</span>
        </div>
      </template>

      <el-form :inline="true" :model="tagFilter" class="filter-form">
        <el-form-item label="用户ID">
          <el-input v-model="tagFilter.userId" placeholder="留空查全部" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadTags" :loading="tagsLoading">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table
        :data="tagsList"
        border
        stripe
        style="width: 100%"
        v-loading="tagsLoading"
        empty-text="暂无标签数据"
      >
        <el-table-column prop="user_id" label="用户ID" width="90" align="center" />
        <el-table-column prop="username" label="用户名" min-width="130" />
        <el-table-column label="标签" min-width="320">
          <template #default="{ row }">
            <el-tag
              v-if="row.frequency"
              type="warning"
              class="tag-chip"
            >
              频率: {{ row.frequency }}
            </el-tag>
            <el-tag
              v-if="row.spending_level"
              type="danger"
              class="tag-chip"
            >
              消费: {{ row.spending_level }}
            </el-tag>
            <el-tag
              v-if="row.time_preference"
              type="success"
              class="tag-chip"
            >
              时段: {{ row.time_preference }}
            </el-tag>
            <el-tag
              v-if="row.fav_category"
              type="info"
              class="tag-chip"
            >
              最爱: {{ row.fav_category }}
            </el-tag>
            <span v-if="!row.frequency && !row.spending_level && !row.time_preference && !row.fav_category" class="no-tag">
              暂无标签
            </span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- RFM analysis section -->
    <el-card shadow="never" class="section-card">
      <template #header>
        <div class="card-header">
          <span>RFM 分析</span>
        </div>
      </template>

      <el-table
        :data="rfmList"
        border
        stripe
        style="width: 100%"
        v-loading="rfmLoading"
        empty-text="暂无 RFM 数据">
        <el-table-column prop="user_id" label="用户ID" width="90" align="center" />
        <el-table-column prop="recency" label="最近消费(R)" width="120" align="center" />
        <el-table-column prop="frequency" label="消费频率(F)" width="120" align="center" />
        <el-table-column prop="monetary" label="消费金额(M)" width="140" align="center">
          <template #default="{ row }">
            {{ formatMoney(row.monetary) }}
          </template>
        </el-table-column>
        <el-table-column prop="cluster_name" label="用户分层" width="140" align="center">
          <template #default="{ row }">
            <el-tag :type="clusterColor(row.cluster_name)" size="small">
              {{ row.cluster_name || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="RFM 对比" min-width="220">
          <template #default="{ row }">
            <div class="rfm-bars">
              <div class="rfm-bar-row">
                <span class="rfm-bar-label">R</span>
                <el-progress
                  :percentage="rfmPercent(row, 'recency')"
                  :stroke-width="16"
                  color="#409eff"
                  :format="() => row.recency"
                />
              </div>
              <div class="rfm-bar-row">
                <span class="rfm-bar-label">F</span>
                <el-progress
                  :percentage="rfmPercent(row, 'frequency')"
                  :stroke-width="16"
                  color="#67c23a"
                  :format="() => row.frequency"
                />
              </div>
              <div class="rfm-bar-row">
                <span class="rfm-bar-label">M</span>
                <el-progress
                  :percentage="rfmPercent(row, 'monetary')"
                  :stroke-width="16"
                  color="#e6a23c"
                  :format="() => formatMoney(row.monetary)"
                />
              </div>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { refreshProfiles, getUserTags, getRfmResults } from '../../../api/admin'

const refreshing = ref(false)
const tagsLoading = ref(false)
const rfmLoading = ref(false)

const tagsList = ref([])
const rfmList = ref([])

const tagFilter = reactive({
  userId: ''
})

// ---- Normalize a 0-1 metric from the current dataset ----
const rfmMax = computed(() => {
  const list = rfmList.value
  if (!list.length) return { recency: 1, frequency: 1, monetary: 1 }
  return {
    recency: Math.max(...list.map(r => Number(r.recency) || 0), 1),
    frequency: Math.max(...list.map(r => Number(r.frequency) || 0), 1),
    monetary: Math.max(...list.map(r => Number(r.monetary) || 0), 1)
  }
})

function rfmPercent(row, field) {
  const val = Number(row[field]) || 0
  const maxVal = rfmMax.value[field]
  if (maxVal <= 0) return 0
  // Recency: lower is better → invert the percentage
  if (field === 'recency') {
    return Math.round((1 - val / maxVal) * 100)
  }
  return Math.round((val / maxVal) * 100)
}

function formatMoney(v) {
  if (v === null || v === undefined || v === '') return '-'
  return '¥' + Number(v).toLocaleString('zh-CN', { minimumFractionDigits: 2 })
}

function clusterColor(name) {
  if (!name) return 'info'
  const map = {
    '高价值': 'danger',
    '一般价值': 'warning',
    '低价值': 'info',
    '流失': '',
    '潜力': 'success'
  }
  return map[name] || 'primary'
}

async function handleRefresh() {
  refreshing.value = true
  try {
    await refreshProfiles()
    ElMessage.success('画像刷新成功')
    await Promise.all([loadTags(), loadRfm()])
  } catch {
    ElMessage.error('刷新失败')
  } finally {
    refreshing.value = false
  }
}

async function loadTags() {
  tagsLoading.value = true
  try {
    const params = {}
    if (tagFilter.userId) params.userId = tagFilter.userId
    const res = await getUserTags(params)
    tagsList.value = Array.isArray(res) ? res : (res.list || [])
  } catch {
    tagsList.value = []
  } finally {
    tagsLoading.value = false
  }
}

async function loadRfm() {
  rfmLoading.value = true
  try {
    const res = await getRfmResults()
    rfmList.value = Array.isArray(res) ? res : (res.list || [])
  } catch {
    rfmList.value = []
  } finally {
    rfmLoading.value = false
  }
}

onMounted(() => {
  loadTags()
  loadRfm()
})
</script>

<style scoped lang="scss">
.user-profile-page {
  .header-card {
    margin-bottom: 20px;

    .header-content {
      display: flex;
      align-items: center;
      justify-content: space-between;

      .page-title {
        font-size: 20px;
        font-weight: 600;
        color: #303133;
      }
    }
  }

  .section-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      font-weight: 600;
    }

    .filter-form {
      margin-bottom: 12px;
    }

    .tag-chip {
      margin-right: 6px;
      margin-bottom: 4px;
    }

    .no-tag {
      color: #c0c4cc;
      font-size: 13px;
    }

    .rfm-bars {
      .rfm-bar-row {
        display: flex;
        align-items: center;
        gap: 10px;
        margin-bottom: 6px;

        &:last-child {
          margin-bottom: 0;
        }

        .rfm-bar-label {
          width: 22px;
          font-weight: 700;
          font-size: 13px;
          color: #606266;
          flex-shrink: 0;
        }

        .el-progress {
          flex: 1;
        }
      }
    }
  }
}
</style>
