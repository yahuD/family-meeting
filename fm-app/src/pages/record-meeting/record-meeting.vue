<template>
    <view class="container">
        <view class="content-area">
            <view v-if="currentStep === 'members'" class="step-container">
                <view class="step-header">
                    <text class="step-icon">👨‍👩‍👧‍👦</text>
                    <text class="step-title">选择与会人员</text>
                    <text class="step-subtitle">本次会议有哪些家庭成员参加？</text>
                </view>
                
                <view class="members-card">
                    <text class="card-hint">点击选择与会人员</text>
                    <view v-if="loadingFamilyMembers" class="loading-container">
                        <text class="loading-text">加载家庭成员中...</text>
                    </view>
                    <view v-else class="members-grid">
                        <view 
                            v-for="member in allFamilyMembers" 
                            :key="member.id"
                            class="member-item"
                            :class="{ 'member-active': selectedMembers.includes(member.id) }"
                            @click="toggleMember(member.id)"
                        >
                            <view class="member-avatar-lg" :style="{ background: member.color }">
                                <text>{{ member.name.charAt(0) }}</text>
                            </view>
                            <text class="member-name">{{ member.name }}</text>
                            <text v-if="selectedMembers.includes(member.id)" class="member-check">✓</text>
                        </view>
                    </view>
                </view>
                
                <view class="start-btn" @click="goToCreateMeeting" :class="{ 'btn-disabled': selectedMembers.length === 0 }">
                    <text class="btn-text">下一步 →</text>
                </view>
            </view>
            
            <view v-if="currentStep === 'create'" class="step-container">
                <view class="step-header">
                    <text class="step-icon">📦</text>
                    <text class="step-title">决议盒子</text>
                    <text class="step-subtitle">捕捉每一个家庭共识</text>
                </view>
                
                <view class="create-card">
                    <view class="auto-name">
                        <text class="label">会议名称</text>
                        <view class="name-preview" @click="showEditNameDialog">
                            <text class="name-icon">📅</text>
                            <text class="name-text">{{ meetingName || autoMeetingName }}</text>
                            <text class="edit-hint">✏️</text>
                        </view>
                        <text class="hint">点击名称可自定义修改</text>
                    </view>
                    
                    <view class="quick-topics">
                        <text class="label">智能议程推荐</text>
                        <text class="hint">基于您家庭的记录，为您推荐以下议题</text>
                        <view v-if="loadingTopics" class="loading-state">
                            <text class="loading-icon">⏳</text>
                            <text class="loading-text">加载中...</text>
                        </view>
                        <view v-else class="topic-list">
                            <view 
                                v-for="topic in recommendedTopics" 
                                :key="topic.id"
                                class="topic-item"
                                :class="{ 'topic-selected': selectedTopics.includes(topic.id) }"
                                @click="toggleTopic(topic.id)"
                            >
                                <text class="topic-icon">{{ topic.icon }}</text>
                                <text class="topic-name">{{ topic.name }}</text>
                                <text v-if="topic.isHot" class="topic-hot">🔥</text>
                                <text v-if="selectedTopics.includes(topic.id)" class="topic-check">✓</text>
                            </view>
                        </view>
                    </view>
                    
                    <view class="custom-topic">
                        <text class="label">添加自定义议题</text>
                        <view class="input-row">
                            <input 
                                class="custom-input flex-1" 
                                type="text"
                                v-model="customTopic"
                                placeholder="输入关键词，如：国庆出游"
                                maxlength="20"
                                @confirm="addCustomTopic"
                            />
                            <view class="add-btn" @click="addCustomTopic">
                                <text>＋</text>
                            </view>
                        </view>
                        <view v-if="customTopics.length > 0" class="custom-topics-list">
                            <view 
                                v-for="(topic, index) in customTopics" 
                                :key="'custom-' + index"
                                class="custom-topic-item"
                            >
                                <text>{{ topic.icon }} {{ topic.name }}</text>
                                <text class="custom-topic-remove" @click="removeCustomTopic(index)">×</text>
                            </view>
                        </view>
                    </view>
                    
                    <view class="start-btn" @click="startMeeting">
                        <text class="btn-text">🚀 开始会议</text>
                    </view>
                </view>
            </view>
            
            <view v-if="currentStep === 'meeting'" class="step-container">
                <view class="meeting-header">
                    <view class="meeting-title-row">
                        <text class="meeting-title">{{ meetingName }}</text>
                        <view class="timer-wrapper" @click="toggleTimerSize">
                            <view class="timer-display" :class="{ 'timer-small': isTimerSmall }">
                                <text class="timer-icon">⏱️</text>
                                <text class="timer-value">{{ formattedTime }}</text>
                            </view>
                        </view>
                    </view>
                    <scroll-view v-if="activeTopics.length > 0" scroll-x class="topics-bar">
                        <view class="topics-container">
                            <view 
                                v-for="(topic, index) in activeTopics" 
                                :key="index"
                                class="topic-tag"
                                :class="{ 'topic-active': currentTopicIndex === index }"
                                @click="selectTopic(index)"
                            >
                                <text>{{ topic.icon }} {{ topic.name }}</text>
                            </view>
                        </view>
                    </scroll-view>
                </view>
                
                <view class="card-tabs">
                    <view 
                        class="tab-item" 
                        :class="{ 'tab-active': activeCard === 'decision' }"
                        @click="activeCard = 'decision'"
                    >
                        <text class="tab-icon">✅</text>
                        <text class="tab-name">决议</text>
                    </view>
                    <view 
                        class="tab-item" 
                        :class="{ 'tab-active': activeCard === 'task' }"
                        @click="activeCard = 'task'"
                    >
                        <text class="tab-icon">📋</text>
                        <text class="tab-name">待办</text>
                    </view>
                    <view 
                        class="tab-item" 
                        :class="{ 'tab-active': activeCard === 'inspiration' }"
                        @click="activeCard = 'inspiration'"
                    >
                        <text class="tab-icon">💡</text>
                        <text class="tab-name">灵感</text>
                    </view>
                </view>
                
                <view v-if="activeCard === 'decision'" class="card-content">
                    <view class="decision-card">
                        <view class="card-header">
                            <text class="card-title">新增决议</text>
                        </view>
                        
                        <view class="form-group">
                            <text class="group-label">事项</text>
                            <view class="quick-phrases">
                                <view 
                                    v-for="phrase in quickPhrases" 
                                    :key="phrase"
                                    class="phrase-chip"
                                    @click="applyPhrase(phrase)"
                                >
                                    {{ phrase }}
                                </view>
                                <input 
                                    class="phrase-input"
                                    type="text"
                                    v-model="decisionContent"
                                    placeholder="或直接输入事项..."
                                    maxlength="30"
                                />
                            </view>
                        </view>
                        
                        <view class="form-group">
                            <text class="group-label">责任人</text>
                            <view class="member-avatars">
                                <view 
                                    v-for="member in familyMembers" 
                                    :key="member.id"
                                    class="member-avatar"
                                    :class="{ 'member-selected': selectedAssignee?.id === member.id }"
                                    :style="{ background: member.color }"
                                    @click="selectAssignee(member)"
                                >
                                    <text>{{ member.name }}</text>
                                </view>
                            </view>
                        </view>
                        
                        <view class="form-group">
                            <text class="group-label">截止时间</text>
                            <view class="quick-dates">
                                <view 
                                    v-for="date in quickDates" 
                                    :key="date.value"
                                    class="date-chip"
                                    :class="{ 'date-selected': selectedDeadline === date.value }"
                                    @click="selectedDeadline = date.value"
                                >
                                    {{ date.label }}
                                </view>
                            </view>
                        </view>
                        
                        <view class="form-group">
                            <text class="group-label">优先级</text>
                            <view class="priority-options">
                                <view 
                                    class="priority-chip priority-high"
                                    :class="{ 'priority-selected': selectedPriority === 'high' }"
                                    @click="selectedPriority = 'high'"
                                >
                                    <text class="priority-icon">🔴</text>
                                    <text>重要</text>
                                </view>
                                <view 
                                    class="priority-chip priority-medium"
                                    :class="{ 'priority-selected': selectedPriority === 'medium' }"
                                    @click="selectedPriority = 'medium'"
                                >
                                    <text class="priority-icon">🟡</text>
                                    <text>普通</text>
                                </view>
                                <view 
                                    class="priority-chip priority-low"
                                    :class="{ 'priority-selected': selectedPriority === 'low' }"
                                    @click="selectedPriority = 'low'"
                                >
                                    <text class="priority-icon">🔵</text>
                                    <text>低</text>
                                </view>
                            </view>
                        </view>
                        
                        <view class="add-decision-btn" :class="{ 'add-decision-btn-disabled': !canAddDecision }" @click="canAddDecision && addDecision()">
                            <text>✓ 添加决议</text>
                        </view>
                    </view>
                    
                    <view class="decisions-list">
                        <text class="list-title">本次会议决议 ({{ decisions.length }})</text>
                        <view 
                            v-for="(item, index) in decisions" 
                            :key="index"
                            class="decision-item"
                        >
                            <view class="decision-number">{{ index + 1 }}</view>
                            <view class="decision-content">
                                <text class="decision-text">{{ item.content }}</text>
                                <view class="decision-meta">
                                    <view class="meta-tag">
                                        <text class="tag-icon">👤</text>
                                        <text>{{ item.assignee?.name || '待分配' }}</text>
                                    </view>
                                    <view class="meta-tag">
                                        <text class="tag-icon">📅</text>
                                        <text>{{ item.deadline || '无截止' }}</text>
                                    </view>
                                    <view class="meta-tag" :class="'priority-tag-' + item.priority">
                                        <text class="tag-icon">{{ item.priority === 'high' ? '🔴' : item.priority === 'medium' ? '🟡' : '🔵' }}</text>
                                        <text>{{ item.priority === 'high' ? '重要' : item.priority === 'medium' ? '普通' : '低' }}</text>
                                    </view>
                                </view>
                            </view>
                            <view class="decision-delete" @click="removeDecision(index)">×</view>
                        </view>
                    </view>
                </view>
                
                <view v-if="activeCard === 'task'" class="card-content">
                    <view class="task-intro">
                        <text class="intro-icon">📋</text>
                        <text class="intro-text">决议自动生成待办</text>
                    </view>
                    <view class="task-list">
                        <view 
                            v-for="(task, index) in autoTasks" 
                            :key="index"
                            class="task-item"
                        >
                            <view 
                                class="task-checkbox"
                                :class="{ 'task-checked': task.claimed }"
                                @click="toggleTaskClaim(task)"
                            >
                                <text v-if="task.claimed">✓</text>
                            </view>
                            <view class="task-content">
                                <text class="task-text" :class="{ 'task-done': task.claimed }">{{ task.content }}</text>
                                <view class="task-meta">
                                    <view class="task-assignee" :style="{ background: task.assignee?.color }">
                                        {{ task.assignee?.name?.charAt(0) || '?' }}
                                    </view>
                                    <text class="task-deadline">{{ task.deadline }}</text>
                                    <view class="task-priority" :class="'priority-' + task.priority">
                                        <text>{{ task.priority === 'high' ? '重要' : task.priority === 'medium' ? '普通' : '低' }}</text>
                                    </view>
                                </view>
                            </view>
                        </view>
                        <view v-if="autoTasks.length === 0" class="empty-tasks">
                            <text class="empty-text">暂无待办决议</text>
                            <text class="empty-hint">请先添加决议，将自动生成待办</text>
                        </view>
                    </view>
                </view>
                
                <view v-if="activeCard === 'inspiration'" class="card-content">
                    <view class="inspiration-intro">
                        <text class="intro-icon">💡</text>
                        <text class="intro-text">记录灵感，不转写仅回顾</text>
                    </view>
                    
                    <view class="inspiration-options">
                        <view class="inspiration-card" @click="takePhoto">
                            <view class="inspiration-icon bg-blue-100">
                                <text>📷</text>
                            </view>
                            <text class="inspiration-name">拍照</text>
                            <text class="inspiration-hint">白板/笔记照片</text>
                        </view>
                        <view class="inspiration-card" @click="recordVoice">
                            <view class="inspiration-icon bg-purple-100">
                                <text>🎙️</text>
                            </view>
                            <text class="inspiration-name">录音</text>
                            <text class="inspiration-hint">30秒核心观点</text>
                        </view>
                    </view>
                    
                    <view v-if="inspirations.length > 0" class="inspirations-list">
                        <text class="list-title">本次灵感 ({{ inspirations.length }})</text>
                        <view 
                            v-for="(item, index) in inspirations" 
                            :key="index"
                            class="inspiration-item"
                        >
                            <view class="inspiration-type">
                                <text>{{ item.type === 'photo' ? '📷' : '🎙️' }}</text>
                            </view>
                            <view class="inspiration-preview">
                                <text v-if="item.type === 'photo'" class="preview-text">照片已保存</text>
                                <text v-else class="preview-text">{{ item.duration }}s 录音</text>
                            </view>
                            <view class="inspiration-delete" @click="removeInspiration(index)">×</view>
                        </view>
                    </view>
                </view>
                
                <view class="end-meeting-btn" @click="showEndConfirm = true">
                    <text>🛑 结束会议</text>
                </view>
            </view>
            
            <view v-if="currentStep === 'summary'" class="step-container">
                <view class="summary-header">
                    <text class="summary-icon">🎉</text>
                    <text class="summary-title">会议完成！</text>
                    <text class="summary-stats">共 {{ decisions.length }} 项决议，{{ autoTasks.length }} 项待办</text>
                </view>
                
                <view class="summary-card">
                    <view class="summary-section">
                        <view class="section-header">
                            <text class="section-icon">📋</text>
                            <text class="section-title">议题</text>
                        </view>
                        <view class="summary-topics">
                            <view 
                                v-for="(topic, index) in activeTopics" 
                                :key="index"
                                class="summary-topic"
                            >
                                <text>{{ topic.icon }} {{ topic.name }}</text>
                            </view>
                        </view>
                    </view>
                    
                    <view class="summary-section">
                        <view class="section-header">
                            <text class="section-icon">✅</text>
                            <text class="section-title">决议 ({{ decisions.length }})</text>
                        </view>
                        <view class="summary-decisions">
                            <view 
                                v-for="(item, index) in decisions" 
                                :key="index"
                                class="summary-decision"
                            >
                                <view class="decision-badge">{{ index + 1 }}</view>
                                <view class="decision-info">
                                    <text class="decision-text">{{ item.content }}</text>
                                    <view class="decision-tags">
                                        <view class="tag" :style="{ background: item.assignee?.color }">
                                            {{ item.assignee?.name || '待分配' }}
                                        </view>
                                        <view class="tag tag-gray">{{ item.deadline || '无截止' }}</view>
                                        <view class="tag" :class="'tag-priority-' + item.priority">
                                            {{ item.priority === 'high' ? '重要' : item.priority === 'medium' ? '普通' : '低' }}
                                        </view>
                                    </view>
                                </view>
                            </view>
                        </view>
                    </view>
                    
                    <view class="summary-section" v-if="inspirations.length > 0">
                        <view class="section-header">
                            <text class="section-icon">💡</text>
                            <text class="section-title">灵感 ({{ inspirations.length }})</text>
                        </view>
                        <view class="summary-inspirations">
                            <view 
                                v-for="(item, index) in inspirations" 
                                :key="index"
                                class="summary-inspiration"
                            >
                                <text>{{ item.type === 'photo' ? '📷' : '🎙️' }} {{ item.type === 'photo' ? '照片' : item.duration + 's录音' }}</text>
                            </view>
                        </view>
                    </view>
                </view>
                
                <view class="summary-actions">
                    <view class="action-btn secondary" @click="discardMeeting">
                        <text>丢弃</text>
                    </view>
                    <view class="action-btn primary" @click="saveMeeting">
                        <text>💾 保存到家庭档案</text>
                    </view>
                </view>
            </view>
        </view>
        
        <view v-if="showEndConfirm" class="modal-mask" @click="showEndConfirm = false">
            <view class="modal-content" @click.stop>
                <view class="modal-icon">🤔</view>
                <text class="modal-title">确定结束会议？</text>
                <text class="modal-text">将生成会议纪要，可编辑后保存</text>
                <view class="modal-actions">
                    <view class="modal-btn secondary" @click="showEndConfirm = false">
                        <text>继续开会</text>
                    </view>
                    <view class="modal-btn primary" @click="endMeeting">
                        <text>结束</text>
                    </view>
                </view>
            </view>
        </view>
        
        <view v-if="showNameDialog" class="modal-mask" @click="showNameDialog = false">
            <view class="modal-content dialog-small" @click.stop>
                <text class="dialog-title">修改会议名称</text>
                <input 
                    class="dialog-input"
                    type="text"
                    v-model="editingName"
                    placeholder="输入会议名称"
                    maxlength="30"
                    :focus="showNameDialog"
                />
                <view class="dialog-actions">
                    <view class="dialog-btn secondary" @click="showNameDialog = false">
                        <text>取消</text>
                    </view>
                    <view class="dialog-btn primary" @click="confirmEditName">
                        <text>确定</text>
                    </view>
                </view>
            </view>
        </view>
    </view>
</template>

<script setup>
import { ref, computed, onUnmounted } from 'vue'
import { api } from '@/api/index.js'

const currentStep = ref('members')
const showEndConfirm = ref(false)
const showNameDialog = ref(false)
const editingName = ref('')

const isTimerSmall = ref(false)
const startTime = ref(null)
const elapsedSeconds = ref(0)
const timerInterval = ref(null)

const activeCard = ref('decision')
const currentTopicIndex = ref(0)

const meetingName = ref('')
const customTopic = ref('')
const selectedTopics = ref([])
const selectedMembers = ref([])

const selectedAssignee = ref(null)
const selectedDeadline = ref('')
const selectedPriority = ref('medium')
const decisionContent = ref('')

const decisions = ref([])
const autoTasks = ref([])
const inspirations = ref([])
const customTopics = ref([])

const recommendedTopics = ref([])
const loadingTopics = ref(false)

const allFamilyMembers = ref([
    { id: 1, name: '爸爸', color: '#667eea' },
    { id: 2, name: '妈妈', color: '#ec4899' },
    { id: 3, name: '小明', color: '#22c55e' },
    { id: 4, name: '小红', color: '#f59e0b' }
])
const loadingFamilyMembers = ref(false)

const familyMembers = computed(() => {
    return allFamilyMembers.value.filter(m => selectedMembers.value.includes(m.id))
})

async function loadFamilyMembers() {
    loadingFamilyMembers.value = true
    try {
        const res = await api.getCurrentFamily()
        if (res.code === 200 && res.members) {
            allFamilyMembers.value = res.members.map((member, index) => {
                const colors = ['#667eea', '#ec4899', '#22c55e', '#f59e0b', '#8b5cf6', '#ef4444']
                return {
                    id: member.id,
                    name: member.name,
                    color: member.avatarColor || colors[index % colors.length]
                }
            })
        }
    } catch (error) {
        console.error('获取家庭成员失败:', error)
        // 使用默认数据作为备用
        allFamilyMembers.value = [
            { id: 1, name: '爸爸', color: '#667eea' },
            { id: 2, name: '妈妈', color: '#ec4899' },
            { id: 3, name: '小明', color: '#22c55e' },
            { id: 4, name: '小红', color: '#f59e0b' }
        ]
    } finally {
        loadingFamilyMembers.value = false
    }
}

// 组件挂载时加载家庭成员
loadFamilyMembers()

const quickPhrases = ['购买', '制定', '安排', '减少', '增加', '整理']

const quickDates = [
    { value: '今天', label: '今天' },
    { value: '明天', label: '明天' },
    { value: '本周末', label: '本周末' },
    { value: '下周', label: '下周' },
    { value: '下月5号', label: '下月5号' },
    { value: '待定', label: '待定' }
]

async function loadRecommendedTopics() {
    loadingTopics.value = true
    try {
        const res = await api.getRecommendedTopics({ childAge: 10 }, 5)
        if (res.code === 200 && res.data) {
            recommendedTopics.value = res.data.map(topic => ({
                id: topic.id,
                name: topic.title || topic.name,
                icon: topic.icon,
                isHot: topic.isHot || false,
                likeCount: topic.likeCount || 0,
                usageCount: topic.usageCount || 0
            }))
        }
    } catch (error) {
        console.error('加载推荐议题失败:', error)
        recommendedTopics.value = [
            { id: 1, name: '零花钱管理', icon: '💰' },
            { id: 2, name: '屏幕时间规则', icon: '📱' },
            { id: 3, name: '周末活动', icon: '🎉' },
            { id: 4, name: '学习习惯', icon: '📚' },
            { id: 5, name: '家务分工', icon: '🧹' }
        ]
    } finally {
        loadingTopics.value = false
    }
}

const activeTopics = computed(() => {
    const topics = []
    selectedTopics.value.forEach(id => {
        const topic = recommendedTopics.value.find(t => t.id === id)
        if (topic) topics.push(topic)
    })
    customTopics.value.forEach(topic => {
        topics.push(topic)
    })
    return topics
})

const autoMeetingName = computed(() => {
    const now = new Date()
    const week = Math.ceil(now.getDate() / 7)
    const month = now.getMonth() + 1
    return `${now.getFullYear()}年${month}月第${week}周家庭会议`
})

const formattedTime = computed(() => {
    const hours = Math.floor(elapsedSeconds.value / 3600)
    const minutes = Math.floor((elapsedSeconds.value % 3600) / 60)
    const seconds = elapsedSeconds.value % 60
    return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
})

const canAddDecision = computed(() => {
    return decisionContent.value.trim().length > 0 && selectedAssignee.value !== null
})

function toggleMember(id) {
    const index = selectedMembers.value.indexOf(id)
    if (index > -1) {
        selectedMembers.value.splice(index, 1)
    } else {
        selectedMembers.value.push(id)
    }
}

function goToCreateMeeting() {
    if (selectedMembers.value.length === 0) {
        uni.showToast({ title: '请选择与会人员', icon: 'none' })
        return
    }
    currentStep.value = 'create'
    loadRecommendedTopics()
}

function showEditNameDialog() {
    editingName.value = meetingName.value || autoMeetingName.value
    showNameDialog.value = true
}

function confirmEditName() {
    if (editingName.value.trim()) {
        meetingName.value = editingName.value.trim()
    }
    showNameDialog.value = false
}

function toggleTopic(id) {
    const index = selectedTopics.value.indexOf(id)
    if (index > -1) {
        selectedTopics.value.splice(index, 1)
    } else {
        if (selectedTopics.value.length >= 3) {
            uni.showToast({ title: '最多选择3个议题', icon: 'none' })
            return
        }
        selectedTopics.value.push(id)
    }
}

function addCustomTopic() {
    const text = customTopic.value.trim()
    if (!text) return
    
    customTopics.value.push({
        id: Date.now(),
        name: text,
        icon: '📌'
    })
    customTopic.value = ''
}

function removeCustomTopic(index) {
    customTopics.value.splice(index, 1)
}

function selectTopic(index) {
    currentTopicIndex.value = index
}

function applyPhrase(phrase) {
    decisionContent.value = phrase
}

async function addDecision() {
    if (!decisionContent.value.trim()) {
        uni.showToast({ title: '请输入事项', icon: 'none' })
        return
    }
    
    if (!selectedAssignee.value) {
        uni.showToast({ title: '请选择责任人', icon: 'none' })
        return
    }
    
    const decision = {
        content: decisionContent.value.trim(),
        assignee: selectedAssignee.value,
        deadline: selectedDeadline.value || '待定',
        priority: selectedPriority.value
    }
    
    try {
        // 调用API创建决议
        const res = await api.createTodo({
            title: decision.content,
            assignee: decision.assignee.name,
            deadline: decision.deadline
        })
        
        if (res.code === 200 && res.data) {
            // 添加到本地列表
            decisions.value.push({
                ...decision,
                id: res.data.id
            })
            
            autoTasks.value.push({
                content: decision.content,
                assignee: decision.assignee,
                deadline: decision.deadline,
                priority: decision.priority,
                claimed: false,
                id: res.data.id
            })
            
            selectedAssignee.value = null
            selectedDeadline.value = ''
            selectedPriority.value = 'medium'
            decisionContent.value = ''
            
            uni.showToast({ title: '已添加决议', icon: 'success' })
        } else {
            uni.showToast({ title: '添加决议失败', icon: 'none' })
        }
    } catch (error) {
        console.error('添加决议失败:', error)
        // 本地添加作为备用
        decisions.value.push({
            ...decision,
            id: Date.now()
        })
        
        autoTasks.value.push({
            content: decision.content,
            assignee: decision.assignee,
            deadline: decision.deadline,
            priority: decision.priority,
            claimed: false,
            id: Date.now()
        })
        
        selectedAssignee.value = null
        selectedDeadline.value = ''
        selectedPriority.value = 'medium'
        decisionContent.value = ''
        
        uni.showToast({ title: '已添加决议', icon: 'success' })
    }
}

async function removeDecision(index) {
    const removed = decisions.value[index]
    
    try {
        // 调用API删除决议
        if (removed.id) {
            const res = await api.deleteTodo(removed.id)
            if (res.code !== 200) {
                uni.showToast({ title: '删除决议失败', icon: 'none' })
                return
            }
        }
        
        // 从本地列表中删除
        decisions.value.splice(index, 1)
        const taskIndex = autoTasks.value.findIndex(t => t.id === removed.id || (t.content === removed.content && t.assignee?.id === removed.assignee?.id))
        if (taskIndex > -1) {
            autoTasks.value.splice(taskIndex, 1)
        }
        
        uni.showToast({ title: '已删除决议', icon: 'success' })
    } catch (error) {
        console.error('删除决议失败:', error)
        // 本地删除作为备用
        decisions.value.splice(index, 1)
        const taskIndex = autoTasks.value.findIndex(t => t.content === removed.content && t.assignee?.id === removed.assignee?.id)
        if (taskIndex > -1) {
            autoTasks.value.splice(taskIndex, 1)
        }
        
        uni.showToast({ title: '已删除决议', icon: 'success' })
    }
}

function toggleTaskClaim(task) {
    task.claimed = !task.claimed
}

function selectAssignee(member) {
    if (selectedAssignee.value?.id === member.id) {
        selectedAssignee.value = null
    } else {
        selectedAssignee.value = member
    }
}

function takePhoto() {
    uni.chooseImage({
        count: 1,
        success: (res) => {
            inspirations.value.push({
                type: 'photo',
                url: res.tempFilePaths[0],
                timestamp: Date.now()
            })
            uni.showToast({ title: '照片已保存', icon: 'success' })
        }
    })
}

function recordVoice() {
    uni.showModal({
        title: '录音功能',
        content: '请使用系统录音功能录制最多30秒语音',
        showCancel: false
    })
    
    inspirations.value.push({
        type: 'voice',
        duration: 30,
        timestamp: Date.now()
    })
}

function removeInspiration(index) {
    inspirations.value.splice(index, 1)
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

function toggleTimerSize() {
    isTimerSmall.value = !isTimerSmall.value
}

function startMeeting() {
    meetingName.value = autoMeetingName.value
    currentStep.value = 'meeting'
    startTimer()
}

function endMeeting() {
    showEndConfirm.value = false
    stopTimer()
    currentStep.value = 'summary'
}

function discardMeeting() {
    uni.showModal({
        title: '确认丢弃',
        content: '确定要丢弃本次会议记录吗？',
        success: (res) => {
            if (res.confirm) {
                uni.navigateBack()
            }
        }
    })
}

async function saveMeeting() {
    uni.showLoading({ title: '保存中...' })
    
    try {
        // 准备会议数据
        const meetingData = {
            title: meetingName.value || autoMeetingName.value,
            date: new Date().toISOString().split('T')[0],
            time: new Date().toLocaleTimeString('zh-CN', {
                hour: '2-digit',
                minute: '2-digit'
            }),
            location: '家中',
            duration: formattedTime.value,
            members: selectedMembers.value.map(memberId => {
                const member = allFamilyMembers.value.find(m => m.id === memberId)
                return member ? member.name : ''
            }).filter(Boolean),
            topics: activeTopics.value.map(topic => topic.name),
            decisions: decisions.value,
            inspirations: inspirations.value
        }
        
        // 调用API创建会议
        const res = await api.createMeeting(meetingData)
        
        if (res.code === 200) {
            uni.hideLoading()
            uni.showToast({ title: '保存成功', icon: 'success' })
            
            setTimeout(() => {
                uni.switchTab({ url: '/pages/family/family' })
            }, 1500)
        } else {
            uni.hideLoading()
            uni.showToast({ title: '保存失败', icon: 'none' })
        }
    } catch (error) {
        console.error('保存会议失败:', error)
        uni.hideLoading()
        uni.showToast({ title: '保存失败', icon: 'none' })
    }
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
    padding: 24rpx;
    padding-bottom: 160rpx;
}

.step-container {
    max-width: 600rpx;
    margin: 0 auto;
}

.step-header {
    text-align: center;
    margin-bottom: 48rpx;
}

.step-icon {
    font-size: 80rpx;
    display: block;
    margin-bottom: 16rpx;
}

.step-title {
    font-size: 40rpx;
    font-weight: bold;
    color: #1f2937;
    display: block;
}

.step-subtitle {
    font-size: 26rpx;
    color: #9ca3af;
    margin-top: 8rpx;
}

.members-card {
    background: #fff;
    border-radius: 24rpx;
    padding: 32rpx;
    box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.08);
}

.members-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 24rpx;
    margin-top: 24rpx;
}

.loading-container {
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 100rpx 0;
}

.loading-text {
    font-size: 28rpx;
    color: #999;
}

.member-item {
    position: relative;
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 32rpx 16rpx;
    background: #f9fafb;
    border-radius: 20rpx;
    border: 4rpx solid transparent;
    transition: all 0.3s;
}

.member-active {
    background: #eff6ff;
    border-color: #3b82f6;
}

.member-avatar-lg {
    width: 96rpx;
    height: 96rpx;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 36rpx;
    font-weight: 600;
    margin-bottom: 12rpx;
}

.member-name {
    font-size: 28rpx;
    color: #374151;
    font-weight: 500;
}

.member-check {
    position: absolute;
    top: 12rpx;
    right: 12rpx;
    width: 40rpx;
    height: 40rpx;
    background: #3b82f6;
    border-radius: 50%;
    color: #fff;
    font-size: 24rpx;
    display: flex;
    align-items: center;
    justify-content: center;
}

.create-card {
    background: #fff;
    border-radius: 32rpx;
    padding: 40rpx;
    box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.08);
}

.auto-name {
    margin-bottom: 40rpx;
}

.name-preview {
    display: flex;
    align-items: center;
    gap: 16rpx;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 24rpx 32rpx;
    border-radius: 16rpx;
    margin: 16rpx 0;
}

.name-icon {
    font-size: 40rpx;
}

.name-text {
    flex: 1;
    font-size: 32rpx;
    color: #fff;
    font-weight: 600;
}

.edit-hint {
    font-size: 28rpx;
    opacity: 0.8;
}

.quick-topics {
    margin-bottom: 40rpx;
}

.topic-list {
    display: flex;
    flex-wrap: wrap;
    gap: 16rpx;
    margin-top: 16rpx;
}

.topic-item {
    display: flex;
    align-items: center;
    gap: 12rpx;
    padding: 16rpx 20rpx;
    background: #f3f4f6;
    border-radius: 24rpx;
    border: 4rpx solid transparent;
    transition: all 0.3s;
}

.topic-selected {
    background: #f0fdf4;
    border-color: #22c55e;
}

.topic-icon {
    font-size: 32rpx;
}

.topic-name {
    font-size: 26rpx;
    color: #374151;
}

.topic-check {
    color: #22c55e;
    font-weight: bold;
}

.topic-hot {
    font-size: 20rpx;
    margin-left: auto;
}

.loading-state {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 12rpx;
    padding: 40rpx;
    color: #9ca3af;
}

.loading-icon {
    font-size: 32rpx;
}

.loading-text {
    font-size: 26rpx;
}

.custom-topic {
    margin-bottom: 40rpx;
}

.input-row {
    display: flex;
    gap: 16rpx;
    margin-top: 16rpx;
}

.custom-input {
    background: #f9fafb;
    border: 2rpx solid #e5e7eb;
    border-radius: 12rpx;
    padding: 20rpx 24rpx;
    font-size: 28rpx;
}

.add-btn {
    width: 80rpx;
    height: 80rpx;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 12rpx;
    display: flex;
    align-items: center;
    justify-content: center;
}

.add-btn text {
    color: #fff;
    font-size: 40rpx;
}

.custom-topics-list {
    display: flex;
    flex-wrap: wrap;
    gap: 12rpx;
    margin-top: 16rpx;
}

.custom-topic-item {
    display: flex;
    align-items: center;
    gap: 8rpx;
    padding: 12rpx 16rpx;
    background: #fef3c7;
    border-radius: 16rpx;
    font-size: 26rpx;
    color: #92400e;
}

.custom-topic-remove {
    color: #ef4444;
    font-size: 28rpx;
    font-weight: bold;
}

.start-btn {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 28rpx;
    border-radius: 16rpx;
    text-align: center;
    margin-top: 32rpx;
}

.btn-disabled {
    opacity: 0.5;
}

.btn-text {
    color: #fff;
    font-size: 32rpx;
    font-weight: 600;
}

.meeting-header {
    margin-bottom: 24rpx;
}

.meeting-title-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16rpx;
    margin-bottom: 16rpx;
}

.meeting-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #1f2937;
    flex: 1;
}

.timer-wrapper {
    flex-shrink: 0;
}

.timer-display {
    display: flex;
    align-items: center;
    gap: 8rpx;
    background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
    padding: 16rpx 24rpx;
    border-radius: 32rpx;
    box-shadow: 0 4rpx 12rpx rgba(245, 158, 11, 0.3);
}

.timer-display.timer-small {
    padding: 8rpx 16rpx;
}

.timer-icon {
    font-size: 28rpx;
}

.timer-value {
    font-size: 36rpx;
    font-weight: 700;
    color: #78350f;
    font-family: 'SF Mono', Monaco, monospace;
}

.timer-display.timer-small .timer-value {
    font-size: 24rpx;
}

.topics-bar {
    margin-top: 12rpx;
}

.topics-container {
    display: flex;
    gap: 12rpx;
    padding: 8rpx 0;
}

.topic-tag {
    display: inline-flex;
    align-items: center;
    gap: 6rpx;
    padding: 12rpx 20rpx;
    background: #f3f4f6;
    border-radius: 20rpx;
    font-size: 26rpx;
    color: #6b7280;
    white-space: nowrap;
    transition: all 0.2s;
}

.topic-active {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
}

.card-tabs {
    display: flex;
    background: #fff;
    border-radius: 16rpx;
    padding: 8rpx;
    margin-bottom: 24rpx;
}

.tab-item {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8rpx;
    padding: 16rpx;
    border-radius: 12rpx;
    font-size: 28rpx;
    color: #6b7280;
}

.tab-active {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
}

.card-content {
    padding-bottom: 120rpx;
}

.decision-card {
    background: #fff;
    border-radius: 24rpx;
    padding: 32rpx;
    margin-bottom: 24rpx;
}

.card-header {
    margin-bottom: 24rpx;
}

.card-title {
    font-size: 32rpx;
    font-weight: 600;
    color: #1f2937;
    display: block;
}

.card-hint {
    font-size: 24rpx;
    color: #9ca3af;
    margin-top: 4rpx;
}

.form-group {
    margin-bottom: 28rpx;
}

.group-label {
    display: block;
    font-size: 26rpx;
    font-weight: 500;
    color: #374151;
    margin-bottom: 12rpx;
}

.quick-phrases {
    display: flex;
    flex-wrap: wrap;
    gap: 12rpx;
}

.phrase-chip {
    padding: 12rpx 20rpx;
    background: #f3f4f6;
    border-radius: 16rpx;
    font-size: 26rpx;
    color: #4b5563;
    transition: all 0.2s;
}

.phrase-chip:active {
    background: #e5e7eb;
}

.phrase-input {
    width: 100%;
    background: #f9fafb;
    border: 2rpx solid #e5e7eb;
    border-radius: 12rpx;
    padding: 16rpx 20rpx;
    font-size: 28rpx;
    margin-top: 12rpx;
}

.member-avatars {
    display: flex;
    gap: 16rpx;
}

.member-avatar {
    width: 88rpx;
    height: 88rpx;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 24rpx;
    font-weight: 600;
    border: 4rpx solid transparent;
    transition: all 0.2s;
}

.member-avatar:active {
    transform: scale(0.95);
}

.member-selected {
    border-color: #667eea;
    box-shadow: 0 0 0 4rpx rgba(102, 126, 234, 0.3);
}

.quick-dates {
    display: flex;
    flex-wrap: wrap;
    gap: 12rpx;
}

.date-chip {
    padding: 12rpx 20rpx;
    background: #f3f4f6;
    border-radius: 16rpx;
    font-size: 26rpx;
    color: #4b5563;
    border: 2rpx solid transparent;
    transition: all 0.2s;
}

.date-chip:active {
    transform: scale(0.95);
}

.date-selected {
    background: #eff6ff;
    border-color: #3b82f6;
    color: #1d4ed8;
}

.priority-options {
    display: flex;
    gap: 16rpx;
}

.priority-chip {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8rpx;
    padding: 16rpx 20rpx;
    border-radius: 16rpx;
    font-size: 26rpx;
    border: 2rpx solid transparent;
    transition: all 0.2s;
}

.priority-chip:active {
    transform: scale(0.95);
}

.priority-high {
    background: #fef2f2;
    color: #dc2626;
    border-color: #fecaca;
}

.priority-high.priority-selected {
    background: #fee2e2;
    border-color: #ef4444;
    box-shadow: 0 0 0 4rpx rgba(239, 68, 68, 0.2);
}

.priority-medium {
    background: #fefce8;
    color: #ca8a04;
    border-color: #fef08a;
}

.priority-medium.priority-selected {
    background: #fef9c3;
    border-color: #eab308;
    box-shadow: 0 0 0 4rpx rgba(234, 179, 8, 0.2);
}

.priority-low {
    background: #eff6ff;
    color: #2563eb;
    border-color: #bfdbfe;
}

.priority-low.priority-selected {
    background: #dbeafe;
    border-color: #3b82f6;
    box-shadow: 0 0 0 4rpx rgba(59, 130, 246, 0.2);
}

.priority-icon {
    font-size: 24rpx;
}

.add-decision-btn {
    background: linear-gradient(135deg, #22c55e 0%, #16a34a 100%);
    padding: 24rpx;
    border-radius: 16rpx;
    text-align: center;
    margin-top: 24rpx;
}

.add-decision-btn text {
    color: #fff;
    font-size: 30rpx;
    font-weight: 600;
}

.add-decision-btn-disabled {
    opacity: 0.5;
}

.decisions-list {
    background: #fff;
    border-radius: 24rpx;
    padding: 32rpx;
}

.list-title {
    font-size: 28rpx;
    font-weight: 600;
    color: #1f2937;
    display: block;
    margin-bottom: 20rpx;
}

.decision-item {
    display: flex;
    align-items: flex-start;
    gap: 16rpx;
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f3f4f6;
}

.decision-item:last-child {
    border-bottom: none;
}

.decision-number {
    width: 48rpx;
    height: 48rpx;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 50%;
    color: #fff;
    font-size: 24rpx;
    font-weight: 600;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
}

.decision-content {
    flex: 1;
}

.decision-text {
    font-size: 28rpx;
    color: #1f2937;
    display: block;
    margin-bottom: 8rpx;
}

.decision-meta {
    display: flex;
    gap: 16rpx;
}

.meta-tag {
    display: flex;
    align-items: center;
    gap: 6rpx;
    font-size: 22rpx;
    color: #6b7280;
}

.priority-tag-high {
    color: #dc2626;
}

.priority-tag-medium {
    color: #ca8a04;
}

.priority-tag-low {
    color: #2563eb;
}

.decision-delete {
    width: 48rpx;
    height: 48rpx;
    background: #fef2f2;
    border-radius: 50%;
    color: #ef4444;
    font-size: 28rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
}

.task-intro, .inspiration-intro {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 12rpx;
    padding: 32rpx;
    background: #fff;
    border-radius: 24rpx;
    margin-bottom: 24rpx;
}

.intro-icon {
    font-size: 40rpx;
}

.intro-text {
    font-size: 28rpx;
    color: #6b7280;
}

.task-list {
    background: #fff;
    border-radius: 24rpx;
    padding: 32rpx;
}

.task-item {
    display: flex;
    align-items: center;
    gap: 16rpx;
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f3f4f6;
}

.task-item:last-child {
    border-bottom: none;
}

.task-checkbox {
    width: 44rpx;
    height: 44rpx;
    border: 3rpx solid #d1d5db;
    border-radius: 12rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    transition: all 0.2s;
}

.task-checkbox:active {
    transform: scale(0.9);
}

.task-checked {
    background: linear-gradient(135deg, #22c55e 0%, #16a34a 100%);
    border-color: #22c55e;
}

.task-checked text {
    color: #fff;
    font-size: 24rpx;
}

.task-content {
    flex: 1;
}

.task-text {
    font-size: 28rpx;
    color: #1f2937;
    display: block;
    margin-bottom: 8rpx;
}

.task-text.task-done {
    color: #9ca3af;
    text-decoration: line-through;
}

.task-meta {
    display: flex;
    align-items: center;
    gap: 12rpx;
}

.task-assignee {
    width: 32rpx;
    height: 32rpx;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 20rpx;
    font-weight: 600;
}

.task-deadline {
    font-size: 22rpx;
    color: #6b7280;
}

.task-priority {
    font-size: 20rpx;
    padding: 4rpx 10rpx;
    border-radius: 8rpx;
}

.task-priority.high {
    background: #fee2e2;
    color: #dc2626;
}

.task-priority.medium {
    background: #fef9c3;
    color: #ca8a04;
}

.task-priority.low {
    background: #dbeafe;
    color: #2563eb;
}

.task-priority {
    font-size: 20rpx;
    padding: 4rpx 10rpx;
    border-radius: 8rpx;
}

.task-priority.high {
    background: #fee2e2;
    color: #dc2626;
}

.task-priority.medium {
    background: #fef9c3;
    color: #ca8a04;
}

.task-priority.low {
    background: #dbeafe;
    color: #2563eb;
}

.empty-tasks {
    text-align: center;
    padding: 48rpx 0;
}

.empty-text {
    font-size: 28rpx;
    color: #6b7280;
    display: block;
    margin-bottom: 8rpx;
}

.empty-hint {
    font-size: 24rpx;
    color: #9ca3af;
}

.inspiration-options {
    display: flex;
    gap: 24rpx;
    margin-bottom: 24rpx;
}

.inspiration-card {
    flex: 1;
    background: #fff;
    border-radius: 24rpx;
    padding: 32rpx;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12rpx;
    transition: all 0.2s;
}

.inspiration-card:active {
    transform: scale(0.98);
}

.inspiration-icon {
    width: 96rpx;
    height: 96rpx;
    border-radius: 24rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 48rpx;
}

.inspiration-name {
    font-size: 28rpx;
    font-weight: 600;
    color: #1f2937;
}

.inspiration-hint {
    font-size: 22rpx;
    color: #9ca3af;
}

.inspirations-list {
    background: #fff;
    border-radius: 24rpx;
    padding: 32rpx;
}

.inspiration-item {
    display: flex;
    align-items: center;
    gap: 16rpx;
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f3f4f6;
}

.inspiration-item:last-child {
    border-bottom: none;
}

.inspiration-type {
    width: 56rpx;
    height: 56rpx;
    background: #f3f4f6;
    border-radius: 16rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 28rpx;
}

.inspiration-preview {
    flex: 1;
}

.preview-text {
    font-size: 28rpx;
    color: #1f2937;
}

.inspiration-delete {
    width: 48rpx;
    height: 48rpx;
    background: #fef2f2;
    border-radius: 50%;
    color: #ef4444;
    font-size: 28rpx;
    display: flex;
    align-items: center;
    justify-content: center;
}

.end-meeting-btn {
    position: fixed;
    bottom: 32rpx;
    left: 50%;
    transform: translateX(-50%);
    background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
    padding: 24rpx 64rpx;
    border-radius: 48rpx;
    box-shadow: 0 8rpx 24rpx rgba(239, 68, 68, 0.4);
}

.end-meeting-btn text {
    color: #fff;
    font-size: 30rpx;
    font-weight: 600;
}

.summary-header {
    text-align: center;
    margin-bottom: 32rpx;
}

.summary-icon {
    font-size: 80rpx;
    display: block;
    margin-bottom: 16rpx;
}

.summary-title {
    font-size: 40rpx;
    font-weight: bold;
    color: #1f2937;
    display: block;
}

.summary-stats {
    font-size: 26rpx;
    color: #6b7280;
    margin-top: 8rpx;
}

.summary-card {
    background: #fff;
    border-radius: 24rpx;
    padding: 32rpx;
    margin-bottom: 32rpx;
}

.summary-section {
    margin-bottom: 32rpx;
}

.summary-section:last-child {
    margin-bottom: 0;
}

.section-header {
    display: flex;
    align-items: center;
    gap: 12rpx;
    margin-bottom: 16rpx;
}

.section-icon {
    font-size: 32rpx;
}

.section-title {
    font-size: 28rpx;
    font-weight: 600;
    color: #1f2937;
}

.summary-topics {
    display: flex;
    flex-wrap: wrap;
    gap: 12rpx;
}

.summary-topic {
    padding: 12rpx 20rpx;
    background: #f3f4f6;
    border-radius: 16rpx;
    font-size: 26rpx;
    color: #4b5563;
}

.summary-decisions {
    display: flex;
    flex-direction: column;
    gap: 16rpx;
}

.summary-decision {
    display: flex;
    align-items: flex-start;
    gap: 16rpx;
    padding: 20rpx;
    background: #f9fafb;
    border-radius: 16rpx;
}

.decision-badge {
    width: 40rpx;
    height: 40rpx;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 50%;
    color: #fff;
    font-size: 22rpx;
    font-weight: 600;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
}

.decision-info {
    flex: 1;
}

.decision-tags {
    display: flex;
    gap: 12rpx;
    margin-top: 8rpx;
}

.tag {
    padding: 6rpx 12rpx;
    border-radius: 8rpx;
    font-size: 20rpx;
    color: #fff;
}

.tag-gray {
    background: #f3f4f6;
    color: #6b7280;
}

.tag-priority-high {
    background: #fee2e2;
    color: #dc2626;
}

.tag-priority-medium {
    background: #fef9c3;
    color: #ca8a04;
}

.tag-priority-low {
    background: #dbeafe;
    color: #2563eb;
}

.summary-inspirations {
    display: flex;
    flex-wrap: wrap;
    gap: 12rpx;
}

.summary-inspiration {
    padding: 12rpx 16rpx;
    background: #fef3c7;
    border-radius: 12rpx;
    font-size: 24rpx;
    color: #92400e;
}

.summary-actions {
    display: flex;
    gap: 24rpx;
}

.action-btn {
    flex: 1;
    padding: 28rpx;
    border-radius: 16rpx;
    text-align: center;
    font-size: 30rpx;
    font-weight: 600;
}

.action-btn.secondary {
    background: #f3f4f6;
    color: #6b7280;
}

.action-btn.primary {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
}

.modal-mask {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.5);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 1000;
}

.modal-content {
    background: #fff;
    border-radius: 32rpx;
    padding: 48rpx;
    width: 560rpx;
    max-width: 80vw;
    text-align: center;
}

.modal-content.dialog-small {
    padding: 32rpx;
}

.modal-icon {
    font-size: 80rpx;
    display: block;
    margin-bottom: 16rpx;
}

.modal-title {
    font-size: 34rpx;
    font-weight: bold;
    color: #1f2937;
    display: block;
    margin-bottom: 8rpx;
}

.modal-text {
    font-size: 26rpx;
    color: #6b7280;
    margin-bottom: 32rpx;
}

.dialog-title {
    font-size: 32rpx;
    font-weight: 600;
    color: #1f2937;
    display: block;
    margin-bottom: 24rpx;
}

.dialog-input {
    background: #f9fafb;
    border: 2rpx solid #e5e7eb;
    border-radius: 12rpx;
    padding: 20rpx 24rpx;
    font-size: 28rpx;
    text-align: left;
    margin-bottom: 24rpx;
}

.modal-actions, .dialog-actions {
    display: flex;
    gap: 16rpx;
}

.modal-btn, .dialog-btn {
    flex: 1;
    padding: 24rpx;
    border-radius: 16rpx;
    text-align: center;
    font-size: 28rpx;
    font-weight: 600;
}

.modal-btn.secondary, .dialog-btn.secondary {
    background: #f3f4f6;
    color: #6b7280;
}

.modal-btn.primary, .dialog-btn.primary {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
}

.deadline-chip {
    padding: 12rpx 20rpx;
    background: #f3f4f6;
    border-radius: 16rpx;
    font-size: 26rpx;
    color: #4b5563;
}

.deadline-selected {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
}

.task-intro, .inspiration-intro {
    display: flex;
    align-items: center;
    gap: 12rpx;
    background: #fff;
    padding: 24rpx;
    border-radius: 16rpx;
    margin-bottom: 24rpx;
}

.intro-icon {
    font-size: 40rpx;
}

.intro-text {
    font-size: 28rpx;
    color: #6b7280;
}

.task-list {
    background: #fff;
    border-radius: 24rpx;
    padding: 32rpx;
}

.task-item {
    display: flex;
    align-items: flex-start;
    gap: 16rpx;
    padding: 20rpx 0;
    border-bottom: 2rpx solid #f3f4f6;
}

.task-item:last-child {
    border-bottom: none;
}

.task-checkbox {
    width: 48rpx;
    height: 48rpx;
    border: 4rpx solid #d1d5db;
    border-radius: 12rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
}

.task-checked {
    background: #22c55e;
    border-color: #22c55e;
    color: #fff;
}

.task-content {
    flex: 1;
}

.task-text {
    font-size: 28rpx;
    color: #1f2937;
    display: block;
    margin-bottom: 8rpx;
}

.task-done {
    color: #9ca3af;
    text-decoration: line-through;
}

.task-meta {
    display: flex;
    align-items: center;
    gap: 12rpx;
}

.task-assignee {
    width: 36rpx;
    height: 36rpx;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 20rpx;
}

.task-deadline {
    font-size: 22rpx;
    color: #6b7280;
}

.task-priority {
    font-size: 20rpx;
    padding: 4rpx 10rpx;
    border-radius: 8rpx;
}

.task-priority.high {
    background: #fee2e2;
    color: #dc2626;
}

.task-priority.medium {
    background: #fef9c3;
    color: #ca8a04;
}

.task-priority.low {
    background: #dbeafe;
    color: #2563eb;
}

.empty-tasks {
    text-align: center;
    padding: 48rpx;
}

.empty-text {
    font-size: 28rpx;
    color: #6b7280;
    display: block;
}

.empty-hint {
    font-size: 24rpx;
    color: #9ca3af;
    margin-top: 8rpx;
}

.inspiration-options {
    display: flex;
    gap: 24rpx;
    margin-bottom: 24rpx;
}

.inspiration-card {
    flex: 1;
    background: #fff;
    border-radius: 24rpx;
    padding: 32rpx;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12rpx;
}

.inspiration-icon {
    width: 96rpx;
    height: 96rpx;
    border-radius: 24rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 48rpx;
}

.inspiration-name {
    font-size: 28rpx;
    font-weight: 600;
    color: #1f2937;
}

.inspiration-hint {
    font-size: 22rpx;
    color: #9ca3af;
}

.inspirations-list {
    background: #fff;
    border-radius: 24rpx;
    padding: 32rpx;
}

.inspiration-item {
    display: flex;
    align-items: center;
    gap: 16rpx;
    padding: 16rpx 0;
    border-bottom: 2rpx solid #f3f4f6;
}

.inspiration-type {
    font-size: 32rpx;
}

.inspiration-preview {
    flex: 1;
}

.preview-text {
    font-size: 28rpx;
    color: #4b5563;
}

.inspiration-delete {
    width: 48rpx;
    height: 48rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #ef4444;
    font-size: 32rpx;
}

.summary-header {
    text-align: center;
    margin-bottom: 32rpx;
}

.summary-icon {
    font-size: 80rpx;
    display: block;
    margin-bottom: 16rpx;
}

.summary-title {
    font-size: 40rpx;
    font-weight: bold;
    color: #1f2937;
    display: block;
}

.summary-stats {
    font-size: 26rpx;
    color: #6b7280;
    margin-top: 8rpx;
}

.summary-card {
    background: #fff;
    border-radius: 24rpx;
    padding: 32rpx;
    margin-bottom: 32rpx;
}

.summary-section {
    margin-bottom: 32rpx;
}

.summary-section:last-child {
    margin-bottom: 0;
}

.section-header {
    display: flex;
    align-items: center;
    gap: 12rpx;
    margin-bottom: 16rpx;
}

.section-icon {
    font-size: 32rpx;
}

.section-title {
    font-size: 28rpx;
    font-weight: 600;
    color: #374151;
}

.summary-topics {
    display: flex;
    flex-wrap: wrap;
    gap: 12rpx;
}

.summary-topic {
    padding: 8rpx 16rpx;
    background: #f3f4f6;
    border-radius: 16rpx;
    font-size: 24rpx;
    color: #4b5563;
}

.summary-decisions {
    display: flex;
    flex-direction: column;
    gap: 12rpx;
}

.summary-decision {
    display: flex;
    align-items: flex-start;
    gap: 12rpx;
    padding: 16rpx;
    background: #f9fafb;
    border-radius: 12rpx;
}

.decision-badge {
    width: 36rpx;
    height: 36rpx;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 22rpx;
    font-weight: 600;
    flex-shrink: 0;
}

.decision-info {
    flex: 1;
}

.decision-tags {
    display: flex;
    gap: 8rpx;
    margin-top: 8rpx;
}

.tag {
    padding: 4rpx 12rpx;
    border-radius: 8rpx;
    font-size: 20rpx;
    color: #fff;
}

.tag-gray {
    background: #e5e7eb;
    color: #6b7280;
}

.tag-priority-high {
    background: #fee2e2;
    color: #dc2626;
}

.tag-priority-medium {
    background: #fef9c3;
    color: #ca8a04;
}

.tag-priority-low {
    background: #dbeafe;
    color: #2563eb;
}

.summary-inspirations {
    display: flex;
    gap: 12rpx;
    flex-wrap: wrap;
}

.summary-inspiration {
    padding: 8rpx 16rpx;
    background: #fef3c7;
    border-radius: 12rpx;
    font-size: 24rpx;
    color: #92400e;
}

.summary-actions {
    display: flex;
    gap: 24rpx;
}

.action-btn {
    flex: 1;
    padding: 28rpx;
    border-radius: 16rpx;
    text-align: center;
}

.action-btn text {
    font-size: 30rpx;
    font-weight: 600;
}

.action-btn.secondary {
    background: #f3f4f6;
    color: #6b7280;
}

.action-btn.primary {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
}
</style>
