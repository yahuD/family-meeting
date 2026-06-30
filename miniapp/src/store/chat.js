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

  async function sendMessage(text) {
    if (!text || !text.trim()) return
    if (isLoading.value) return

    // 添加用户消息
    messages.value.push({
      id: `msg-${Date.now()}-user`,
      role: 'user',
      content: text,
      time: Date.now()
    })

    // 添加占位消息（显示"正在总结"）
    const aiMsgId = `msg-${Date.now()}-ai`
    messages.value.push({
      id: aiMsgId,
      role: 'ai',
      content: '',
      isThinking: true,
      insights: null,
      time: Date.now()
    })

    isLoading.value = true

    const ctx = currentChildContext.value
    console.log('[ChatStore] sendMessage childContext:', ctx ? `name=${ctx.name}, age=${ctx.age}, gender=${ctx.gender}` : 'null')

    try {
      const result = await chatApi.sendMessage({
        message: text,
        conversationId: currentConversationId.value || undefined,
        childContext: ctx
      })

      const msg = messages.value.find(m => m.id === aiMsgId)
      if (msg) {
        msg.content = result.content
        msg.insights = result.insights || null
        msg.isThinking = false
      }

      if (result.conversationId) {
        currentConversationId.value = result.conversationId
      } else if (!currentConversationId.value) {
        currentConversationId.value = `conv-${Date.now()}`
      }
    } catch (err) {
      console.error('[ChatStore] 发送消息失败:', err?.message || err)
      messages.value = messages.value.filter(m => m.id !== aiMsgId)
    } finally {
      isLoading.value = false
    }
  }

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

  function startFreeChat() {
    messages.value = []
    currentConversationId.value = ''
    currentScenario.value = ''
    isInChat.value = true
  }

  function loadConversation(conv) {
    currentConversationId.value = conv.id
    messages.value = conv.messages || []
    isInChat.value = true
  }

  function clearMessages() {
    messages.value = []
    currentConversationId.value = ''
    currentScenario.value = ''
    isInChat.value = false
    isLoading.value = false
    currentChildContext.value = null
  }

  function setChildContext(child) {
    if (JSON.stringify(currentChildContext.value) !== JSON.stringify(child)) {
      currentConversationId.value = ''
    }
    currentChildContext.value = child
  }

  return {
    currentConversationId,
    messages,
    isLoading,
    isInChat,
    currentChildContext,
    currentScenario,
    hasMessages,
    sendMessage,
    startNewChat,
    startFreeChat,
    loadConversation,
    clearMessages,
    setChildContext
  }
})
