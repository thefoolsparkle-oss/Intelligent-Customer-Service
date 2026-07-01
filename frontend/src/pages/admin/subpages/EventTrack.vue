<template>
  <div class="event-track-page">
    <!-- Filter bar -->
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="filters">
        <el-form-item label="用户ID">
          <el-input v-model="filters.userId" placeholder="输入用户ID" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="事件类型">
          <el-select v-model="filters.eventType" placeholder="全部类型" clearable style="width: 160px">
            <el-option label="page_view" value="page_view" />
            <el-option label="click" value="click" />
            <el-option label="add_cart" value="add_cart" />
            <el-option label="search" value="search" />
            <el-option label="browse_goods" value="browse_goods" />
            <el-option label="login" value="login" />
            <el-option label="create_order" value="create_order" />
            <el-option label="pay_order" value="pay_order" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 260px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :loading="loading">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Stats row -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value">{{ stats.totalEvents }}</div>
          <div class="stat-label">总事件数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value">{{ stats.pageViewCount }}</div>
          <div class="stat-label">页面浏览</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value">{{ stats.orderCount }}</div>
          <div class="stat-label">订单事件</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value">{{ stats.todayCount }}</div>
          <div class="stat-label">今日事件</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Event table -->
    <el-card shadow="never" class="table-card">
      <el-table :data="eventList" border stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="user_id" label="用户ID" width="100" align="center" />
        <el-table-column prop="event_type" label="事件类型" width="130" align="center">
          <template #default="{ row }">
            <el-tag :type="eventTypeTag(row.event_type)" size="small">{{ row.event_type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="事件数据" min-width="200">
          <template #default="{ row }">
            <span class="event-data">{{ formatEventData(row.event_data) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="source" label="来源" width="100" align="center" />
        <el-table-column prop="event_time" label="事件时间" width="180" align="center" />
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadList"
          @current-change="loadList"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getEventList, getEventStats } from '../../../api/admin'

const loading = ref(false)
const eventList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const filters = reactive({
  userId: '',
  eventType: '',
  startDate: '',
  endDate: ''
})

const dateRange = ref(null)

const stats = reactive({
  totalEvents: 0,
  pageViewCount: 0,
  orderCount: 0,
  todayCount: 0
})

function eventTypeTag(type) {
  const map = {
    page_view: '',
    click: 'primary',
    add_cart: 'warning',
    search: 'info',
    browse_goods: 'success',
    login: 'primary',
    create_order: 'danger',
    pay_order: 'success'
  }
  return map[type] || 'info'
}

function formatEventData(data) {
  if (!data) return '-'
  try {
    const obj = typeof data === 'string' ? JSON.parse(data) : data
    return JSON.stringify(obj)
  } catch {
    return String(data)
  }
}

async function loadList() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }
    if (filters.userId) params.userId = filters.userId
    if (filters.eventType) params.eventType = filters.eventType
    if (filters.startDate) params.startDate = filters.startDate
    if (filters.endDate) params.endDate = filters.endDate

    const res = await getEventList(params)
    eventList.value = res.records || []
    total.value = res.total || 0
  } catch {
    eventList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function loadStats() {
  try {
    const params = {}
    if (filters.startDate) params.startDate = filters.startDate
    if (filters.endDate) params.endDate = filters.endDate

    const res = await getEventStats(params)
    const typeCounts = res.typeCounts || []
    stats.totalEvents = typeCounts.reduce((s, t) => s + (t.cnt || 0), 0)
    stats.pageViewCount = (typeCounts.find(t => t.event_type === 'page_view') || {}).cnt || 0
    const orderTypes = ['create_order', 'pay_order']
    stats.orderCount = typeCounts.filter(t => orderTypes.includes(t.event_type)).reduce((s, t) => s + (t.cnt || 0), 0)
    stats.todayCount = (res.dailyTrend || []).filter(d => {
      return d.day === new Date().toISOString().slice(0, 10)
    }).reduce((s, d) => s + (d.cnt || 0), 0)
  } catch {
    // ignore
  }
}


function handleSearch() {
  if (dateRange.value) {
    filters.startDate = dateRange.value[0]
    filters.endDate = dateRange.value[1]
  } else {
    filters.startDate = ''
    filters.endDate = ''
  }
  currentPage.value = 1
  loadList()
  loadStats()
}

function handleReset() {
  filters.userId = ''
  filters.eventType = ''
  filters.startDate = ''
  filters.endDate = ''
  dateRange.value = null
  currentPage.value = 1
  loadList()
  loadStats()
}

onMounted(() => {
  loadList()
  loadStats()
})
</script>

<style scoped lang="scss">
.event-track-page {
  .filter-card {
    margin-bottom: 20px;
  }

  .stats-row {
    margin-bottom: 20px;

    .stat-card {
      text-align: center;

      .stat-value {
        font-size: 32px;
        font-weight: bold;
        color: #409eff;
      }

      .stat-label {
        font-size: 14px;
        color: #909399;
        margin-top: 8px;
      }
    }
  }

  .table-card {
    .event-data {
      font-family: monospace;
      font-size: 12px;
      color: #606266;
    }
  }

  .pagination-wrapper {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
