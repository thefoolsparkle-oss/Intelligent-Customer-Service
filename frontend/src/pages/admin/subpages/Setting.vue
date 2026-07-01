<template>
  <div class="setting-page">
    <el-row :gutter="30">
      <!-- Left column: avatar upload -->
      <el-col :span="10">
        <el-card shadow="never">
          <template #header>修改头像</template>
          <div class="avatar-section">
            <div class="current-avatar">
              <el-avatar :size="120" :src="store.adminAvatar" />
            </div>
            <el-upload
              :action="uploadUrl"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :on-error="handleAvatarError"
              :before-upload="beforeUpload"
              accept="image/*"
            >
              <el-button size="small" type="primary">上传头像</el-button>
            </el-upload>
          </div>
        </el-card>
      </el-col>

      <!-- Right column: change password -->
      <el-col :span="14">
        <el-card shadow="never">
          <template #header>修改密码</template>
          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            label-width="120px"
            style="max-width: 400px"
          >
            <el-form-item label="新密码" prop="password">
              <el-input v-model="passwordForm.password" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="passwordLoading" @click="handleChangePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="30" style="margin-top: 20px">
      <el-col :span="24">
        <el-card shadow="never">
          <template #header>AI 服务配置</template>
          <div v-if="savedHint" style="margin-bottom:12px; display:flex; align-items:center; gap:8px">
            <el-tag type="success" size="small" effect="plain" style="height:22px">已保存</el-tag>
            <code style="font-size:12px; color:#606266">{{ savedHint }}</code>
            <el-button size="small" text type="danger" :disabled="loading" @click="handleClear">清除</el-button>
          </div>
          <el-form :model="form" label-width="200px" style="max-width:640px">
            <el-form-item label="API Key">
              <el-input v-model="form.apiKey" type="password" show-password :placeholder="placeholders.apiKey" :disabled="loading" />
            </el-form-item>
            <el-form-item label="Base URL">
              <el-input v-model="form.baseUrl" :placeholder="placeholders.baseUrl" :disabled="loading" />
            </el-form-item>
            <el-form-item label="对话模型 (Chat Model)">
              <el-input v-model="form.chatModel" :placeholder="placeholders.chatModel" :disabled="loading" />
            </el-form-item>
            <el-form-item label="视觉模型 (Vision Model)">
              <el-input v-model="form.visionModel" :placeholder="placeholders.visionModel" :disabled="loading" />
            </el-form-item>
            <el-form-item label="语音识别模型 (ASR Model)">
              <el-input v-model="form.asrModel" :placeholder="placeholders.asrModel" :disabled="loading" />
            </el-form-item>
            <el-form-item label="图片生成模型 (Image Gen Model)">
              <el-input v-model="form.imageGenModel" :placeholder="placeholders.imageGenModel" :disabled="loading" />
            </el-form-item>
            <el-form-item label="向量嵌入模型 (Embedding Model)">
              <el-input v-model="form.embeddingModel" :placeholder="placeholders.embeddingModel" :disabled="loading" />
            </el-form-item>
            <el-form-item label="工具调用 (Tool Call)">
              <el-switch
                v-model="form.toolCallEnabled"
                active-text="启用"
                inactive-text="禁用"
                :disabled="loading"
              />
            </el-form-item>
            <el-form-item label="系统提示词">
              <el-input v-model="form.systemPrompt" type="textarea" :rows="4"
                placeholder="留空使用默认提示词" :disabled="loading" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="loading" @click="handleSave">保存</el-button>
              <el-button @click="loadAiConfig" :disabled="loading">刷新</el-button>
              <el-button @click="handleTest" :loading="testLoading" :disabled="loading">测试连接</el-button>
            </el-form-item>
            <el-form-item v-if="testResult" label=" ">
              <div style="width:100%">
                <el-alert
                  :title="testResult.message"
                  :type="testResult.status === 'ok' ? 'success' : 'error'"
                  show-icon
                  :closable="true"
                  @close="testResult = null"
                />
                <div v-if="testResult.detail" style="margin-top:8px; padding:8px; background:#f5f7fa; border-radius:4px; font-size:12px; font-family:monospace; white-space:pre-wrap; word-break:break-all; color:#333; max-height:300px; overflow:auto">
                  <div v-for="(v,k) in testResult.detail" :key="k" style="margin-bottom:4px">
                    <span style="color:#909399">{{ k }}:</span> {{ v }}
                  </div>
                </div>
              </div>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { changePassword, changeAvatar, getAiConfig, saveAiConfig, testAiConnection } from '../../../api/admin'
import { useAdminStore } from '../../../stores/admin'

const router = useRouter()
const store = useAdminStore()

const form = reactive({
  apiKey: '',
  baseUrl: '',
  chatModel: '',
  visionModel: '',
  asrModel: '',
  imageGenModel: '',
  embeddingModel: '',
  toolCallEnabled: false,
  systemPrompt: ''
})
const placeholders = reactive({
  apiKey: '',
  baseUrl: '',
  chatModel: '',
  visionModel: '',
  asrModel: '',
  imageGenModel: '',
  embeddingModel: '',
  toolCallEnabled: '',
  systemPrompt: ''
})
const loading = ref(false)
const testLoading = ref(false)
const savedHint = ref('')
const testResult = ref(null)

async function loadAiConfig() {
  try {
    const res = await getAiConfig()
    if (res) {
      form.apiKey = res.apiKey || ''
      form.baseUrl = res.baseUrl || ''
      form.chatModel = res.chatModel || ''
      form.visionModel = res.visionModel || ''
      form.asrModel = res.asrModel || ''
      form.imageGenModel = res.imageGenModel || ''
      form.embeddingModel = res.embeddingModel || ''
      form.toolCallEnabled = res.toolCallEnabled === 'true'
      form.systemPrompt = res.systemPrompt || ''
      placeholders.baseUrl = res.baseUrl || 'https://api.siliconflow.cn/v1'
      placeholders.chatModel = res.chatModel || '默认'
      placeholders.visionModel = res.visionModel || '默认'
      placeholders.asrModel = res.asrModel || '默认'
      placeholders.imageGenModel = res.imageGenModel || '默认'
      placeholders.embeddingModel = res.embeddingModel || '默认'
      savedHint.value = res.apiKey ? '已配置' : '未配置'
    }
  } catch (e) {
    ElMessage.error('加载 AI 配置失败')
  }
}

async function handleSave() {
  loading.value = true
  try {
    const data = { ...form }
    if (data.apiKey && data.apiKey.startsWith('••••••••')) {
      delete data.apiKey
    }
    await saveAiConfig(data)
    ElMessage.success('AI 配置已保存')
    await loadAiConfig()
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    loading.value = false
  }
}

async function handleTest() {
  testLoading.value = true
  testResult.value = null
  try {
    const res = await testAiConnection()
    if (res) {
      testResult.value = {
        status: res.status || 'error',
        message: res.message || '未知结果',
        detail: res
      }
    }
  } catch (e) {
    testResult.value = { status: 'error', message: '请求失败', detail: null }
  } finally {
    testLoading.value = false
  }
}

async function handleClear() {
  try {
    await saveAiConfig({ apiKey: '' })
    form.apiKey = ''
    savedHint.value = '未配置'
    ElMessage.success('API Key 已清除')
  } catch (e) {
    ElMessage.error('清除失败')
  }
}

loadAiConfig()

const passwordFormRef = ref(null)
const passwordLoading = ref(false)

const passwordForm = reactive({
  password: '',
  confirmPassword: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== passwordForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  password: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 24, message: '密码长度在 6 到 24 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const uploadUrl = computed(() => 'http://127.0.0.1:8080/admin/upload/picture?type=avatar')

const uploadHeaders = computed(() => {
  const token = localStorage.getItem('adminToken')
  return token ? { jwt: token } : {}
})

async function handleAvatarSuccess(res) {
  if (res.errno === 0 && res.data?.url) {
    const avatarUrl = 'http://127.0.0.1:8080/' + res.data.url
    try {
      await changeAvatar(avatarUrl)
      store.setAdmin({ ...store, avatar: avatarUrl })
      ElMessage.success('头像修改成功')
    } catch {
      ElMessage.error('头像更新失败')
    }
  } else {
    ElMessage.error(res.errmsg || '上传失败')
  }
}

function handleAvatarError() {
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

async function handleChangePassword() {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return

  passwordLoading.value = true
  try {
    await changePassword(passwordForm.password)
    ElMessage.success('密码修改成功，请重新登录')
    store.logout()
    router.push('/admin/login')
  } catch {
    // interceptor handles error
  } finally {
    passwordLoading.value = false
  }
}
</script>

<style scoped lang="scss">
.setting-page {
  padding: 0;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.current-avatar {
  margin-bottom: 8px;
}
</style>
