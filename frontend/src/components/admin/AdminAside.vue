<template>
  <el-menu
    :default-active="activeRoute"
    router
    background-color="#545c64"
    text-color="#fff"
    active-text-color="#ffd04b"
    class="admin-menu"
  >
    <el-menu-item index="/admin/index">
      <el-icon><HomeFilled /></el-icon>
      <span>首页</span>
    </el-menu-item>
    <el-menu-item index="/admin/category">
      <el-icon><IconMenu /></el-icon>
      <span>分类管理</span>
    </el-menu-item>
    <el-menu-item index="/admin/goods">
      <el-icon><Goods /></el-icon>
      <span>商品管理</span>
    </el-menu-item>
    <el-menu-item index="/admin/event-track">
      <el-icon><DataAnalysis /></el-icon>
      <span>事件追踪</span>
    </el-menu-item>
    <el-menu-item index="/admin/dashboard">
      <el-icon><DataBoard /></el-icon>
      <span>数据看板</span>
    </el-menu-item>
    <el-menu-item index="/admin/recommend">
      <el-icon><DataLine /></el-icon>
      <span>推荐管理</span>
    </el-menu-item>
    <el-menu-item index="/admin/user-profile">
      <el-icon><User /></el-icon>
      <span>用户画像</span>
    </el-menu-item>
    <el-menu-item index="/admin/chat-log">
      <el-icon><ChatDotSquare /></el-icon>
      <span>客服记录</span>
    </el-menu-item>
    <el-menu-item index="/admin/knowledge">
      <el-icon><Notebook /></el-icon>
      <span>知识库</span>
    </el-menu-item>
    <el-menu-item index="/admin/setting">
      <el-icon><Setting /></el-icon>
      <span>个人中心</span>
    </el-menu-item>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import {
  HomeFilled,
  Menu as IconMenu,
  Goods,
  Setting,
  DataAnalysis,
  User,
  DataLine,
  DataBoard,
  ChatDotSquare,
  Notebook
} from '@element-plus/icons-vue'

const route = useRoute()

const activeRoute = computed(() => route.path)
</script>

<style scoped lang="scss">
.admin-menu {
  border-right: none;
  height: 100%;

  .el-menu-item {
    font-size: 14px;

    &.is-active {
      background: linear-gradient(135deg, #409eff, #337ecc) !important;
      color: #fff !important;
    }
  }
}
</style>
