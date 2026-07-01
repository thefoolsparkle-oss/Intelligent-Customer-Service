<template>
  <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
    <el-form-item label="分类名称" prop="name">
      <el-input v-model="form.name" placeholder="请输入分类名称" />
    </el-form-item>

    <el-form-item label="二级分类">
      <el-radio-group v-model="isSub">
        <el-radio :label="false">一级分类</el-radio>
        <el-radio :label="true">二级分类</el-radio>
      </el-radio-group>
    </el-form-item>

    <el-form-item v-if="isSub" label="上级分类" prop="pid">
      <el-select v-model="form.pid" placeholder="请选择上级分类" style="width: 100%">
        <el-option
          v-for="cat in parentCategories"
          :key="cat.id"
          :label="cat.name"
          :value="cat.id"
        />
      </el-select>
    </el-form-item>

    <el-form-item label="分类图片">
      <el-upload
        :action="uploadUrl"
        :headers="uploadHeaders"
        :on-success="handleUploadSuccess"
        :on-error="handleUploadError"
        :before-upload="beforeUpload"
        :show-file-list="false"
        accept="image/*"
      >
        <el-button type="primary">选择图片</el-button>
        <template #tip>
          <div class="el-upload__tip">支持jpg/png，不超过2MB</div>
        </template>
      </el-upload>
      <img v-if="form.picture" :src="form.picture" class="preview-img" />
    </el-form-item>

    <el-form-item>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">
        {{ isEdit ? '保存' : '添加' }}
      </el-button>
      <el-button @click="resetForm">重置</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { addCategory, saveCategory, getCategoryList } from '../../api/admin'

const props = defineProps({
  category: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['success'])

const formRef = ref(null)
const submitting = ref(false)
const isSub = ref(false)
const parentCategories = ref([])
const allCategories = ref([])

const form = reactive({
  name: '',
  pid: null,
  picture: ''
})

const isEdit = computed(() => !!props.category?.id)

const uploadUrl = computed(() => 'http://127.0.0.1:8080/admin/upload/picture?type=category')

const uploadHeaders = computed(() => {
  const token = localStorage.getItem('adminToken')
  return token ? { jwt: token } : {}
})

const rules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' }
  ],
  pid: [
    { required: true, message: '请选择上级分类', trigger: 'change' }
  ]
}

watch(() => props.category, (val) => {
  if (val) {
    form.name = val.name || ''
    form.picture = val.picture || ''
    form.pid = val.pid || null
    isSub.value = val.pid !== 0 && !!val.pid
  }
}, { immediate: true })

async function loadCategories() {
  try {
    allCategories.value = await getCategoryList()
    // Only top-level categories can be parents
    parentCategories.value = allCategories.value.filter(c => c.pid === 0 || !c.pid)
  } catch { /* ignore */ }
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const payload = {
      name: form.name,
      picture: form.picture,
      pid: isSub.value ? (form.pid || 0) : 0
    }

    if (isEdit.value) {
      await saveCategory(props.category.id, payload)
      ElMessage.success('修改成功')
    } else {
      await addCategory(payload)
      ElMessage.success('添加成功')
    }
    emit('success')
  } catch {
    // interceptor handles error
  } finally {
    submitting.value = false
  }
}

function resetForm() {
  form.name = ''
  form.picture = ''
  form.pid = null
  isSub.value = false
  formRef.value?.clearValidate()
}

function handleUploadSuccess(res) {
  if (res.errno === 0 && res.data?.url) {
    form.picture = 'http://127.0.0.1:8080/' + res.data.url
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.errmsg || '上传失败')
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

defineExpose({ resetForm })

onMounted(() => {
  loadCategories()
})
</script>

<style scoped lang="scss">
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
