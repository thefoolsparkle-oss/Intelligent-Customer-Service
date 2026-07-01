<template>
  <div class="index-page">
    <el-card shadow="never" class="welcome-card">
      <div class="welcome-info">
        <el-avatar :size="64" :src="store.adminAvatar" />
        <div class="welcome-text">
          <h3>欢迎回来，{{ store.adminName }}</h3>
          <p class="login-time">登录时间：{{ loginTime }}</p>
          <p class="login-place">登录地点：{{ loginPlace }}</p>
        </div>
      </div>
    </el-card>

    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" style="border-top: 3px solid #409eff">
          <div class="stat-value" style="color: #409eff">{{ formatNumber(pvVal) }}</div>
          <div class="stat-label">页面浏览量 (PV)</div>
          <div class="stat-sub">今日累计</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" style="border-top: 3px solid #67c23a">
          <div class="stat-value" style="color: #67c23a">{{ formatNumber(uvVal) }}</div>
          <div class="stat-label">独立访客 (UV)</div>
          <div class="stat-sub">今日累计</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" style="border-top: 3px solid #e6a23c">
          <div class="stat-value" style="color: #e6a23c">{{ formatNumber(dauVal) }}</div>
          <div class="stat-label">日活跃用户 (DAU)</div>
          <div class="stat-sub">今日累计</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" style="border-top: 3px solid #f56c6c">
          <div class="stat-value" style="color: #f56c6c">¥{{ formatNumber(gmvVal) }}</div>
          <div class="stat-label">成交总额 (GMV)</div>
          <div class="stat-sub">累计已支付</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="stats-row">
      <el-col :span="12">
        <el-card shadow="hover" class="stat-card stat-card-sm" style="border-top: 3px solid #909399">
          <div class="stat-value-sm" style="color: #909399">{{ goodsCount }}</div>
          <div class="stat-label">商品数量</div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="stat-card stat-card-sm" style="border-top: 3px solid #909399">
          <div class="stat-value-sm" style="color: #909399">{{ categoryCount }}</div>
          <div class="stat-label">分类数量</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts-row">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>PV / UV 7日趋势</template>
          <div ref="trafficChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>销售额 7日趋势</template>
          <div ref="gmvChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { useAdminStore } from '../../../stores/admin'
import { getGoodsList, getCategoryList, getSalesTrend, getPvUvTrend, getDauTrend, getGmvTotal } from '../../../api/admin'

const store = useAdminStore()

const loginTime = ref(new Date().toLocaleString())
const loginPlace = ref('局域网')
const goodsCount = ref(0)
const categoryCount = ref(0)
const pvVal = ref(0)
const uvVal = ref(0)
const dauVal = ref(0)
const gmvVal = ref(0)

const pvUvData = ref([])
const dauData = ref([])
const salesChartData = ref({ labels: [], amounts: [] })

const trafficChartRef = ref(null)
const gmvChartRef = ref(null)

let charts = []

async function loadData() {
  try {
    const goodsRes = await getGoodsList(1, 1)
    goodsCount.value = goodsRes.total || 0
  } catch { /* ignore */ }

  try {
    const cats = await getCategoryList()
    categoryCount.value = cats.length || 0
  } catch { /* ignore */ }

  try {
    const trend = await getPvUvTrend(7)
    if (trend && trend.length > 0) {
      const latest = trend[trend.length - 1]
      pvVal.value = Number(latest.pv) || 0
      uvVal.value = Number(latest.uv) || 0
      pvUvData.value = trend
    }
  } catch { /* ignore */ }

  try {
    const dauTrend = await getDauTrend(7)
    if (dauTrend && dauTrend.length > 0) {
      const latest = dauTrend[dauTrend.length - 1]
      dauVal.value = Number(latest.dau) || 0
      dauData.value = dauTrend
    }
  } catch { /* ignore */ }

  try {
    const gmv = await getGmvTotal()
    if (gmv && gmv.total !== undefined) {
      gmvVal.value = Number(gmv.total) || 0
    }
  } catch { /* ignore */ }

  try {
    const trend = await getSalesTrend(7)
    if (trend && trend.length > 0) {
      salesChartData.value = {
        labels: trend.map(t => {
          const day = String(t.day || '')
          return day.length > 5 ? day.substring(5) : day
        }),
        amounts: trend.map(t => Number(t.amount) || 0)
      }
    }
  } catch { /* ignore */ }
}

function formatNumber(num) {
  if (num >= 10000) return (num / 10000).toFixed(1) + '万'
  return num.toLocaleString()
}

function initCharts() {
  if (!trafficChartRef.value && !gmvChartRef.value) return

  if (trafficChartRef.value) {
    const tc = echarts.init(trafficChartRef.value)
    const days = pvUvData.value.map(d => {
      const day = String(d.day || '')
      return day.length > 5 ? day.substring(5) : day
    })
    const pvs = pvUvData.value.map(d => Number(d.pv) || 0)
    const uvs = pvUvData.value.map(d => Number(d.uv) || 0)
    tc.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['PV', 'UV'] },
      xAxis: { type: 'category', data: days },
      yAxis: [
        { type: 'value', name: 'PV', min: 0 },
        { type: 'value', name: 'UV', min: 0 }
      ],
      series: [
        {
          name: 'PV',
          type: 'bar',
          data: pvs,
          itemStyle: { color: '#409eff', borderRadius: [4, 4, 0, 0] },
          barWidth: '40%'
        },
        {
          name: 'UV',
          type: 'line',
          yAxisIndex: 1,
          data: uvs,
          smooth: true,
          lineStyle: { color: '#67c23a', width: 3 },
          itemStyle: { color: '#67c23a' },
          areaStyle: {
            color: {
              type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
              colorStops: [
                { offset: 0, color: 'rgba(103,194,58,0.3)' },
                { offset: 1, color: 'rgba(103,194,58,0.05)' }
              ]
            }
          }
        }
      ]
    })
    charts.push(tc)
  }

  if (gmvChartRef.value) {
    const gc = echarts.init(gmvChartRef.value)
    gc.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: salesChartData.value.labels },
      yAxis: { type: 'value', name: '金额(元)' },
      series: [{
        data: salesChartData.value.amounts,
        type: 'bar',
        barWidth: '50%',
        itemStyle: {
          color: {
            type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: '#e6a23c' },
              { offset: 1, color: '#f4d19b' }
            ]
          },
          borderRadius: [4, 4, 0, 0]
        }
      }]
    })
    charts.push(gc)
  }
}

function handleResize() {
  charts.forEach(c => c.resize())
}

onMounted(async () => {
  await loadData()
  await nextTick()
  initCharts()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c.dispose())
  charts = []
})
</script>

<style scoped lang="scss">
.index-page {
  padding: 0;
}

.welcome-card {
  margin-bottom: 20px;
}

.welcome-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.welcome-text {
  h3 {
    margin: 0 0 8px;
    font-size: 18px;
    color: #303133;
  }

  p {
    margin: 4px 0;
    font-size: 13px;
    color: #909399;
  }
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;

  .stat-value {
    font-size: 36px;
    font-weight: bold;
    color: #409eff;
  }

  .stat-label {
    margin-top: 8px;
    font-size: 14px;
    color: #606266;
  }
}

.charts-row {
  margin-bottom: 0;
}
.stat-card {
  min-height: 100px;
  cursor: default;

  .stat-sub {
    margin-top: 4px;
    font-size: 12px;
    color: #c0c4cc;
  }
}

.stat-card-sm {
  min-height: 80px;

  .stat-value-sm {
    font-size: 28px;
    font-weight: bold;
  }
}

</style>
