<template>
  <div class="chat-log-page">
    <div class="page-header">
      <h2>客服记录</h2>
      <div class="header-actions">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width:260px;margin-right:12px;"
        />
        <el-input v-model="keyword" placeholder="搜索用户ID" style="width:180px;margin-right:12px;" clearable />
        <el-button type="primary" @click="loadData">查询</el-button>
      </div>
    </div>

    <el-table :data="sessions" v-loading="loading" stripe style="width:100%">
      <el-table-column prop="id" label="会话ID" width="80" />
      <el-table-column prop="userId" label="用户ID" width="80" />
      <el-table-column prop="title" label="会话标题" min-width="200" />
      <el-table-column prop="messageCount" label="消息数" width="80" align="center" />
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column prop="updateTime" label="最后活动" width="170" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="viewMessages(row)">查看消息</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="page"
      :page-size="pageSize"
      :total="total"
      layout="prev, pager, next, total"
      @current-change="loadData"
      style="margin-top:16px;justify-content:flex-end;"
    />

    <el-dialog v-model="msgDialogVisible" :title="'会话 #' + currentSessionId + ' 消息'" width="700px">
      <div class="stats-bar" v-if="stats">
        <span>总对话数：{{ stats.sessionCount || '-' }}</span>
        <span style="margin-left:20px;">总消息数：{{ stats.totalMessages || '-' }}</span>
        <span style="margin-left:20px;">今日消息：{{ stats.todayMessages || '-' }}</span>
      </div>
      <el-table :data="messages" v-loading="msgLoading" stripe max-height="500">
        <el-table-column prop="role" label="角色" width="80">
          <template #default="{ row }">
            <el-tag :type="row.role === 'user' ? '' : 'success'" size="small">
              {{ row.role === 'user' ? '用户' : '助手' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容" min-width="300">
          <template #default="{ row }">
            <span class="msg-preview">{{ row.content }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="msgType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag size="small">{{ row.msgType || 'text' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="160" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getChatSessions, getChatMessages, getChatStats } from '@/api/admin'

const sessions = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dateRange = ref(null)
const keyword = ref('')
const msgDialogVisible = ref(false)
const msgLoading = ref(false)
const messages = ref([])
const currentSessionId = ref(null)
const stats = ref(null)

async function loadData() {
  loading.value = true
  try {
    const params = { page: page.value, pageSize: pageSize.value }
    if (keyword.value) params.userId = keyword.value
    if (dateRange.value) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await getChatSessions(params)
    if (res) {
      sessions.value = res.records || []
      total.value = res.total || 0
    }
  } finally {
    loading.value = false
  }
}

async function loadStats() {
  try {
    stats.value = await getChatStats()
  } catch {
    // stats not critical
  }
}

async function viewMessages(row) {
  currentSessionId.value = row.id
  msgDialogVisible.value = true
  msgLoading.value = true
  try {
    const res = await getChatMessages({ sessionId: row.id })
    if (res) {
      messages.value = res.records || []
    }
  } finally {
    msgLoading.value = false
  }
}

onMounted(() => {
  loadData()
  loadStats()
})
</script>

<style scoped lang="scss">
.chat-log-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;

    h2 { margin: 0; font-size: 18px; }

    .header-actions { display: flex; align-items: center; }
  }

  .msg-preview {
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
    word-break: break-all;
  }

  .stats-bar {
    margin-bottom: 12px;
    padding: 8px 12px;
    background: #f0f9ff;
    border-radius: 4px;
    font-size: 13px;
    color: #666;
  }
}
</style>
