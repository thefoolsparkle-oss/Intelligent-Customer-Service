<template>
  <div class="login-page">
    <el-card class="login-card" shadow="always">
      <h2 class="login-title">微商城管理后台</h2>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="80px"
        @keyup.enter="handleLogin"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            placeholder="请输入密码"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleLogin">
            登录
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../../api/admin'
import { useTokenStore } from '../../stores/token'
import { useAdminStore } from '../../stores/admin'

const router = useRouter()
const store = useAdminStore()
const tokenStore = useTokenStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 12, message: '用户名长度在 3 到 12 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 24, message: '密码长度在 6 到 24 个字符', trigger: 'blur' }
  ]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const data = await login(form.username, form.password)
    store.setToken(data.token)
    tokenStore.updateToken(data.token)
    ElMessage.success('登录成功')
    router.push('/admin/index')
  } catch {
    // error already handled by interceptor
  } finally {
    loading.value = false
  }
}

function handleReset() {
  formRef.value.resetFields()
}
</script>

<style scoped lang="scss">
.login-page {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: url('/images/loginBg.jpg') no-repeat center center / cover;
}

.login-card {
  width: 420px;
}

.login-title {
  text-align: center;
  margin-bottom: 24px;
  font-size: 22px;
  color: #333;
}
</style>
