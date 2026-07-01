<template>
  <div class="chat-page">
    <van-nav-bar title="智能客服" left-arrow @click-left="$router.back()" />

    <div class="message-list" ref="messageListRef">
      <div v-for="msg in messages" :key="msg.id" class="message-item" :class="msg.role">
        <ChatBubble :role="msg.role" :content="msg.content" :meta="msg.meta" />
      </div>
      <div v-if="loading" class="message-item assistant">
        <ChatBubble role="assistant" content="正在输入..." />
      </div>
    </div>

    <div class="input-area">
      <van-field
        v-model="inputText"
        placeholder="输入消息..."
        :disabled="loading"
        @keypress.enter="sendTextMessage"
      >
        <template #button>
          <van-button
            icon="service-o"
            size="small"
            type="primary"
            @click="showVoiceMenu"
          />
          <van-button
            icon="photograph"
            size="small"
            @click="uploadImage"
          />
          <van-button
            type="primary"
            size="small"
            :disabled="!inputText.trim() || loading"
            @click="sendTextMessage"
          >发送</van-button>
        </template>
      </van-field>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { showToast, showDialog } from 'vant'
import config from '@/config'
import { useTokenStore } from '@/stores/token'
import { getSessions, getMessages, deleteSession as apiDeleteSession, transcribeVoice } from '@/api/index'
import ChatBubble from '@/components/home/ChatBubble.vue'

const route = useRoute()
const tokenStore = useTokenStore()

const messages = ref([])
const inputText = ref('')
const loading = ref(false)
const currentSessionId = ref(null)
const messageListRef = ref(null)

function scrollToBottom() {
  nextTick(() => {
    const el = messageListRef.value
    if (el) el.scrollTop = el.scrollHeight
  })
}

async function sendTextMessage() {
  if (!inputText.value.trim() || loading.value) return
  const message = inputText.value
  inputText.value = ''
  await streamChat(message, null)
}

async function streamChat(message, imageBase64) {
  loading.value = true
  messages.value.push({ id: Date.now(), role: 'user', content: message })
  scrollToBottom()
  try {
    const baseURL = config.baseURL
    const response = await fetch(`${baseURL}/home/chat/stream`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'jwt': tokenStore.token
      },
      body: JSON.stringify({
        sessionId: currentSessionId.value,
        message,
        image: imageBase64
      })
    })
    console.log('[Chat] POST request sent:', { messageLength: message?.length, sessionId: currentSessionId.value })

    if (!response.ok) {
      showToast('请求失败')
      return
    }
    console.log('[Chat] Response status:', response.status)

    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    let assistantContent = ''

    while (true) {
      const { done, value } = await reader.read()
      console.log('[Chat] Stream chunk done:', done)
      if (done) break
      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n\n')
      buffer = lines.pop()
      for (const line of lines) {
        if (line.startsWith('data:')) {
          const payload = line.slice(5).trim()
          console.log('[Chat] SSE data:', payload.slice(0, 50))
          if (payload === '[DONE]') {
            console.log('[Chat] [DONE] received')
            // Avoid duplicate: if last message is already the streaming placeholder, just finalize it
            const lastMsg = messages.value[messages.value.length - 1]
            if (lastMsg && lastMsg.role === 'assistant' && lastMsg._streaming) {
              lastMsg.content = assistantContent
              delete lastMsg._streaming
            } else {
              messages.value.push({ role: 'assistant', content: assistantContent })
            }
            scrollToBottom()
            return
          }
          try {
            const chunk = JSON.parse(payload)

            if (chunk.sessionId != null) {
              currentSessionId.value = chunk.sessionId
              continue
            }

            assistantContent += chunk.content || ''
            const lastMsg = messages.value[messages.value.length - 1]
            if (lastMsg && lastMsg._streaming) {
              lastMsg.content = assistantContent
            } else {
              messages.value.push({ id: Date.now(), role: 'assistant', content: assistantContent, _streaming: true })
            }
            scrollToBottom()
          } catch (e) {
            console.log('[Chat] Parse error:', e?.message)
          }
        }
      }
    }
    console.log('[Chat] Stream ended with done=true')
  } catch (e) {
    console.log('[Chat] Network error:', e?.message)
    showToast('网络错误')
  } finally {
    loading.value = false
  }
}

async function loadSessions() {
  const sessions = await getSessions()
  console.log('[Chat] Loaded sessions:', sessions?.length || 0)
  if (sessions && sessions.length > 0) {
    currentSessionId.value = sessions[0].id
    const msgs = await getMessages(currentSessionId.value)
    if (msgs && Array.isArray(msgs)) {
      messages.value = msgs
    }
  }
}

onMounted(async () => {
  console.log('[Chat] onMounted:', route.query.goodsName ? `goodsName=${route.query.goodsName}` : 'loading sessions')
  if (route.query.goodsName) {
    const msg = `我想了解一下「${route.query.goodsName}」`
    await streamChat(msg, null)
  } else {
    await loadSessions()
  }
})

function showVoiceMenu() {
  // TODO(demo3-C): 把识别结果填充输入框，并可进一步做意图识别后调用客服
  showToast('语音识别功能待实现')
}

function uploadImage() {
  // TODO(demo3-B): 实现图片选择、Base64 转换、调用视觉识别或图片生成 API
  showToast('图片识别/生成功能待实现')
}
</script>

<style lang="scss" scoped>
.chat-page {
  height: calc(100vh - 50px);
  display: flex;
  flex-direction: column;

  .message-list {
    flex: 1;
    overflow-y: auto;
    padding: 10px;
    background: #f7f8fa;

    .message-item {
      margin-bottom: 10px;

      &.user {
        display: flex;
        justify-content: flex-end;
      }

      &.assistant {
        display: flex;
        justify-content: flex-start;
      }
    }
  }

  .input-area {
    border-top: 1px solid #eee;
    background: #fff;
  }
}
</style>
