<template>
  <div class="admin-header">
    <div class="header-left">
      <span class="navbar-title">微商城后台管理系统</span>
    </div>
    <div class="header-right">
      <el-dropdown trigger="click" @command="handleCommand">
        <span class="user-info">
          <el-avatar :size="36" :src="store.adminAvatar" />
          <span class="username">{{ store.adminName }}</span>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">个人中心</el-dropdown-item>
            <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdmin } from '../../api/admin'
import { useAdminStore } from '../../stores/admin'

const router = useRouter()
const store = useAdminStore()

onMounted(async () => {
  try {
    const data = await getAdmin()
    store.setAdmin(data)
  } catch {
    // interceptor handles error
  }
})

function handleCommand(command) {
  if (command === 'profile') {
    router.push('/admin/setting')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确认退出登录吗？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      store.logout()
      ElMessage.success('已退出登录')
      router.push('/admin/login')
    }).catch(() => {})
  }
}
</script>

<style scoped lang="scss">
.admin-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 60px;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
}

.navbar-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.username {
  margin-left: 8px;
  font-size: 14px;
  color: #303133;
}
</style>
