<template>
  <div class="dashboard-page">
    <!-- Row 1: Sales trend + Category distribution -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <span>销售趋势</span>
          </template>
          <div ref="salesChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <span>分类分布</span>
          </template>
          <div ref="categoryChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Row 2: User segments + Event heatmap + Top goods -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="8">
        <el-card shadow="never">
          <template #header>
            <span>用户分层</span>
          </template>
          <div ref="segmentChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never">
          <template #header>
            <span>事件热力</span>
          </template>
          <div ref="heatmapChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never">
          <template #header>
            <span>热销商品 Top10</span>
          </template>
          <el-table :data="topGoods" stripe size="small" max-height="300" style="width:100%">
            <el-table-column prop="rank" label="#" width="40" />
            <el-table-column prop="name" label="商品名称" min-width="100" show-overflow-tooltip />
            <el-table-column prop="total_qty" label="销量" width="70" align="right" />
            <el-table-column prop="total_amount" label="销售额" width="90" align="right">
              <template #default="{ row }">
                ¥{{ row.total_amount }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getSalesTrend, getCategoryDist, getUserSegments, getEventHeatmap, getTopGoods } from '../../../api/admin'

// ---- Chart refs ----
const salesChartRef = ref(null)
const categoryChartRef = ref(null)
const segmentChartRef = ref(null)
const heatmapChartRef = ref(null)

// ---- Chart instances ----
let salesChart = null
let categoryChart = null
let segmentChart = null
let heatmapChart = null

// ---- Data ----
const topGoods = ref([])

// ---- Init ----
onMounted(async () => {
  await nextTick()
  await Promise.all([
    loadSalesTrend(),
    loadCategoryDist(),
    loadUserSegments(),
    loadEventHeatmap(),
    loadTopGoods()
  ])
})

onUnmounted(() => {
  salesChart?.dispose()
  categoryChart?.dispose()
  segmentChart?.dispose()
  heatmapChart?.dispose()
})

// ---- Helpers ----
function initChart(ref) {
  if (!ref) return null
  return echarts.init(ref)
}

// ---- Sales trend (line) ----
async function loadSalesTrend() {
  const data = await getSalesTrend()
  if (!data) return
  salesChart = initChart(salesChartRef.value)
  if (!salesChart) return

  const days = data.map(d => d.day.slice(5))
  const amounts = data.map(d => parseFloat(d.amount || 0))
  salesChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: days, axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', axisLabel: { formatter: '¥{value}' } },
    series: [{ type: 'line', data: amounts, smooth: true, lineStyle: { color: '#409eff' }, areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(64,158,255,0.3)' }, { offset: 1, color: 'rgba(64,158,255,0.05)' }]) } }]
  })
}

// ---- Category distribution (bar) ----
async function loadCategoryDist() {
  const data = await getCategoryDist()
  if (!data) return
  categoryChart = initChart(categoryChartRef.value)
  if (!categoryChart) return

  const names = data.map(d => d.name)
  const amounts = data.map(d => parseFloat(d.amount || 0))
  categoryChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: names, axisLabel: { fontSize: 11, rotate: 20 } },
    yAxis: { type: 'value', axisLabel: { formatter: '¥{value}' } },
    series: [{ type: 'bar', data: amounts, itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#409eff' }, { offset: 1, color: '#79bbff' }]) } }]
  })
}

// ---- User segments (pie) ----
async function loadUserSegments() {
  const data = await getUserSegments()
  if (!data) return
  segmentChart = initChart(segmentChartRef.value)
  if (!segmentChart) return

  const pieData = data.map(d => ({ name: d.name, value: parseInt(d.value || 0) }))
  segmentChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    series: [{
      type: 'pie',
      radius: ['30%', '60%'],
      center: ['50%', '50%'],
      data: pieData,
      label: { formatter: '{b}\n{d}%', fontSize: 11 },
      emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.5)' } }
    }]
  })
}

// ---- Event heatmap ----
async function loadEventHeatmap() {
  const data = await getEventHeatmap()
  if (!data) return
  heatmapChart = initChart(heatmapChartRef.value)
  if (!heatmapChart) return

  // weekday: 1=Sun,2=Mon...7=Sat
  const weekMap = { 1: 'Sun', 2: 'Mon', 3: 'Tue', 4: 'Wed', 5: 'Thu', 6: 'Fri', 7: 'Sat' }
  const hours = Array.from({ length: 24 }, (_, i) => i)
  const weekdays = [1, 2, 3, 4, 5, 6, 7]

  // Build lookup: key = "hour,weekday"
  const lookup = {}
  data.forEach(d => {
    lookup[`${d.hour},${d.weekday}`] = parseInt(d.count || 0)
  })

  const heatData = []
  let maxCount = 0
  weekdays.forEach(wd => {
    hours.forEach(h => {
      const count = lookup[`${h},${wd}`] || 0
      if (count > maxCount) maxCount = count
      heatData.push([h, wd, count])
    })
  })

  heatmapChart.setOption({
    tooltip: {
      position: 'top',
      formatter: params => {
        const wd = weekMap[params.value[1]] || params.value[1]
        return `时间: ${wd} ${String(params.value[0]).padStart(2, '0')}:00<br/>事件数: ${params.value[2]}`
      }
    },
    grid: { left: 40, right: 20, top: 20, bottom: 55 },
    xAxis: { type: 'category', data: hours.map(h => `${h}时`), splitArea: { show: true }, axisLabel: { fontSize: 10, interval: 3 } },
    yAxis: { type: 'category', data: ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'], splitArea: { show: true }, axisLabel: { fontSize: 10 } },
    visualMap: { min: 0, max: maxCount || 1, calculable: true, orient: 'horizontal', left: 'center', bottom: 5, inRange: { color: ['#f0f9ff', '#bae0ff', '#69b1ff', '#1677ff', '#002c8c'] } },
    series: [{ type: 'heatmap', data: heatData, label: { show: false }, emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,0,0,0.5)' } } }]
  })
}

// ---- Top goods (table) ----
async function loadTopGoods() {
  const data = await getTopGoods(10)
  if (!data) return
  topGoods.value = data.map((d, i) => ({
    rank: i + 1,
    name: d.name,
    total_qty: parseInt(d.total_qty || 0),
    total_amount: parseFloat(d.total_amount || 0).toFixed(2)
  }))
}
</script>

<style scoped lang="scss">
.dashboard-page {
  .chart-row {
    margin-bottom: 16px;

    &:last-child {
      margin-bottom: 0;
    }
  }

  .chart-container {
    height: 300px;
    width: 100%;
  }

  :deep(.el-card__header) {
    font-size: 14px;
    font-weight: 600;
    padding: 10px 16px;
  }
}
</style>
