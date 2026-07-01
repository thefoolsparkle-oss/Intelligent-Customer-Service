<template>
  <router-view />
  <TabBar v-if="showTabBar" />
</template>

<script setup>
import { useRoute } from 'vue-router'
import { computed } from 'vue'
import TabBar from '@/components/home/TabBar.vue'
const route = useRoute()

const TAB_BAR_ROUTES = new Set(['home', 'homeCategory', 'chat', 'cart', 'user'])
const showTabBar = computed(() => TAB_BAR_ROUTES.has(route.name))
</script>
