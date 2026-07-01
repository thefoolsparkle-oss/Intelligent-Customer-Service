<template>
  <div class="chat-bubble" :class="role">
    <div class="bubble-content" v-html="renderedContent"></div>
    <div v-if="meta && meta.source" class="source-label">参考来源：{{ meta.source }}</div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { marked } from 'marked'
import DOMPurify from 'dompurify'

const props = defineProps({
  role: { type: String, required: true },
  content: { type: String, default: '' },
  meta: { type: Object, default: null }
})

const renderedContent = computed(() => {
  if (!props.content) return ''
  const html = marked.parse(props.content)
  return DOMPurify.sanitize(html)
})
</script>

<style lang="scss" scoped>
.chat-bubble {
  max-width: 80%;

  &.user {
    .bubble-content {
      background: #07c160;
      color: #fff;
      padding: 10px 14px;
      border-radius: 12px 12px 4px 12px;
    }
  }

  &.assistant {
    .bubble-content {
      background: #fff;
      color: #333;
      padding: 10px 14px;
      border-radius: 12px 12px 12px 4px;
      box-shadow: 0 1px 3px rgba(0,0,0,0.1);
    }
  }

  .source-label {
    font-size: 12px;
    color: #999;
    margin-top: 4px;
  }

  .bubble-content {
    word-break: break-all;
    line-height: 1.5;
    font-size: 14px;

    :deep(p) { margin: 4px 0; }
    :deep(ul) { padding-left: 16px; }
    :deep(img) { max-width: 100%; border-radius: 4px; }
  }
}
</style>
