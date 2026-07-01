<template>
  <div class="goods-page">
    <div class="toolbar">
      <el-button type="primary" @click="dialogVisible = true; isEdit = false; resetFormData()">
        添加商品
      </el-button>
    </div>

    <el-table :data="goodsList" border stripe style="width: 100%" v-loading="loading">
      <el-table-column label="商品图片" width="100" align="center">
        <template #default="{ row }">
          <el-image
            v-if="row.picture"
            :src="row.picture"
            style="width: 60px; height: 60px"
            fit="cover"
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="商品名称" min-width="180" show-overflow-tooltip />
      <el-table-column label="价格" width="120" align="center">
        <template #default="{ row }">
          ¥{{ row.price }}
        </template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="100" align="center" />
      <el-table-column label="分类" width="150" align="center">
        <template #default="{ row }">
          {{ categoryName(row.category_id) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[5, 10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadList"
        @current-change="loadList"
      />
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑商品' : '添加商品'"
      width="650px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品分类" prop="category_id">
          <el-select v-model="form.category_id" placeholder="请选择分类" style="width: 100%">
            <el-option
              v-for="cat in allCategories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="库存" prop="stock">
              <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="商品规格" prop="spec">
          <el-input v-model="form.spec" placeholder="如：500g/袋" />
        </el-form-item>
        <el-form-item label="商品图片">
          <el-upload
            :http-request="handleUpload"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeUpload"
            :show-file-list="false"
            accept="image/*"
          >
            <el-button type="primary">选择图片</el-button>
          </el-upload>
          <img v-if="form.picture" :src="form.picture" class="preview-img" />
        </el-form-item>
        <el-form-item label="商品描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入商品描述" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">
            {{ isEdit ? '保存' : '添加' }}
          </el-button>
          <el-button @click="resetFormData">重置</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getGoodsList, getCategoryList, addGoods, saveGoods, deleteGoods, uploadPicture } from '../../../api/admin'

const goodsList = ref([])
const allCategories = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({
  name: '',
  category_id: null,
  price: 0,
  stock: 0,
  spec: '',
  picture: '',
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

async function handleUpload(options) {
  try {
    const res = await uploadPicture('goods', options.file)
    handleUploadSuccess(res)
  } catch {
    handleUploadError()
  }
}


function categoryName(id) {
  const cat = allCategories.value.find(c => c.id === id)
  return cat ? cat.name : '未分类'
}

async function loadList() {
  loading.value = true
  try {
    const res = await getGoodsList(currentPage.value, pageSize.value)
    goodsList.value = res.list || []
    total.value = res.total || 0
  } catch {
    goodsList.value = []
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  try {
    allCategories.value = await getCategoryList()
  } catch { /* ignore */ }
}

async function handleEdit(row) {
  isEdit.value = true
  form.name = row.name || ''
  form.category_id = row.category_id || null
  form.price = row.price || 0
  form.stock = row.stock || 0
  form.spec = row.spec || ''
  form.picture = row.picture || ''
  form.description = row.description || ''
  form.id = row.id
  dialogVisible.value = true
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确认删除商品「${row.name}」吗？`, '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteGoods(row.id)
    ElMessage.success('删除成功')
    await loadList()
  } catch { /* cancelled */ }
}

function resetFormData() {
  form.name = ''
  form.category_id = null
  form.price = 0
  form.stock = 0
  form.spec = ''
  form.picture = ''
  form.description = ''
  form.id = undefined
  formRef.value?.clearValidate()
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const payload = {
      name: form.name,
      category_id: form.category_id || 0,
      price: form.price,
      stock: form.stock,
      spec: form.spec,
      picture: form.picture,
      description: form.description
    }

    if (isEdit.value) {
      await saveGoods(form.id, payload)
      ElMessage.success('修改成功')
    } else {
      await addGoods(payload)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    await loadList()
  } catch {
    // interceptor handles error
  } finally {
    submitting.value = false
  }
}

function handleUploadSuccess(res) {
  if (res?.url) {
    form.picture = res.url
    ElMessage.success('上传成功')
  } else {
    ElMessage.error('上传失败')
  }
}

function handleUploadError() {
  ElMessage.error('上传失败')
}

function beforeUpload(file) {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  return true
}

onMounted(() => {
  loadList()
  loadCategories()
})
</script>

<style scoped lang="scss">
.goods-page {
  padding: 0;
}

.toolbar {
  margin-bottom: 16px;
}

.pagination-wrapper {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.preview-img {
  display: block;
  margin-top: 8px;
  width: 100px;
  height: 100px;
  object-fit: cover;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}
</style>
