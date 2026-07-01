<template>
  <div class="home-grid">
    <van-grid :column-num="5" :square="true" :gutter="5">
      <van-grid-item
        v-for="(item, index) in menuList"
        :key="index"
        :icon="item.icon"
        :text="item.text"
      />
    </van-grid>
  </div>
</template>

<script setup>
import menu1 from '@/assets/images/menu1.png'
import menu2 from '@/assets/images/menu2.png'
import menu3 from '@/assets/images/menu3.png'
import menu4 from '@/assets/images/menu4.png'
import menu5 from '@/assets/images/menu5.png'
import menu6 from '@/assets/images/menu6.png'
import menu7 from '@/assets/images/menu7.png'
import menu8 from '@/assets/images/menu8.png'
import menu9 from '@/assets/images/menu9.png'
import menu10 from '@/assets/images/menu10.png'

const menuList = [
  { icon: menu1, text: '热门推荐' },
  { icon: menu2, text: '全部商品' },
  { icon: menu3, text: '限时抢购' },
  { icon: menu4, text: '9.9包邮' },
  { icon: menu5, text: '品牌折扣' },
  { icon: menu6, text: '每日签到' },
  { icon: menu7, text: '积分商城' },
  { icon: menu8, text: '团购专区' },
  { icon: menu9, text: '新品首发' },
  { icon: menu10, text: '分类' }
]
</script>

<style lang="scss" scoped>
.home-grid {
  padding: 10px 0;
}
</style>
