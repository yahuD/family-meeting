import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import chatApi from '@/api/chat'

export const useChatStore = defineStore('chat', () => {
  // ── State ──
  const currentConversationId = ref('')
  const messages = ref([])
  const isLoading = ref(false)
  const isInChat = ref(false)
  const currentChildContext = ref(null)
  const currentScenario = ref('')

  // ── Getters ──
  const hasMessages = computed(() => messages.value.length > 0)

  // ── Actions ──

  /**
   * 发送用户消息并获取 AI 流式回复
   */
  async function sendMessage(text) {
    if (!text || !text.trim()) return
    if (isLoading.value) return

    // 添加用户消息
    const userMsg = {
      id: `msg-${Date.now()}-user`,
      role: 'user',
      content: text,
      time: Date.now()
    }
    messages.value.push(userMsg)

    // 创建 AI 占位消息
    const aiMsgId = `msg-${Date.now()}-ai`
    const aiMsg = {
      id: aiMsgId,
      role: 'ai',
      content: '',
      isStreaming: true,
      insights: null,
      time: Date.now()
    }
    messages.value.push(aiMsg)

    isLoading.value = true

    // 调用流式 API
    chatApi.streamChat(
      {
        message: text,
        conversationId: currentConversationId.value || undefined,
        childContext: currentChildContext.value
      },
      // onToken
      (chunk) => {
        const msg = messages.value.find(m => m.id === aiMsgId)
        if (msg) {
          msg.content += chunk
        } else {
          console.warn('[ChatStore] onToken: 找不到 AI 消息')
        }
      },
      // onDone
      (doneData) => {
        console.log('[ChatStore] onDone:', doneData)
        const msg = messages.value.find(m => m.id === aiMsgId)
        if (msg) {
          msg.isStreaming = false
          msg.insights = doneData?.insights || null
        }
        isLoading.value = false

        // 优先使用服务端返回的真实 conversationId
        if (doneData?.conversationId) {
          currentConversationId.value = doneData.conversationId
        } else if (!currentConversationId.value) {
          currentConversationId.value = `conv-${Date.now()}`
        }
      },
      // onError
      (err) => {
        console.error('[ChatStore] 发送消息失败:', err?.message || err)
        messages.value = messages.value.filter(m => m.id !== aiMsgId)
        isLoading.value = false
      }
    )
  }

  /**
   * 开始新对话（从场景卡片）
   */
  function startNewChat(scenario = '', message = '', childContext = null) {
    messages.value = []
    currentConversationId.value = ''
    currentScenario.value = scenario
    currentChildContext.value = childContext
    isInChat.value = true

    if (message) {
      sendMessage(message)
    }
  }

  /**
   * 直接开始自由对话（不带初始消息）
   */
  function startFreeChat() {
    messages.value = []
    currentConversationId.value = ''
    currentScenario.value = ''
    isInChat.value = true
  }

  /**
   * 加载已有的对话
   */
  function loadConversation(conv) {
    currentConversationId.value = conv.id
    messages.value = conv.messages || []
    isInChat.value = true
  }

  /**
   * 清空消息，返回场景卡片
   */
  function clearMessages() {
    messages.value = []
    currentConversationId.value = ''
    currentScenario.value = ''
    isInChat.value = false
    isLoading.value = false
    currentChildContext.value = null
  }

  /**
   * 设置当前对话的孩子上下文。
   * 切换孩子时会清除 conversationId，确保不同模式的对话相互隔离。
   */
  function setChildContext(child) {
    if (JSON.stringify(currentChildContext.value) !== JSON.stringify(child)) {
      currentConversationId.value = ''
    }
    currentChildContext.value = child
  }

  return {
    // State
    currentConversationId,
    messages,
    isLoading,
    isInChat,
    currentChildContext,
    currentScenario,
    // Getters
    hasMessages,
    // Actions
    sendMessage,
    startNewChat,
    startFreeChat,
    loadConversation,
    clearMessages,
    setChildContext
  }
})
