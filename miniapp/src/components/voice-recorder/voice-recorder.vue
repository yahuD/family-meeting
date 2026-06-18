<template>
  <view class="voice-recorder">
    <!-- Recording button -->
    <button
      v-if="!isRecording && !transcribedText"
      class="voice-btn"
      :class="{ recording: isRecording }"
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
let timerInterval = null

const timerDisplay = ref('00:00')

function startRecording() {
  isRecording.value = true
  timerSeconds.value = 0
  timerDisplay.value = '00:00'
  timerInterval = setInterval(() => {
    timerSeconds.value++
    const min = String(Math.floor(timerSeconds.value / 60)).padStart(2, '0')
    const sec = String(timerSeconds.value % 60).padStart(2, '0')
    timerDisplay.value = `${min}:${sec}`
  }, 1000)

  // 可以在这里集成真实的录音管理器
  // const recorderManager = uni.getRecorderManager()
  // recorderManager.start({ format: 'mp3' })
}

function stopRecording() {
  if (!isRecording.value) return

  isRecording.value = false
  clearInterval(timerInterval)
  timerInterval = null

  // 模拟语音识别结果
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
})
</script>

<style scoped>
.voice-recorder {
  position: relative;
}

.voice-btn {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  border: none;
  background: var(--bg);
  font-size: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
}

.voice-btn.recording {
  background: var(--danger);
  color: #FFFFFF;
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0%, 100% { box-shadow: 0 0 0 0 rgba(255, 77, 79, 0.4); }
  50% { box-shadow: 0 0 0 24rpx rgba(255, 77, 79, 0); }
}

.transcribed-box {
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 32rpx;
  box-shadow: var(--shadow);
}

.transcribed-label {
  font-size: 24rpx;
  color: var(--text-muted);
  display: block;
  margin-bottom: 16rpx;
}

.transcribed-text {
  font-size: 30rpx;
  color: var(--text);
  line-height: 1.6;
  display: block;
  margin-bottom: 24rpx;
}

.transcribed-actions {
  display: flex;
  gap: 20rpx;
}

.action-btn {
  flex: 1;
  padding: 20rpx;
  border-radius: 20rpx;
  border: 1px solid var(--border);
  background: #FFFFFF;
  font-size: 26rpx;
  color: var(--text-secondary);
  text-align: center;
  line-height: 1;
}

.action-btn.primary {
  background: var(--primary);
  color: #FFFFFF;
  border-color: var(--primary);
}

/* Voice overlay */
.voice-overlay {
  display: none;
  position: fixed;
  bottom: 280rpx;
  left: 32rpx;
  right: 32rpx;
  background: rgba(0, 0, 0, 0.85);
  padding: 48rpx;
  text-align: center;
  z-index: 10;
  border-radius: 40rpx;
}

.voice-overlay.show {
  display: block;
}

.voice-wave {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
  height: 120rpx;
  margin-bottom: 24rpx;
}

.wave-bar {
  width: 8rpx;
  background: var(--primary);
  border-radius: 4rpx;
  animation: wave 0.8s ease-in-out infinite;
  height: 90rpx;
}

.wave-bar:nth-child(1) { height: 40rpx; }
.wave-bar:nth-child(2) { height: 70rpx; }
.wave-bar:nth-child(3) { height: 50rpx; }
.wave-bar:nth-child(4) { height: 90rpx; }
.wave-bar:nth-child(5) { height: 60rpx; }
.wave-bar:nth-child(6) { height: 100rpx; }
.wave-bar:nth-child(7) { height: 50rpx; }
.wave-bar:nth-child(8) { height: 80rpx; }

@keyframes wave {
  0%, 100% { transform: scaleY(1); }
  50% { transform: scaleY(0.4); }
}

.voice-timer {
  color: #FFFFFF;
  font-size: 48rpx;
  font-weight: 300;
  margin-bottom: 16rpx;
}

.voice-hint {
  color: rgba(255, 255, 255, 0.6);
  font-size: 26rpx;
}
</style>
