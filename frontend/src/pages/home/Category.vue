<template>
  <div class="category-page">
    <div class="category-left">
      <div
        class="left-item"
        :class="{ active: activeIndex === index }"
        v-for="(item, index) in categoryList"
        :key="item.id"
        @click="selectCategory(index)"
      >
        {{ item.name }}
      </div>
    </div>
    <div class="category-right" ref="rightRef" @scroll="onRightScroll">
      <div
        class="right-section"
        v-for="(item, index) in categoryList"
        :key="item.id"
        :ref="el => setRightRef(el, index)"
      >
        <div class="section-title">{{ item.name }}</div>
        <div class="sub-list">
          <div
            class="sub-item"
            v-for="sub in item.children"
            :key="sub.id"
            @click="goGoodsList(sub.id)"
          >
            <img :src="sub.picture" class="sub-img" v-if="sub.picture" />
            <span class="sub-name">{{ sub.name }}</span>
          </div>
          <div class="sub-item placeholder" v-if="!item.children || item.children.length === 0">
            <span class="sub-name">暂无子分类</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCategoryList } from '@/api'

const categoryList = ref([])
const activeIndex = ref(0)
const rightRef = ref(null)
const rightSections = ref([])

function setRightRef(el, index) {
  rightSections.value[index] = el
}

function convertToTree(list) {
  const map = {}
  const tree = []

  list.forEach(item => {
    map[item.id] = { ...item, children: [] }
  })

  list.forEach(item => {
    if (item.pid === 0) {
      tree.push(map[item.id])
    } else if (map[item.pid]) {
      map[item.pid].children.push(map[item.id])
    }
  })

  return tree
}

const router = useRouter()

function goGoodsList(categoryId) {
  router.push({ name: 'goodslist', query: { category_id: categoryId } })
}

function selectCategory(index) {
  activeIndex.value = index
  const el = rightSections.value[index]
  if (rightRef.value && el) {
    rightRef.value.scrollTop = el.offsetTop
  }
}

function onRightScroll() {
  const scrollTop = rightRef.value?.scrollTop || 0
  for (let i = rightSections.value.length - 1; i >= 0; i--) {
    const el = rightSections.value[i]
    if (el && el.offsetTop <= scrollTop + 1) {
      activeIndex.value = i
      break
    }
  }
}

async function loadCategories() {
  try {
    const res = await getCategoryList()
    if (res && res.length) {
      categoryList.value = convertToTree(res)
    }
  } catch (e) {
    console.error('Failed to load categories', e)
  }
}

onMounted(() => {
  loadCategories()
})
</script>

<style lang="scss" scoped>
.category-page {
  display: flex;
  height: calc(100vh - 50px);
  overflow: hidden;
}

.category-left {
  width: 80px;
  background: #f8f8f8;
  overflow-y: auto;
  flex-shrink: 0;
}

.left-item {
  height: 44px;
  line-height: 44px;
  text-align: center;
  font-size: 14px;
  color: #333;
  cursor: pointer;
  border-bottom: 1px solid #eee;

  &.active {
    background: #fff;
    color: #FF8000;
    font-weight: bold;
    border-left: 3px solid #FF8000;
  }
}

.category-right {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
  background: #fff;
}

.right-section {
  margin-bottom: 20px;
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
}

.sub-list {
  display: flex;
  flex-wrap: wrap;
}

.sub-item {
  width: 33.33%;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 15px;
  cursor: pointer;
}

.sub-img {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 8px;
  margin-bottom: 5px;
}

.sub-name {
  font-size: 12px;
  color: #666;
}

.placeholder {
  width: 100%;
  padding: 20px 0;
  text-align: center;
}
</style>
