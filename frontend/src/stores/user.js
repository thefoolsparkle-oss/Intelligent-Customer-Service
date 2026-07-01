import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const isLogin = ref(false)
  const username = ref('')
  const avatar = ref('')
  const coldstartDone = ref(false)

  const user = computed(() => ({
    isLogin: isLogin.value,
    username: username.value,
    avatar: avatar.value
  }))

  function updateUser(payload) {
    isLogin.value = payload.isLogin
    username.value = payload.username
    avatar.value = payload.avatar
    coldstartDone.value = payload.coldstartDone ?? false
  }

  function removeUser() {
    isLogin.value = false
    username.value = ''
    avatar.value = ''
  }

  return { user, updateUser, removeUser, coldstartDone }
}, {
  persist: {
    key: 'user',
    storage: localStorage
  }
})
