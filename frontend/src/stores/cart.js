import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useCartStore = defineStore('cart', () => {
  const items = ref([])

  const totalCount = computed(() => items.value.reduce((s, i) => s + i.quantity, 0))
  const totalPrice = computed(() => items.value.reduce((s, i) => s + i.price * i.quantity, 0))

  function addItem(goods) {
    const exist = items.value.find(i => i.id === goods.id)
    if (exist) {
      exist.quantity++
    } else {
      items.value.push({ ...goods, quantity: 1 })
    }
  }

  function updateQuantity(id, delta) {
    const item = items.value.find(i => i.id === id)
    if (!item) return
    const q = item.quantity + delta
    if (q <= 0) {
      items.value = items.value.filter(i => i.id !== id)
    } else {
      item.quantity = q
    }
  }

  function removeItem(id) {
    items.value = items.value.filter(i => i.id !== id)
  }

  function clearCart() {
    items.value = []
  }

  return { items, totalCount, totalPrice, addItem, updateQuantity, removeItem, clearCart }
}, {
  persist: {
    key: 'cart',
    storage: localStorage
  }
})
