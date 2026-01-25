<template>
    <view class="container">
        <view class="content-area">
            <view class="meeting-header mx-4 mt-4 p-5 rounded-2xl">
                <view class="flex items-center justify-between mb-3">
                    <text class="text-white/80 text-sm">第12次家庭会议</text>
                    <view class="flex items-center gap-2">
                        <view class="w-2 h-2 bg-red-500 rounded-full" :class="{ 'animate-pulse': isRecording }"></view>
                        <text class="text-white/80 text-sm">{{ isRecording ? '录制中' : '未开始' }}</text>
                    </view>
                </view>
                <text class="text-lg font-bold block">关于如何培养良好学习习惯的讨论</text>
                <view class="flex items-center gap-4 mt-3">
                    <text class="text-white/80 text-sm"><text class="mr-1">👥</text>4人参与</text>
                </view>
            </view>

            <view @click="toggleTimerSize" class="timer-container mx-4" :class="{ 'timer-small': isTimerSmall }">
                <view class="timer-wrapper">
                    <text class="timer-label" v-if="!isTimerSmall">会议时长</text>
                    <text class="timer-display" :class="{ 'timer-small-text': isTimerSmall }">{{ formattedTime }}</text>
                    <text class="timer-hint" v-if="!isTimerSmall">点击缩小 / 再次点击放大</text>
                </view>
            </view>

            <view v-if="!isRecording" class="card mt-4">
                <view class="flex flex-col items-center py-8">
                    <view class="w-32 h-32 bg-purple-100 rounded-full flex items-center justify-center mb-4">
                        <text class="text-5xl">🎙️</text>
                    </view>
                    <text class="text-gray-800 font-medium mb-2">准备开始会议</text>
                    <text class="text-sm text-gray-400 text-center mb-6 px-8">点击下方按钮开始录制，会议将自动记录语音内容</text>
                    <button class="btn btn-primary w-2/3" @click="startRecording">
                        <text>🎬 开始录制</text>
                    </button>
                </view>
            </view>

            <view v-else class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-purple-500">📝</text>实时转写
                    </text>
                    <text class="text-xs text-gray-400">点击文本可编辑</text>
                </view>
                <view class="transcript-container">
                    <view 
                        v-for="(item, index) in transcriptList" 
                        :key="index"
                        class="transcript-item"
                    >
                        <view class="flex items-start gap-2">
                            <view class="speaker-avatar" :style="{ background: item.color }">
                                {{ item.speaker }}
                            </view>
                            <view class="flex-1">
                                <view class="flex items-center gap-2 mb-1">
                                    <text class="text-xs font-medium text-gray-700">{{ item.name }}</text>
                                    <text class="text-xs text-gray-400">{{ item.time }}</text>
                                </view>
                                <textarea 
                                    class="transcript-text" 
                                    :value="item.content"
                                    @input="(e) => updateTranscript(index, e.detail.value)"
                                    :rows="item.content.length > 30 ? 2 : 1"
                                ></textarea>
                            </view>
                        </view>
                    </view>
                    <view class="transcript-item" v-if="isListening">
                        <view class="flex items-start gap-2">
                            <view class="speaker-avatar bg-green-500">
                                🎤
                            </view>
                            <view class="flex-1">
                                <view class="flex items-center gap-2 mb-1">
                                    <text class="text-xs font-medium text-gray-700">正在识别</text>
                                    <view class="flex gap-1">
                                        <view class="w-1 h-3 bg-green-500 rounded animate-pulse"></view>
                                        <view class="w-1 h-3 bg-green-500 rounded animate-pulse" style="animation-delay: 0.1s"></view>
                                        <view class="w-1 h-3 bg-green-500 rounded animate-pulse" style="animation-delay: 0.2s"></view>
                                    </view>
                                </view>
                                <text class="text-sm text-gray-600">{{ listeningText }}</text>
                            </view>
                        </view>
                    </view>
                </view>
            </view>

            <view v-if="isRecording" class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-green-500">✅</text>快速决策
                    </text>
                    <text class="text-xs text-purple-600" @click="addResolution">+ 添加决议</text>
                </view>
                <view class="space-y-3">
                    <view 
                        v-for="(item, index) in resolutions" 
                        :key="index"
                        class="resolution-item"
                    >
                        <view class="flex items-center gap-2 mb-2">
                            <view class="resolution-number">{{ index + 1 }}</view>
                            <input 
                                class="resolution-input flex-1" 
                                type="text"
                                :value="item.content"
                                @input="(e) => updateResolution(index, 'content', e.detail.value)"
                                placeholder="决议内容"
                            />
                            <view class="resolution-avatar" :style="{ background: item.assignee?.color }">
                                {{ item.assignee?.name?.charAt(0) || '?' }}
                            </view>
                        </view>
                        <view class="flex items-center gap-3">
                            <view class="flex-1">
                                <text class="text-xs text-gray-400">责任人</text>
                                <view class="flex gap-1 mt-1">
                                    <view 
                                        v-for="member in familyMembers" 
                                        :key="member.id"
                                        class="member-chip"
                                        :class="{ 'member-chip-active': item.assignee?.id === member.id }"
                                        @click="setAssignee(index, member)"
                                    >
                                        {{ member.name.charAt(0) }}
                                    </view>
                                </view>
                            </view>
                            <view class="w-1/3">
                                <text class="text-xs text-gray-400">截止时间</text>
                                <picker mode="date" :value="item.deadline" @change="(e) => setDeadline(index, e.detail.value)">
                                    <view class="deadline-picker">
                                        <text :class="item.deadline ? 'text-gray-800' : 'text-gray-400'">
                                            {{ item.deadline || '选择日期' }}
                                        </text>
                                        <text class="text-gray-400">📅</text>
                                    </view>
                                </picker>
                            </view>
                        </view>
                    </view>
                </view>
            </view>

            <view v-if="isRecording" class="mt-4 mb-4 mx-4">
                <button class="btn btn-danger w-full" @click="endMeeting">
                    <text>🛑 结束会议</text>
                </button>
            </view>
        </view>

        <view v-if="showSummary" class="summary-modal">
            <view class="summary-content">
                <view class="summary-header">
                    <text class="text-xl font-bold">会议纪要</text>
                    <text class="text-gray-400 text-sm mt-1">共 {{ resolutions.length }} 项待办</text>
                </view>
                
                <scroll-view scroll-y class="summary-body">
                    <view class="summary-section">
                        <view class="section-title">
                            <text class="mr-2">📋</text>
                            <text>议题</text>
                        </view>
                        <view class="section-content">
                            <textarea 
                                class="edit-textarea" 
                                :value="summary.topic"
                                @input="(e) => summary.topic = e.detail.value"
                                rows="2"
                            ></textarea>
                        </view>
                    </view>
                    
                    <view class="summary-section">
                        <view class="section-title">
                            <text class="mr-2">💬</text>
                            <text>讨论内容</text>
                        </view>
                        <view class="section-content">
                            <textarea 
                                class="edit-textarea" 
                                :value="summary.discussion"
                                @input="(e) => summary.discussion = e.detail.value"
                                rows="4"
                            ></textarea>
                        </view>
                    </view>
                    
                    <view class="summary-section">
                        <view class="section-title">
                            <text class="mr-2">✅</text>
                            <text>决议事项 ({{ resolutions.length }})</text>
                        </view>
                        <view class="resolution-list">
                            <view v-for="(item, index) in resolutions" :key="index" class="resolution-card">
                                <view class="flex items-center gap-2 mb-2">
                                    <view class="res-number">{{ index + 1 }}</view>
                                    <textarea 
                                        class="res-content flex-1" 
                                        :value="item.content"
                                        @input="(e) => updateResolution(index, 'content', e.detail.value)"
                                        rows="2"
                                    ></textarea>
                                </view>
                                <view class="flex items-center gap-3 text-xs text-gray-400">
                                    <text>👤 {{ item.assignee?.name || '待分配' }}</text>
                                    <text>📅 {{ item.deadline || '无截止日期' }}</text>
                                </view>
                            </view>
                        </view>
                    </view>
                </scroll-view>
                
                <view class="summary-footer">
                    <button class="btn btn-secondary flex-1" @click="discardSummary">
                        <text>丢弃</text>
                    </button>
                    <button class="btn btn-primary flex-2" @click="saveSummary">
                        <text>保存到家庭档案</text>
                    </button>
                </view>
            </view>
        </view>
    </view>
</template>

<script setup>
import { ref, computed, onUnmounted } from 'vue'

const isRecording = ref(false)
const isListening = ref(false)
const isTimerSmall = ref(false)
const startTime = ref(null)
const elapsedSeconds = ref(0)
const timerInterval = ref(null)
const listeningText = ref('')

const transcriptList = ref([
    { speaker: '爸', name: '张爸爸', color: '#667eea', time: '20:00', content: '今天我们主要讨论一下孩子们的学习习惯问题。' },
    { speaker: '妈', name: '李妈妈', color: '#4caf50', time: '20:01', content: '是的，小明最近作业总是粗心大意，需要重视起来。' },
    { speaker: '明', name: '张小明', color: '#2196f3', time: '20:02', content: '我知道了，我会注意检查的。' },
    { speaker: '爸', name: '张爸爸', color: '#667eea', time: '20:03', content: '我们一起来制定一个具体的改进计划吧。' }
])

const resolutions = ref([
    { content: '每天完成作业后检查一遍', assignee: { id: 3, name: '张小明', color: '#2196f3' }, deadline: '2025-01-25' },
    { content: '周末增加1小时阅读时间', assignee: { id: 3, name: '张小明', color: '#2196f3' }, deadline: '' },
    { content: '电子产品使用不超过1小时/天', assignee: null, deadline: '' }
])

const familyMembers = [
    { id: 1, name: '张爸爸', color: '#667eea' },
    { id: 2, name: '李妈妈', color: '#4caf50' },
    { id: 3, name: '张小明', color: '#2196f3' },
    { id: 4, name: '张小宝', color: '#ffc107' }
]

const showSummary = ref(false)
const summary = ref({
    topic: '关于如何培养良好学习习惯的讨论',
    discussion: '本次家庭会议围绕孩子们的学习习惯培养展开讨论。大家都认同良好的学习习惯对未来的重要性。经过讨论，确定了以下几项具体措施...',
    resolutions: []
})

const formattedTime = computed(() => {
    const hours = Math.floor(elapsedSeconds.value / 3600)
    const minutes = Math.floor((elapsedSeconds.value % 3600) / 60)
    const seconds = elapsedSeconds.value % 60
    return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
})

function toggleTimerSize() {
    isTimerSmall.value = !isTimerSmall.value
}

function startTimer() {
    startTime.value = Date.now()
    timerInterval.value = setInterval(() => {
        elapsedSeconds.value = Math.floor((Date.now() - startTime.value) / 1000)
    }, 1000)
}

function stopTimer() {
    if (timerInterval.value) {
        clearInterval(timerInterval.value)
        timerInterval.value = null
    }
}

async function startRecording() {
    isRecording.value = true
    isListening.value = true
    startTimer()
    
    simulateSpeechRecognition()
}

function simulateSpeechRecognition() {
    const phrases = [
        '关于这个议题，我的看法是...',
        '我同意这个观点',
        '我们可以这样安排...',
        '这个任务我来负责'
    ]
    
    let index = 0
    const interval = setInterval(() => {
        if (!isListening.value || index >= phrases.length) {
            clearInterval(interval)
            return
        }
        listeningText.value = phrases[index]
        index++
    }, 3000)
}

function stopListening() {
    isListening.value = false
}

function updateTranscript(index, value) {
    transcriptList.value[index].content = value
}

function addResolution() {
    resolutions.value.push({
        content: '',
        assignee: null,
        deadline: ''
    })
}

function updateResolution(index, field, value) {
    resolutions.value[index][field] = value
}

function setAssignee(index, member) {
    resolutions.value[index].assignee = member
}

function setDeadline(index, value) {
    resolutions.value[index].deadline = value
}

function endMeeting() {
    stopTimer()
    isRecording.value = false
    isListening.value = false
    showSummary.value = true
    summary.value.resolutions = [...resolutions.value]
}

function discardSummary() {
    showSummary.value = false
    uni.navigateBack()
}

function saveSummary() {
    uni.showToast({
        title: '保存成功',
        icon: 'success'
    })
    setTimeout(() => {
        uni.switchTab({ url: '/pages/family/family' })
    }, 1500)
}

onUnmounted(() => {
    stopTimer()
})
</script>

<style lang="scss" scoped>
.container {
    min-height: 100vh;
    background: #f5f7fa;
}

.content-area {
    padding-bottom: 160rpx;
}

.meeting-header {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
}

.transcript-container {
    max-height: 500rpx;
    overflow-y: auto;
}

.transcript-item {
    padding: 20rpx 0;
    border-bottom: 2rpx solid #f3f4f6;
    
    &:last-child {
        border-bottom: none;
    }
}

.speaker-avatar {
    width: 56rpx;
    height: 56rpx;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 24rpx;
    font-weight: bold;
    flex-shrink: 0;
}

.transcript-text {
    width: 100%;
    font-size: 26rpx;
    color: #4b5563;
    line-height: 1.6;
    background: transparent;
    padding: 0;
    resize: none;
}

.resolution-item {
    padding: 24rpx;
    background: #f9fafb;
    border-radius: 16rpx;
    margin-bottom: 16rpx;
}

.resolution-number {
    width: 40rpx;
    height: 40rpx;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 24rpx;
    font-weight: bold;
    flex-shrink: 0;
}

.resolution-input {
    font-size: 26rpx;
    color: #1f2937;
    background: #fff;
    padding: 12rpx 16rpx;
    border-radius: 8rpx;
    width: 100%;
    height: 56rpx;
    box-sizing: border-box;
    line-height: 1.5;
}

.resolution-avatar {
    width: 48rpx;
    height: 48rpx;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 24rpx;
    font-weight: bold;
}

.member-chip {
    width: 40rpx;
    height: 40rpx;
    border-radius: 50%;
    background: #e5e7eb;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 20rpx;
    color: #6b7280;
    cursor: pointer;
}

.member-chip-active {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
}

.deadline-picker {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 8rpx 12rpx;
    background: #fff;
    border-radius: 8rpx;
    margin-top: 8rpx;
    font-size: 24rpx;
}

.btn-danger {
    background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
    color: #fff;
}

.summary-modal {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.5);
    display: flex;
    align-items: flex-end;
    justify-content: center;
    z-index: 1000;
}

.summary-content {
    width: 100%;
    max-height: 90vh;
    background: #fff;
    border-radius: 32rpx 32rpx 0 0;
    padding: 32rpx;
    padding-bottom: calc(32rpx + env(safe-area-inset-bottom));
}

.summary-header {
    text-align: center;
    padding-bottom: 24rpx;
    border-bottom: 2rpx solid #f3f4f6;
}

.summary-body {
    max-height: 60vh;
    margin-top: 24rpx;
}

.summary-section {
    margin-bottom: 32rpx;
}

.section-title {
    display: flex;
    align-items: center;
    font-size: 28rpx;
    font-weight: 600;
    color: #374151;
    margin-bottom: 16rpx;
}

.section-content {
    background: #f9fafb;
    border-radius: 16rpx;
    padding: 16rpx;
}

.edit-textarea {
    width: 100%;
    font-size: 26rpx;
    color: #4b5563;
    line-height: 1.6;
    background: transparent;
    resize: none;
}

.resolution-list {
    display: flex;
    flex-direction: column;
    gap: 16rpx;
}

.resolution-card {
    background: #f9fafb;
    border-radius: 16rpx;
    padding: 20rpx;
}

.res-number {
    width: 36rpx;
    height: 36rpx;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 22rpx;
    font-weight: bold;
    flex-shrink: 0;
}

.res-content {
    font-size: 26rpx;
    color: #1f2937;
    background: #fff;
    padding: 12rpx;
    border-radius: 8rpx;
    resize: none;
}

.summary-footer {
    display: flex;
    gap: 16rpx;
    margin-top: 24rpx;
    padding-top: 24rpx;
    border-top: 2rpx solid #f3f4f6;
}

.flex-2 {
    flex: 2;
}

.timer-container {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 32rpx;
    padding: 48rpx 32rpx;
    margin-top: 24rpx;
    cursor: pointer;
    transition: all 0.3s ease;
    box-shadow: 0 12rpx 40rpx rgba(102, 126, 234, 0.4);
}

.timer-container:active {
    transform: scale(0.98);
}

.timer-small {
    padding: 16rpx 24rpx;
    margin-top: 16rpx;
    border-radius: 16rpx;
    box-shadow: 0 4rpx 16rpx rgba(102, 126, 234, 0.3);
}

.timer-wrapper {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
}

.timer-label {
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.8);
    margin-bottom: 16rpx;
    letter-spacing: 4rpx;
}

.timer-display {
    font-size: 96rpx;
    font-weight: 700;
    color: #fff;
    font-family: 'SF Mono', 'Monaco', 'Consolas', monospace;
    letter-spacing: 4rpx;
    text-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.2);
    line-height: 1;
    transition: all 0.3s ease;
}

.timer-small-text {
    font-size: 48rpx;
}

.timer-hint {
    font-size: 20rpx;
    color: rgba(255, 255, 255, 0.6);
    margin-top: 16rpx;
}
</style>
