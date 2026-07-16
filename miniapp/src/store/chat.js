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
  const currentScenarioId = ref(null) // 场景卡片 ID，用于命中缓存
  const activeStreamTask = ref(null) // 当前活跃的流式请求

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

    // 添加占位消息，预设默认骨架屏立即渲染（不等服务端 pre_insights 事件）
    const aiMsgId = `msg-${Date.now()}-ai`
    messages.value.push({
      id: aiMsgId,
      role: 'ai',
      content: '',
      isThinking: true,
      isStreaming: true,
      insights: null,
      preInsightSections: ['emotions', 'scripts', 'pitfalls', 'methodology', 'principle'],
      time: Date.now()
    })

    isLoading.value = true

    const ctx = currentChildContext.value

    try {
      activeStreamTask.value = chatApi.sendMessageStream(
        {
          message: text,
          conversationId: currentConversationId.value || undefined,
          childContext: ctx,
          scenarioId: currentScenarioId.value || undefined
        },
        {
          onPreInsights(sections) {
            const msg = messages.value.find(m => m.id === aiMsgId)
            // 服务端可能返回更精准的骨架板块，非空时替换默认骨架
            if (msg && sections && sections.length > 0) {
              msg.preInsightSections = sections
            }
          },
          onInsights(insightsData) {
            const msg = messages.value.find(m => m.id === aiMsgId)
            if (msg) {
              msg.insights = insightsData
              msg.isThinking = false
              msg.preInsightSections = null
            }
          },
          onText(chunk) {
            const msg = messages.value.find(m => m.id === aiMsgId)
            if (msg) {
              msg.content += chunk
            }
          },
          onDone(doneData) {
            const msg = messages.value.find(m => m.id === aiMsgId)
            if (msg) {
              msg.isStreaming = false
              msg.messageId = doneData.messageId
              // done 中可能也带有 insights（兜底），优先使用
              if (!msg.insights && doneData.insights) {
                msg.insights = doneData.insights
                msg.isThinking = false
              }
            }
            if (doneData.conversationId) {
              currentConversationId.value = doneData.conversationId
            } else if (!currentConversationId.value) {
              currentConversationId.value = `conv-${Date.now()}`
            }
            isLoading.value = false
            activeStreamTask.value = null
          },
          onError(err) {
            console.error('[ChatStore] 流式请求失败:', err?.message || err)
            // 429 限额超限属于正常业务拒绝，不降级重试
            if (err && err.code === 429) {
              const msg = messages.value.find(m => m.id === aiMsgId)
              if (msg) {
                msg.isError = true
                msg.isStreaming = false
                msg.isThinking = false
              }
              isLoading.value = false
              activeStreamTask.value = null
              return
            }
            // 其他错误降级到非流式
            sendMessageFallback(text, aiMsgId, ctx)
          }
        }
      )
    } catch (err) {
      console.error('[ChatStore] 发送消息失败:', err?.message || err)
      const msg = messages.value.find(m => m.id === aiMsgId)
      if (msg) {
        msg.isError = true
        msg.isStreaming = false
        msg.isThinking = false
      }
      isLoading.value = false
      activeStreamTask.value = null
    }
  }

  /** 降级：使用非流式接口 */
  async function sendMessageFallback(text, aiMsgId, ctx) {
    try {
      const result = await chatApi.sendMessage({
        message: text,
        conversationId: currentConversationId.value || undefined,
        childContext: ctx,
        scenarioId: currentScenarioId.value || undefined
      })

      const msg = messages.value.find(m => m.id === aiMsgId)
      if (msg) {
        msg.content = result.content
        msg.insights = result.insights || null
        msg.isThinking = false
        msg.isStreaming = false
      }

      if (result.conversationId) {
        currentConversationId.value = result.conversationId
      } else if (!currentConversationId.value) {
        currentConversationId.value = `conv-${Date.now()}`
      }
    } catch (err2) {
      console.error('[ChatStore] 降级请求也失败了:', err2?.message || err2)
      const msg = messages.value.find(m => m.id === aiMsgId)
      if (msg) {
        msg.isError = true
        msg.isStreaming = false
        msg.isThinking = false
      }
    } finally {
      isLoading.value = false
      activeStreamTask.value = null
    }
  }

  function startNewChat(scenario = '', message = '', childContext = null, scenarioId = null) {
    // 中止之前的流式请求
    if (activeStreamTask.value && activeStreamTask.value.abort) {
      activeStreamTask.value.abort()
      activeStreamTask.value = null
    }
    messages.value = []
    currentConversationId.value = ''
    currentScenario.value = scenario
    currentScenarioId.value = scenarioId
    currentChildContext.value = childContext
    isInChat.value = true

    if (message) {
      sendMessage(message)
    }
  }

  function startFreeChat() {
    if (activeStreamTask.value && activeStreamTask.value.abort) {
      activeStreamTask.value.abort()
      activeStreamTask.value = null
    }
    messages.value = []
    currentConversationId.value = ''
    currentScenario.value = ''
    currentScenarioId.value = null
    isInChat.value = true
  }

  function loadConversation(conv) {
    currentConversationId.value = conv.id
    messages.value = conv.messages || []
    isInChat.value = true
  }

  function clearMessages() {
    if (activeStreamTask.value && activeStreamTask.value.abort) {
      activeStreamTask.value.abort()
      activeStreamTask.value = null
    }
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

  function abortStream() {
    if (activeStreamTask.value && activeStreamTask.value.abort) {
      activeStreamTask.value.abort()
      activeStreamTask.value = null
    }
    const aiMsg = [...messages.value].reverse().find(m => m.role === 'ai')
    if (aiMsg) {
      aiMsg.isStreaming = false
      aiMsg.isThinking = false
    }
    isLoading.value = false
  }

  function regenerateLast() {
    const aiIdx = messages.value.length - 1
    const userMsg = aiIdx > 0 ? messages.value[aiIdx - 1] : null
    if (!userMsg || userMsg.role !== 'user') return

    abortStream()
    messages.value.pop()
    const text = userMsg.content
    messages.value.pop()
    sendMessage(text)
  }

  function retryMessage(msgId) {
    const msgIdx = messages.value.findIndex(m => m.id === msgId || m.messageId === msgId)
    if (msgIdx < 0) return

    const aiMsg = messages.value[msgIdx]
    const userMsg = msgIdx > 0 ? messages.value[msgIdx - 1] : null
    if (!userMsg || userMsg.role !== 'user') return

    abortStream()
    messages.value.splice(msgIdx, 1)
    const text = userMsg.content
    messages.value.splice(msgIdx - 1, 1)
    sendMessage(text)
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
    setChildContext,
    abortStream,
    regenerateLast,
    retryMessage
  }
})
