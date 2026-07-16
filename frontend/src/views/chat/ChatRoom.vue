<template>
  <div class="chat-page">
    <div class="chat-sidebar">
      <div class="sidebar-header">
        <h3>对话列表</h3>
        <el-button type="primary" :icon="Plus" circle @click="createNewSession" />
      </div>
      <div class="session-list">
        <div
          v-for="session in sessions"
          :key="session.id"
          class="session-item"
          :class="{ active: currentSessionId === session.id }"
          @click="switchSession(session.id)"
        >
          <el-icon><ChatDotRound /></el-icon>
          <span class="session-title">{{ session.title }}</span>
        </div>
        <el-empty v-if="sessions.length === 0" description="暂无对话" :image-size="60" />
      </div>
    </div>

    <div class="chat-main">
      <template v-if="currentSessionId">
        <div class="chat-messages" ref="messageRef">
          <div
            v-for="(msg, idx) in messages"
            :key="idx"
            class="message-row"
            :class="msg.role === 'user' ? 'user-row' : 'ai-row'"
          >
            <el-avatar v-if="msg.role === 'assistant'" :size="36" style="background:#6C63FF;">
              <el-icon :size="20"><MagicStick /></el-icon>
            </el-avatar>
            <div class="message-bubble" :class="msg.role">
              <div class="message-content">{{ msg.content }}</div>
              <div v-if="msg.emotionTag" class="emotion-tag">
                <el-tag size="small" type="success">{{ msg.emotionTag }}</el-tag>
              </div>
            </div>
            <el-avatar v-if="msg.role === 'user'" :size="36">
              {{ userStore.nickname?.charAt(0) }}
            </el-avatar>
          </div>

          <!-- AI正在输入 -->
          <div v-if="aiLoading" class="message-row ai-row">
            <el-avatar :size="36" style="background:#6C63FF;">
              <el-icon :size="20"><MagicStick /></el-icon>
            </el-avatar>
            <div class="message-bubble assistant typing">
              <span class="dot">.</span><span class="dot">.</span><span class="dot">.</span>
            </div>
          </div>
        </div>

        <div class="chat-input">
          <el-input
            v-model="inputMessage"
            type="textarea"
            :rows="3"
            placeholder="输入您想说的话，我会用心倾听..."
            :disabled="aiLoading"
            @keyup.ctrl.enter="sendMessage"
          />
          <div class="input-actions">
            <span class="input-tip">Ctrl+Enter 发送</span>
            <el-button type="primary" @click="sendMessage" :disabled="!inputMessage.trim() || aiLoading">
              发送
            </el-button>
          </div>
        </div>
      </template>

      <div v-else class="chat-empty">
        <el-icon :size="64" color="#6C63FF"><MagicStick /></el-icon>
        <h3>开始一段新的对话</h3>
        <p>点击左侧"+"按钮创建新对话，或选择一个已有对话继续</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useUserStore } from '@/stores/user'
import { chatApi } from '@/api'
import { Plus, ChatDotRound } from '@element-plus/icons-vue'

const userStore = useUserStore()

const sessions = ref([])
const currentSessionId = ref(null)
const messages = ref([])
const inputMessage = ref('')
const aiLoading = ref(false)
const messageRef = ref(null)

const scrollToBottom = async () => {
  await nextTick()
  if (messageRef.value) {
    messageRef.value.scrollTop = messageRef.value.scrollHeight
  }
}

const loadSessions = async () => {
  const res = await chatApi.getSessions()
  sessions.value = res.data || []
}

const createNewSession = async () => {
  const res = await chatApi.createSession({ title: '新对话' })
  sessions.value.unshift(res.data)
  currentSessionId.value = res.data.id
  messages.value = []
  scrollToBottom()
}

const switchSession = async (sessionId) => {
  currentSessionId.value = sessionId
  const res = await chatApi.getMessages(sessionId)
  messages.value = res.data || []
  scrollToBottom()
}

const sendMessage = async () => {
  const message = inputMessage.value.trim()
  if (!message || !currentSessionId.value || aiLoading.value) return

  // 添加用户消息
  messages.value.push({
    role: 'user',
    content: message
  })
  inputMessage.value = ''
  aiLoading.value = true
  scrollToBottom()

  // 插入空的AI回复占位
  const aiMsgIdx = messages.value.length
  messages.value.push({
    role: 'assistant',
    content: '',
    emotionTag: ''
  })

  try {
    const token = localStorage.getItem('token')
    const url = `/api/chat/sessions/${currentSessionId.value}/stream?message=${encodeURIComponent(message)}`

    const response = await fetch(url, {
      headers: { Authorization: `Bearer ${token}` }
    })

    if (!response.ok) throw new Error(`HTTP ${response.status}`)

    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })
      // SSE 协议: 每个事件以 \n\n 分隔
      // event: xxx\ndata: xxx\n\n
      const blocks = buffer.split('\n\n')
      buffer = blocks.pop() || ''

      for (const block of blocks) {
        if (!block.trim()) continue
        const lines = block.split('\n')
        let eventType = ''
        let dataStr = ''
        for (const line of lines) {
          if (line.startsWith('event:')) {
            eventType = line.slice(6).trim()
          } else if (line.startsWith('data:')) {
            dataStr = line.slice(5).trim()
          }
        }

        if (eventType === 'done') {
          try { const p = JSON.parse(dataStr); messages.value[aiMsgIdx].emotionTag = p.emotion || '平静' } catch {}
          aiLoading.value = false
          scrollToBottom()
          loadSessions()
        } else if (eventType === 'crisis') {
          console.warn('危机:', dataStr)
        } else if (eventType === 'error') {
          try { const p = JSON.parse(dataStr); messages.value[aiMsgIdx].content = p.message || 'AI回复生成失败' } catch {}
          aiLoading.value = false
          scrollToBottom()
        } else {
          // message 事件 —— AI 流式文本
          messages.value[aiMsgIdx].content += dataStr
          scrollToBottom()
        }
      }
    }

    if (aiLoading.value) {
      aiLoading.value = false
      scrollToBottom()
      loadSessions()
    }
  } catch (e) {
    console.error('SSE连接失败:', e)
    messages.value[aiMsgIdx].content = '连接失败，请检查网络后重试'
    aiLoading.value = false
    scrollToBottom()
  }
}

onMounted(() => {
  loadSessions()
})
</script>

<style lang="scss" scoped>
.chat-page {
  display: flex; height: calc(100vh - 108px); gap: 0;
  background: #fff; border-radius: 12px; overflow: hidden;
}
.chat-sidebar {
  width: 240px; border-right: 1px solid #eee; display: flex; flex-direction: column;
  background: #fafafa;
  .sidebar-header {
    display: flex; justify-content: space-between; align-items: center;
    padding: 16px; border-bottom: 1px solid #eee;
    h3 { font-size: 15px; font-weight: 600; }
  }
}
.session-list {
  flex: 1; overflow-y: auto; padding: 8px;
}
.session-item {
  display: flex; align-items: center; gap: 8px;
  padding: 10px 12px; border-radius: 8px; cursor: pointer;
  font-size: 13px; color: #606266; margin-bottom: 4px;
  &:hover { background: #f0f0f5; }
  &.active { background: #e8e5ff; color: #6C63FF; }
  .session-title {
    overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
  }
}
.chat-main {
  flex: 1; display: flex; flex-direction: column;
}
.chat-messages {
  flex: 1; overflow-y: auto; padding: 24px;
  display: flex; flex-direction: column; gap: 20px;
}
.message-row {
  display: flex; gap: 12px; align-items: flex-start;
  &.user-row { flex-direction: row-reverse; }
}
.message-bubble {
  max-width: 70%; padding: 12px 16px; border-radius: 12px;
  font-size: 14px; line-height: 1.6;
  &.user {
    background: #6C63FF; color: #fff;
    border-bottom-right-radius: 4px;
  }
  &.assistant {
    background: #f5f5f5; color: #303133;
    border-bottom-left-radius: 4px;
  }
}
.message-content {
  white-space: pre-wrap; word-break: break-word;
}
.emotion-tag { margin-top: 8px; }
.typing .dot {
  display: inline-block; font-size: 24px; line-height: 0;
  animation: blink 1.4s infinite; margin-right: 2px;
  &:nth-child(2) { animation-delay: 0.2s; }
  &:nth-child(3) { animation-delay: 0.4s; }
}
@keyframes blink { 0%, 80%, 100% { opacity: 0; } 40% { opacity: 1; } }
.chat-input {
  padding: 16px 24px; border-top: 1px solid #eee;
  .input-actions {
    display: flex; justify-content: space-between; align-items: center; margin-top: 8px;
    .input-tip { font-size: 12px; color: #909399; }
  }
}
.chat-empty {
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  height: 100%; color: #909399;
  h3 { margin: 16px 0 8px; color: #303133; }
}
</style>
