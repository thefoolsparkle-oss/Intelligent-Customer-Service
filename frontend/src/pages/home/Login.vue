<template>
  <div class="login-page">
    <h2 class="login-title">用户登录</h2>
    <van-form @submit="handleLogin">
      <van-cell-group inset>
        <van-field
          v-model="username"
          name="username"
          label="用户名"
          placeholder="请输入用户名"
          :rules="usernameRules"
        />
        <van-field
          v-model="password"
          type="password"
          name="password"
          label="密码"
          placeholder="请输入密码"
          :rules="passwordRules"
        />
      </van-cell-group>

      <div style="margin: 16px">
        <van-button round block type="primary" color="#FF8000" native-type="submit">
          登录
        </van-button>
      </div>
    </van-form>

    <p class="register-tip">
      还没有账号？
      <router-link to="/register" class="register-link">立即注册</router-link>
    </p>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showSuccessToast, showFailToast } from 'vant'
import { login, getUser } from '@/api'
import { useTokenStore } from '@/stores/token'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const tokenStore = useTokenStore()
const userStore = useUserStore()

const username = ref('demo1')
const password = ref('123456')

const usernameRules = [
  { required: true, message: '请输入用户名' },
  { pattern: /^.{3,16}$/, message: '用户名长度为3-16个字符' }
]

const passwordRules = [
  { required: true, message: '请输入密码' },
  { pattern: /^.{6,24}$/, message: '密码长度为6-24个字符' }
]

async function handleLogin(values) {
  const loading = showToast({
    type: 'loading',
    message: '登录中...',
    duration: 0
  })

  try {
    console.log('[Login] submitting credentials:', values.username)
    const res = await login({
      username: values.username,
      password: values.password
    })
    console.log('[Login] login API response:', res)

    if (res) {
      tokenStore.updateToken(res.token)
      console.log('[Login] token received')
      console.log('[Login] token store:', tokenStore.token)
      console.log('[Login] token type:', typeof tokenStore.token, 'length:', tokenStore.token?.length)

      userStore.updateUser({ isLogin: true, username: values.username, avatar: '', coldstartDone: false })
      console.log('[Login] user store:', userStore.user)

      console.log('[Login] fetching user profile...')
      const userRes = await getUser()
      console.log('[Login] getUser response:', userRes)
      if (userRes) {
        userStore.updateUser({
          isLogin: true,
          username: userRes.username || values.username,
          avatar: userRes.avatar || '',
          coldstartDone: userRes.coldstart_done ?? false
        })
        console.log('[Login] user store after update:', userStore.user)
      }

      console.log('[Login] navigating to user page')
      showSuccessToast('登录成功')
      router.push({ name: 'user' })
    } else {
      console.warn('[Login] login API returned falsy response')
      showFailToast('登录失败')
    }
  } catch (e) {
    console.error('[Login] login error:', e)
    showFailToast('登录失败: ' + (e.message || '未知错误'))
  } finally {
    loading.close()
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  padding: 40px 16px;
}

.login-title {
  text-align: center;
  font-size: 24px;
  color: #333;
  margin-bottom: 30px;
}

.register-tip {
  text-align: center;
  font-size: 14px;
  color: #999;
}

.register-link {
  color: #FF8000;
  text-decoration: none;
}
</style>
