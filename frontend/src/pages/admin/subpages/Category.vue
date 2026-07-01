<template>
  <div class="category-page">
    <div class="toolbar">
      <el-button type="primary" @click="handleAdd">添加分类</el-button>
    </div>

    <el-table
      :data="treeData"
      row-key="id"
      default-expand-all
      border
      stripe
      style="width: 100%"
    >
      <el-table-column prop="id" label="编号" width="80" />
      <el-table-column prop="name" label="分类名称" min-width="150" />
      <el-table-column label="分类图片" width="120" align="center">
        <template #default="{ row }">
          <el-image
            v-if="row.picture"
            :src="row.picture"
            style="width: 50px; height: 50px"
            fit="cover"
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="级别" width="100" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.pid === 0" type="success">一级</el-tag>
          <el-tag v-else type="info">二级</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑分类' : '添加分类'"
      width="500px"
      destroy-on-close
    >
      <CategoryEdit
        ref="editRef"
        :category="currentCategory"
        @success="onSuccess"
      />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCategoryList, deleteCategory } from '../../../api/admin'
import CategoryEdit from '../../../components/admin/CategoryEdit.vue'

const editRef = ref(null)
const categories = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentCategory = ref(null)

const treeData = computed(() => {
  const roots = categories.value.filter(c => c.pid === 0 || !c.pid)
  const map = {}
  categories.value.forEach(c => { map[c.id] = { ...c, children: [] } })
  categories.value.forEach(c => {
    if (c.pid && map[c.pid]) {
      map[c.pid].children.push(map[c.id])
    }
  })
  return roots.map(c => ({ ...c, children: c.pid ? undefined : (map[c.id]?.children || []) }))
})

async function loadList() {
  try {
    categories.value = await getCategoryList()
  } catch { /* ignore */ }
}

function handleAdd() {
  isEdit.value = false
  currentCategory.value = null
  dialogVisible.value = true
  setTimeout(() => editRef.value?.resetForm(), 50)
}

function handleEdit(row) {
  isEdit.value = true
  currentCategory.value = { ...row }
  dialogVisible.value = true
}

async function handleDelete(row) {
  // Check for children before deleting
  const children = categories.value.filter(c => c.pid === row.id)
  if (children.length > 0) {
    ElMessage.warning('该分类下有子分类，无法删除')
    return
  }

  try {
    await ElMessageBox.confirm(`确认删除分类「${row.name}」吗？`, '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteCategory(row.id)
    ElMessage.success('删除成功')
    await loadList()
  } catch {
    // cancelled or error
  }
}

function onSuccess() {
  dialogVisible.value = false
  loadList()
}

onMounted(() => {
  loadList()
})
</script>

<style scoped lang="scss">
.category-page {
  padding: 0;
}

.toolbar {
  margin-bottom: 16px;
}
</style>
