<template>
  <el-container class="layout-container">
    <el-header class="layout-header">
      <AdminHeader />
    </el-header>
    <el-container>
      <el-aside width="200px" class="layout-aside">
        <AdminAside />
      </el-aside>
      <el-main class="layout-main">
        <el-card shadow="never" class="main-card">
          <router-view />
        </el-card>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import AdminHeader from '../../components/admin/AdminHeader.vue'
import AdminAside from '../../components/admin/AdminAside.vue'
</script>

<style scoped lang="scss">
.layout-container {
  height: 100vh;
}

.layout-header {
  padding: 0;
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
}

.layout-aside {
  background: #545c64;
  overflow-y: auto;
}

.layout-main {
  background: #f0f2f5;
  padding: 20px;
}

.main-card {
  min-height: calc(100vh - 100px);
}
</style>
