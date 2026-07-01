<template>
  <div class="message-page">
    <van-cell-group>
      <van-cell
        v-for="(item, index) in messageList"
        :key="index"
        :title="item.title"
        :value="item.value"
        :label="item.label"
      >
        <template #icon>
          <img :src="item.avatar" class="msg-avatar" />
        </template>
      </van-cell>
    </van-cell-group>
  </div>
</template>

<script setup>
const messageList = [
  {
    avatar: '/images/avatar1.jpg',
    title: '系统通知',
    value: '2023-03-15',
    label: '您的订单已发货，请注意查收，感谢您的购买！'
  },
  {
    avatar: '/images/avatar2.jpg',
    title: '优惠活动',
    value: '2023-03-14',
    label: '限时抢购，全场商品低至5折，快来抢购吧！'
  },
  {
    avatar: '/images/avatar3.png',
    title: '客服消息',
    value: '2023-03-13',
    label: '您好，请问有什么可以帮您的吗？'
  },
  {
    avatar: '/images/avatar4.png',
    title: '物流通知',
    value: '2023-03-12',
    label: '您的包裹已到达配送站，即将配送。'
  }
]
</script>

<style lang="scss" scoped>
.message-page {
  padding-top: 10px;
}

.msg-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  margin-right: 10px;
  object-fit: cover;
  display: block;
}
</style>
