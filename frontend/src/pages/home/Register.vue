<template>
  <div class="register-page">
    <van-nav-bar title="注册" left-arrow @click-left="router.push('/login')" />

    <div class="register-form">
      <van-form @submit="handleRegister">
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
          <van-field
            v-model="confirmPassword"
            type="password"
            name="confirmPassword"
            label="确认密码"
            placeholder="请再次输入密码"
            :rules="confirmRules"
          />
        </van-cell-group>

        <div style="margin: 16px 16px 0">
          <van-button round block type="primary" native-type="submit">
            注册
          </van-button>
        </div>
      </van-form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showSuccessToast, showFailToast } from 'vant'
import { register, getUser } from '@/api'
import { useTokenStore } from '@/stores/token'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const tokenStore = useTokenStore()
const userStore = useUserStore()

const username = ref('')
const password = ref('')
const confirmPassword = ref('')

const usernameRules = [
  { required: true, message: '请输入用户名' },
  { pattern: /^.{3,16}$/, message: '用户名长度为3-16个字符' }
]

const passwordRules = [
  { required: true, message: '请输入密码' },
  { pattern: /^.{6,24}$/, message: '密码长度为6-24个字符' }
]

const confirmRules = [
  { required: true, message: '请确认密码' },
  {
    validator: (val) => val === password.value,
    message: '两次输入的密码不一致'
  }
]

async function handleRegister(values) {
  const loading = showToast({
    type: 'loading',
    message: '注册中...',
    duration: 0
  })

  try {
    const res = await register({
      username: values.username,
      password: values.password
    })

    if (res) {
      tokenStore.updateToken(res.token)
      userStore.updateUser({ isLogin: true, username: values.username, avatar: '', coldstartDone: false })

      const userRes = await getUser()
      if (userRes) {
        userStore.updateUser({
          isLogin: true,
          username: userRes.username || values.username,
          avatar: userRes.avatar || '',
          coldstartDone: userRes.coldstart_done ?? false
        })
      }

      showSuccessToast('注册成功')
      router.push({ name: 'coldstartCategory', query: { from: 'register' } })
    } else {
      showFailToast('注册失败')
    }
  } catch (e) {
    showFailToast('注册失败: ' + (e.message || '未知错误'))
  } finally {
    loading.close()
  }
}
</script>

<style lang="scss" scoped>
.register-page {
  background: #f5f6fa;
  min-height: 100vh;

  .register-form {
    padding-top: 30px;
  }
}
</style>
