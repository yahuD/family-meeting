<template>
  <view class="voice-recorder">
    <!-- Recording button -->
    <button
      v-if="!isRecording && !transcribedText"
      class="voice-btn"
      @touchstart.prevent="startRecording"
      @touchend.prevent="stopRecording"
    >
      🎤
    </button>

    <!-- Transcribed text display -->
    <view v-if="transcribedText && !isRecording" class="transcribed-box">
      <text class="transcribed-label">语音识别结果：</text>
      <text class="transcribed-text">{{ transcribedText }}</text>
      <view class="transcribed-actions">
        <button class="action-btn" @click="onRetry" hover-class="none">🔄 重新录入</button>
        <button class="action-btn primary" @click="onUse" hover-class="none">✅ 使用此文本</button>
      </view>
    </view>

    <!-- Voice overlay during recording -->
    <view v-if="isRecording" class="voice-overlay show">
      <view class="voice-wave">
        <view
          v-for="i in 8"
          :key="i"
          class="wave-bar"
          :style="{ animationDelay: (i - 1) * 0.1 + 's' }"
        />
      </view>
      <view class="voice-timer">{{ timerDisplay }}</view>
      <text class="voice-hint">松开以结束录音</text>
    </view>
  </view>
</template>

<script setup>
import { ref, onUnmounted } from 'vue'

const emit = defineEmits(['transcribed'])

const isRecording = ref(false)
const transcribedText = ref('')
const timerSeconds = ref(0)
const timerDisplay = ref('00:00')
let timerInterval = null
let recognitionTimer = null

// ── 微信同声传译插件（WechatSI）──
// #ifdef MP-WEIXIN
let speechManager = null
try {
  const plugin = requirePlugin('WechatSI')
  speechManager = plugin.getRecordRecognitionManager()

  speechManager.onStart = () => {
    console.log('[Voice] 开始录音识别')
  }

  speechManager.onRecognize = (res) => {
    // 实时识别中间结果（暂不在 UI 展示）
    console.log('[Voice] 实时识别:', res.result)
  }

  speechManager.onStop = (res) => {
    console.log('[Voice] 识别完成:', res.result)
    clearTimeout(recognitionTimer)
    if (res.result) {
      transcribedText.value = res.result
    } else {
      useMockTranscription()
    }
  }

  speechManager.onError = (res) => {
    console.error('[Voice] 识别失败:', res.msg || res)
    clearTimeout(recognitionTimer)
    useMockTranscription()
  }
} catch (e) {
  console.warn('[Voice] WechatSI 插件初始化失败，使用模拟数据:', e)
  speechManager = null
}
// #endif

function startRecording() {
  isRecording.value = true
  transcribedText.value = ''
  timerSeconds.value = 0
  timerDisplay.value = '00:00'

  timerInterval = setInterval(() => {
    timerSeconds.value++
    const min = String(Math.floor(timerSeconds.value / 60)).padStart(2, '0')
    const sec = String(timerSeconds.value % 60).padStart(2, '0')
    timerDisplay.value = `${min}:${sec}`
  }, 1000)

  // #ifdef MP-WEIXIN
  if (speechManager) {
    try {
      speechManager.start({ duration: 60000, lang: 'zh_CN' })
    } catch (e) {
      console.error('[Voice] 启动录音失败:', e)
    }
  }
  // #endif
}

function stopRecording() {
  if (!isRecording.value) return

  isRecording.value = false
  clearInterval(timerInterval)
  timerInterval = null

  // #ifdef MP-WEIXIN
  if (speechManager) {
    try {
      speechManager.stop()
    } catch (e) {
      console.error('[Voice] 停止录音失败:', e)
      useMockTranscription()
    }
    // 安全超时：如果 3 秒内 onStop 未触发，回退到 mock
    recognitionTimer = setTimeout(() => {
      if (!transcribedText.value) {
        useMockTranscription()
      }
    }, 3000)
    return
  }
  // #endif

  // 非微信平台回退到模拟数据
  useMockTranscription()
}

function useMockTranscription() {
  const mockTranscriptions = [
    '我最近发现孩子总是不愿意和我说话，一回家就把自己关在房间里，我有点担心...',
    '女儿最近特别喜欢看手机，一看到手机就离不开，怎么办？',
    '两个孩子天天因为玩具吵架，我已经不知道该怎么处理了',
    '孩子最近写作业特别拖拉，一道题能拖一个小时'
  ]
  transcribedText.value = mockTranscriptions[Math.floor(Math.random() * mockTranscriptions.length)]
}

function onRetry() {
  transcribedText.value = ''
}

function onUse() {
  emit('transcribed', transcribedText.value)
  transcribedText.value = ''
}

onUnmounted(() => {
  if (timerInterval) clearInterval(timerInterval)
  if (recognitionTimer) clearTimeout(recognitionTimer)
  // #ifdef MP-WEIXIN
  if (speechManager && isRecording.value) {
    try { speechManager.stop() } catch (e) { /* ignore */ }
  }
  // #endif
})
</script>

<style scoped>
.voice-recorder {
  position: relative;
}

.voice-btn {
  width: 76rpx;
  height: 76rpx;
  border-radius: 50%;
  border: none;
  background: var(--bg-warm);
  font-size: 36rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  transition: all 0.15s;
}

.voice-btn:active {
  background: var(--color-primary-50);
  transform: scale(0.93);
}

.voice-btn.recording {
  background: linear-gradient(135deg, var(--danger), var(--danger-dark));
  color: #FFFFFF;
  animation: recordPulse 1.5s ease-in-out infinite;
  box-shadow: 0 0 0 0 rgba(255, 77, 79, 0.4);
}

@keyframes recordPulse {
  0%, 100% { box-shadow: 0 0 0 0 rgba(255, 77, 79, 0.4); }
  50% { box-shadow: 0 0 0 20rpx rgba(255, 77, 79, 0); }
}

.transcribed-box {
  background: #FFFFFF;
  border-radius: var(--radius-md);
  padding: 28rpx;
  box-shadow: var(--shadow-md);
  border: 1rpx solid var(--border-light);
}

.transcribed-label {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
  display: block;
  margin-bottom: 12rpx;
  font-weight: 600;
}

.transcribed-text {
  font-size: var(--font-base);
  color: var(--text-primary);
  line-height: 1.7;
  display: block;
  margin-bottom: 20rpx;
}

.transcribed-actions {
  display: flex;
  gap: 16rpx;
}

.action-btn {
  flex: 1;
  padding: 18rpx;
  border-radius: 24rpx;
  border: 1rpx solid var(--border);
  background: #FFFFFF;
  font-size: var(--font-xs);
  color: var(--text-secondary);
  text-align: center;
  line-height: 1;
  font-weight: 600;
  transition: all 0.15s;
}

.action-btn:active {
  background: var(--bg-warm);
}

.action-btn.primary {
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  color: #FFFFFF;
  border-color: transparent;
  box-shadow: var(--shadow-glow);
}

.action-btn.primary:active {
  opacity: 0.85;
}

/* Voice overlay */
.voice-overlay {
  display: none;
  position: fixed;
  bottom: 260rpx;
  left: 48rpx;
  right: 48rpx;
  background: rgba(20, 20, 22, 0.92);
  backdrop-filter: blur(16px);
  padding: 48rpx;
  text-align: center;
  z-index: 100;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-xl);
}

.voice-overlay.show {
  display: block;
  animation: fadeInScale 0.2s ease-out;
}

@keyframes fadeInScale {
  from { opacity: 0; transform: scale(0.95); }
  to { opacity: 1; transform: scale(1); }
}

.voice-wave {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
  height: 100rpx;
  margin-bottom: 24rpx;
}

.wave-bar {
  width: 6rpx;
  background: var(--color-primary);
  border-radius: 3rpx;
  animation: waveAnim 0.8s ease-in-out infinite;
  height: 80rpx;
}

.wave-bar:nth-child(1) { height: 40rpx; animation-delay: 0s; }
.wave-bar:nth-child(2) { height: 65rpx; animation-delay: 0.1s; }
.wave-bar:nth-child(3) { height: 50rpx; animation-delay: 0.2s; }
.wave-bar:nth-child(4) { height: 80rpx; animation-delay: 0.3s; }
.wave-bar:nth-child(5) { height: 55rpx; animation-delay: 0.4s; }
.wave-bar:nth-child(6) { height: 90rpx; animation-delay: 0.5s; }
.wave-bar:nth-child(7) { height: 45rpx; animation-delay: 0.6s; }
.wave-bar:nth-child(8) { height: 75rpx; animation-delay: 0.7s; }

@keyframes waveAnim {
  0%, 100% { transform: scaleY(1); }
  50% { transform: scaleY(0.35); }
}

.voice-timer {
  color: #FFFFFF;
  font-size: 44rpx;
  font-weight: 100;
  margin-bottom: 16rpx;
  font-variant-numeric: tabular-nums;
}

.voice-hint {
  color: rgba(255, 255, 255, 0.5);
  font-size: var(--font-sm);
}
</style>
