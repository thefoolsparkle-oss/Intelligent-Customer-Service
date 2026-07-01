<template>
  <div class="knowledge-page">
    <div class="page-header">
      <h2>知识库管理</h2>
      <div class="header-actions">
        <el-select v-model="categoryFilter" placeholder="全部分类" clearable style="width:140px;margin-right:12px;">
          <el-option label="全部分类" value="" />
          <el-option label="通用" value="general" />
          <el-option label="退换货" value="return" />
          <el-option label="发货" value="delivery" />
          <el-option label="支付" value="payment" />
          <el-option label="商品" value="product" />
        </el-select>
        <el-button type="primary" @click="openAddDialog">新增知识</el-button>
        <el-button @click="handleRebuild" :loading="rebuilding">重算向量</el-button>
      </div>
    </div>

    <el-table :data="knowledgeList" v-loading="loading" stripe style="width:100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="标题" min-width="180" />
      <el-table-column prop="category" label="分类" width="100">
        <template #default="{ row }">
          <el-tag :type="categoryTag(row.category)" size="small">{{ categoryLabel(row.category) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="内容" min-width="300">
        <template #default="{ row }">
          <span class="content-preview">{{ row.content }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="enabled" label="状态" width="80">
        <template #default="{ row }">
          <el-switch :model-value="!!row.enabled" @change="(val) => toggleEnabled(row, val)" />
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openEditDialog(row)">编辑</el-button>
          <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑知识' : '新增知识'" width="700px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题" required>
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.category">
            <el-option label="通用" value="general" />
            <el-option label="退换货" value="return" />
            <el-option label="发货" value="delivery" />
            <el-option label="支付" value="payment" />
            <el-option label="商品" value="product" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="form.content" type="textarea" :rows="8" placeholder="请输入知识内容" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.enabled" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getKnowledgeList, getKnowledge, addKnowledge, saveKnowledge, deleteKnowledge, rebuildEmbeddings } from '@/api/admin'

const knowledgeList = ref([])
const loading = ref(false)
const saving = ref(false)
const rebuilding = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const categoryFilter = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const form = ref({ title: '', category: 'general', content: '', enabled: true })

function categoryLabel(cat) {
  const map = { general: '通用', return: '退换货', delivery: '发货', payment: '支付', product: '商品' }
  return map[cat] || cat
}

function categoryTag(cat) {
  const map = { general: 'info', return: 'danger', delivery: 'warning', payment: 'success', product: 'primary' }
  return map[cat] || 'info'
}

async function loadData() {
  loading.value = true
  try {
    const res = await getKnowledgeList({ page: page.value, pageSize: pageSize.value, category: categoryFilter.value })
    if (res) {
      knowledgeList.value = res.records || res.list || []
      total.value = res.total || 0
    }
  } finally {
    loading.value = false
  }
}

function openAddDialog() {
  isEdit.value = false
  editId.value = null
  form.value = { title: '', category: 'general', content: '', enabled: true }
  dialogVisible.value = true
}

async function openEditDialog(row) {
  isEdit.value = true
  editId.value = row.id
  try {
    const detail = await getKnowledge(row.id)
    if (detail) {
      form.value = {
        title: detail.title || '',
        category: detail.category || 'general',
        content: detail.content || '',
        enabled: !!detail.enabled
      }
    }
  } catch {
    form.value = { title: row.title, category: row.category, content: row.content, enabled: !!row.enabled }
  }
  dialogVisible.value = true
}

async function handleSave() {
  if (!form.value.title || !form.value.content) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  saving.value = true
  try {
    const data = {
      title: form.value.title,
      category: form.value.category,
      content: form.value.content,
      enabled: form.value.enabled ? 1 : 0
    }
    if (isEdit.value && editId.value) {
      await saveKnowledge(editId.value, data)
      ElMessage.success('保存成功')
    } else {
      await addKnowledge(data)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    await loadData()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定删除该知识条目？', '确认')
    await deleteKnowledge(row.id)
    ElMessage.success('删除成功')
    await loadData()
  } catch {
    // cancelled
  }
}

async function toggleEnabled(row, val) {
  try {
    await saveKnowledge(row.id, { enabled: val ? 1 : 0 })
    ElMessage.success(val ? '已启用' : '已禁用')
  } catch {
    await loadData()
  }
}

async function handleRebuild() {
  rebuilding.value = true
  try {
    await rebuildEmbeddings()
    ElMessage.success('向量重算完成')
  } finally {
    rebuilding.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.knowledge-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;

    h2 { margin: 0; font-size: 18px; }

    .header-actions { display: flex; align-items: center; }
  }

  .content-preview {
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
    word-break: break-all;
  }
}
</style>
