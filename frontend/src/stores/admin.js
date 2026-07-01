import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAdminStore = defineStore('admin', () => {
  const token = ref('')
  const id = ref(0)
  const username = ref('')
  const avatar = ref('')

  const isLoggedIn = computed(() => !!token.value)
  const adminName = computed(() => username.value)
  const adminAvatar = computed(() => avatar.value)

  function setToken(value) {
    token.value = value
  }

  function setAdmin(data) {
    id.value = data.id || 0
    username.value = data.username || ''
    avatar.value = data.avatar || ''
  }

  function logout() {
    token.value = ''
    id.value = 0
    username.value = ''
    avatar.value = ''
  }

  return {
    token,
    id,
    username,
    avatar,
    isLoggedIn,
    adminName,
    adminAvatar,
    setToken,
    setAdmin,
    logout
  }
}, {
  persist: {
    key: 'admin',
    storage: localStorage
  }
})
