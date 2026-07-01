import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useTokenStore = defineStore('token', () => {
  const token = ref('')

  function updateToken(value) {
    token.value = value
  }

  function removeToken() {
    token.value = ''
  }

  return { token, updateToken, removeToken }
}, {
  persist: {
    key: 'token',
    storage: localStorage
  }
})
