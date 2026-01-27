<template>
    <view class="container">
        <view class="content-area">
            <view class="header-nav" @click="goBack">
                <text class="back-icon">←</text>
                <text class="back-text">返回</text>
            </view>
            
            <view class="meeting-header mx-4 mt-4 p-5 rounded-2xl">
                <view class="flex items-center justify-between mb-3">
                    <view class="flex items-center gap-2">
                        <text class="tag tag-primary">{{ meetingInfo.category }}</text>
                        <view v-if="isUrgent" class="urgent-badge">
                            <text>🔥 紧急</text>
                        </view>
                    </view>
                    <view class="header-actions" @click="showMoreActions = true">
                        <text class="action-icon">⋮</text>
                    </view>
                </view>
                <text class="text-lg font-bold block">{{ meetingInfo.title }}</text>
                <view class="flex items-center gap-4 mt-3 text-sm text-white/80">
                    <text>
                        <text class="mr-1">📅</text>
                        {{ meetingInfo.sessionText }}
                    </text>
                    <text>
                        <text class="mr-1">⏱</text>
                        {{ meetingInfo.duration }}
                    </text>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-4">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-purple-500">👥</text>
                        参会人员 ({{ participants.length }})
                    </text>
                    <view class="add-member-btn" @click="showAddMemberDialog = true">
                        <text class="text-sm">+ 添加</text>
                    </view>
                </view>
                <scroll-view scroll-x class="members-scroll">
                    <view class="members-row">
                        <view 
                            v-for="member in participants" 
                            :key="member.id"
                            class="member-item"
                        >
                            <view 
                                class="member-avatar-lg"
                                :style="{ background: member.color }"
                            >
                                <text>{{ member.name.charAt(0) }}</text>
                            </view>
                            <text class="member-name">{{ member.name }}</text>
                            <view v-if="member.isOwner" class="owner-badge">
                                <text>主持人</text>
                            </view>
                        </view>
                    </view>
                </scroll-view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-4">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-green-500">📋</text>
                        会议决议
                    </text>
                    <view class="stats-badge">
                        <text class="text-xs text-gray-500">
                            {{ completedCount }}/{{ decisions.length }} 完成
                        </text>
                    </view>
                </view>
                
                <view class="decisions-tabs">
                    <view 
                        class="tab-item"
                        :class="{ 'tab-active': activeDecisionTab === 'all' }"
                        @click="activeDecisionTab = 'all'"
                    >
                        <text>全部</text>
                    </view>
                    <view 
                        class="tab-item"
                        :class="{ 'tab-active': activeDecisionTab === 'pending' }"
                        @click="activeDecisionTab = 'pending'"
                    >
                        <text>待完成</text>
                    </view>
                    <view 
                        class="tab-item"
                        :class="{ 'tab-active': activeDecisionTab === 'completed' }"
                        @click="activeDecisionTab = 'completed'"
                    >
                        <text>已完成</text>
                    </view>
                </view>
                
                <view class="space-y-3 mt-4">
                    <view 
                        v-for="(decision, index) in filteredDecisions" 
                        :key="index"
                        class="decision-card"
                        :class="{ 'decision-completed': decision.completed }"
                        @click="toggleDecision(decision)"
                    >
                        <view class="decision-checkbox" :class="{ 'checkbox-checked': decision.completed }">
                            <text v-if="decision.completed" class="check-icon">✓</text>
                        </view>
                        <view class="decision-content flex-1">
                            <text class="decision-text" :class="{ 'text-completed': decision.completed }">
                                {{ decision.content }}
                            </text>
                            <view class="decision-meta">
                                <view 
                                    class="meta-avatar"
                                    :style="{ background: decision.assignee.color }"
                                >
                                    <text>{{ decision.assignee.name.charAt(0) }}</text>
                                </view>
                                <text class="meta-name">{{ decision.assignee.name }}</text>
                                <text class="meta-deadline" :class="{ 'deadline-overdue': isOverdue(decision.deadline) }">
                                    <text class="mr-1">📅</text>
                                    {{ formatDeadline(decision.deadline) }}
                                </text>
                            </view>
                        </view>
                        <view class="decision-priority" :class="'priority-' + decision.priority">
                            <text>{{ getPriorityLabel(decision.priority) }}</text>
                        </view>
                    </view>
                </view>
                
                <view v-if="filteredDecisions.length === 0" class="empty-state">
                    <text class="empty-icon">📭</text>
                    <text class="empty-text">暂无决议</text>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-blue-500">💬</text>
                        会议纪要
                    </text>
                    <view class="edit-btn" @click="showEditSummaryDialog = true">
                        <text class="text-sm text-purple-500">编辑</text>
                    </view>
                </view>
                <view class="summary-content p-4 bg-gray-50 rounded-xl">
                    <text class="text-sm text-gray-700 leading-relaxed block">
                        {{ summary }}
                    </text>
                </view>
            </view>
            
            <view class="card mt-4 mb-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-pink-500">📝</text>
                        会议照片 ({{ photos.length }})
                    </text>
                    <view class="add-photo-btn" @click="addPhoto">
                        <text class="text-sm">+ 添加</text>
                    </view>
                </view>
                <view v-if="photos.length > 0" class="grid grid-cols-3 gap-2">
                    <view 
                        v-for="(photo, index) in photos" 
                        :key="index"
                        class="photo-item aspect-square rounded-xl overflow-hidden"
                        @click="previewPhoto(photo)"
                    >
                        <image 
                            :src="photo.url" 
                            mode="aspectFill"
                            class="photo-image"
                        />
                        <view class="photo-delete" @click.stop="deletePhoto(index)">
                            <text>×</text>
                        </view>
                    </view>
                </view>
                <view v-else class="empty-photos p-8 rounded-xl flex flex-col items-center justify-center">
                    <text class="text-3xl mb-2">📷</text>
                    <text class="text-sm text-gray-400">暂无照片</text>
                    <view class="add-photo-inline mt-3" @click="addPhoto">
                        <text class="text-purple-500 text-sm">+ 添加会议照片</text>
                    </view>
                </view>
            </view>
            
            <view class="bottom-actions">
                <view class="action-btn secondary" @click="shareMeeting">
                    <text class="btn-icon">📤</text>
                    <text class="btn-text">分享</text>
                </view>
                <view class="action-btn primary" @click="editMeeting">
                    <text class="btn-icon">✏️</text>
                    <text class="btn-text">编辑会议</text>
                </view>
            </view>
        </view>
        
        <view v-if="showAddMemberDialog" class="dialog-overlay" @click="showAddMemberDialog = false">
            <view class="dialog-content" @click.stop>
                <view class="dialog-header">
                    <text class="dialog-title">添加参会人员</text>
                    <view class="dialog-close" @click="showAddMemberDialog = false">
                        <text>×</text>
                    </view>
                </view>
                <scroll-view scroll-y class="dialog-body">
                    <view 
                        v-for="member in allMembers" 
                        :key="member.id"
                        class="member-option"
                        :class="{ 'member-disabled': isParticipant(member.id) }"
                        @click="addParticipant(member)"
                    >
                        <view class="member-avatar" :style="{ background: member.color }">
                            <text>{{ member.name.charAt(0) }}</text>
                        </view>
                        <view class="member-info">
                            <text class="member-name">{{ member.name }}</text>
                            <text class="member-role">{{ member.role }}</text>
                        </view>
                        <text v-if="isParticipant(member.id)" class="check-badge">✓</text>
                    </view>
                </scroll-view>
            </view>
        </view>
        
        <view v-if="showEditSummaryDialog" class="dialog-overlay" @click="showEditSummaryDialog = false">
            <view class="dialog-content dialog-large" @click.stop>
                <view class="dialog-header">
                    <text class="dialog-title">编辑会议纪要</text>
                    <view class="dialog-close" @click="showEditSummaryDialog = false">
                        <text>×</text>
                    </view>
                </view>
                <view class="dialog-body">
                    <textarea 
                        class="summary-input"
                        v-model="editSummaryText"
                        placeholder="输入会议纪要内容..."
                        maxlength="500"
                    />
                    <view class="dialog-actions">
                        <view class="action-btn secondary" @click="showEditSummaryDialog = false">
                            <text>取消</text>
                        </view>
                        <view class="action-btn primary" @click="saveSummary">
                            <text>保存</text>
                        </view>
                    </view>
                </view>
            </view>
        </view>
    </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

interface Member {
    id: number
    name: string
    color: string
    role: string
    isOwner?: boolean
}

interface Decision {
    id: number
    content: string
    assignee: Member
    deadline: string
    completed: boolean
    priority: 'high' | 'medium' | 'low'
}

interface Photo {
    id: number
    url: string
    uploadTime: string
}

interface MeetingInfo {
    id: number
    title: string
    category: string
    sessionText: string
    duration: string
    createdAt: string
}

const showAddMemberDialog = ref(false)
const showEditSummaryDialog = ref(false)
const showMoreActions = ref(false)
const activeDecisionTab = ref('all')
const editSummaryText = ref('')

const meetingInfo = ref<MeetingInfo>({
    id: 1,
    title: '关于如何培养良好学习习惯的讨论',
    category: '学习习惯',
    sessionText: '第12次 · 1月18日 周六 20:00',
    duration: '45分钟',
    createdAt: '2025-01-18'
})

const allMembers = ref<Member[]>([
    { id: 1, name: '张爸爸', color: '#8b5cf6', role: '爸爸', isOwner: true },
    { id: 2, name: '张妈妈', color: '#10b981', role: '妈妈' },
    { id: 3, name: '张小明', color: '#3b82f6', role: '儿子' },
    { id: 4, name: '张小宝', color: '#f59e0b', role: '女儿' },
    { id: 5, name: '奶奶', color: '#ec4899', role: '奶奶' }
])

const participants = ref<Member[]>([
    { id: 1, name: '张爸爸', color: '#8b5cf6', role: '爸爸', isOwner: true },
    { id: 2, name: '张妈妈', color: '#10b981', role: '妈妈' },
    { id: 3, name: '张小明', color: '#3b82f6', role: '儿子' },
    { id: 4, name: '张小宝', color: '#f59e0b', role: '女儿' }
])

const decisions = ref<Decision[]>([
    {
        id: 1,
        content: '每天完成作业后检查一遍',
        assignee: { id: 3, name: '张小明', color: '#3b82f6', role: '儿子' },
        deadline: '2025-01-25',
        completed: true,
        priority: 'high'
    },
    {
        id: 2,
        content: '周末增加1小时阅读时间',
        assignee: { id: 3, name: '张小明', color: '#3b82f6', role: '儿子' },
        deadline: '持续进行',
        completed: true,
        priority: 'medium'
    },
    {
        id: 3,
        content: '电子产品使用不超过1小时/天',
        assignee: { id: 1, name: '张爸爸', color: '#8b5cf6', role: '爸爸' },
        deadline: '持续进行',
        completed: true,
        priority: 'high'
    },
    {
        id: 4,
        content: '书包每天整理好再睡觉',
        assignee: { id: 4, name: '张小宝', color: '#f59e0b', role: '女儿' },
        deadline: '2025-01-20',
        completed: false,
        priority: 'medium'
    },
    {
        id: 5,
        content: '每周日晚上召开15分钟家庭读书会',
        assignee: { id: 1, name: '张爸爸', color: '#8b5cf6', role: '爸爸' },
        deadline: '2025-01-26',
        completed: false,
        priority: 'low'
    }
])

const photos = ref<Photo[]>([
    { id: 1, url: '', uploadTime: '2025-01-18' },
    { id: 2, url: '', uploadTime: '2025-01-18' },
    { id: 3, url: '', uploadTime: '2025-01-18' }
])

const summary = ref(
    `本次家庭会议围绕孩子们的学习习惯培养展开讨论。大家都认同良好的学习习惯对未来的重要性。经过讨论，确定了以下几项具体措施：每天放学后先完成作业、作业完成后自我检查、睡前整理书包、周末增加阅读时间等。大人们也承诺以身作则，减少在孩子面前使用手机的频率。`
)

const isUrgent = computed(() => {
    const pendingDecisions = decisions.value.filter(d => !d.completed)
    return pendingDecisions.some(d => d.priority === 'high' && isOverdue(d.deadline))
})

const completedCount = computed(() => decisions.value.filter(d => d.completed).length)

const filteredDecisions = computed(() => {
    switch (activeDecisionTab.value) {
        case 'pending':
            return decisions.value.filter(d => !d.completed)
        case 'completed':
            return decisions.value.filter(d => d.completed)
        default:
            return decisions.value
    }
})

function goBack() {
    uni.navigateBack()
}

function isParticipant(memberId: number): boolean {
    return participants.value.some(p => p.id === memberId)
}

function addParticipant(member: Member) {
    if (isParticipant(member.id)) return
    
    const exists = allMembers.value.find(m => m.id === member.id)
    if (exists && !isParticipant(member.id)) {
        participants.value.push({ ...exists, isOwner: false })
    }
}

function toggleDecision(decision: Decision) {
    decision.completed = !decision.completed
}

function isOverdue(deadline: string): boolean {
    if (deadline === '持续进行') return false
    const deadlineDate = new Date(deadline)
    const today = new Date()
    return deadlineDate < today
}

function formatDeadline(deadline: string): string {
    if (deadline === '持续进行') return deadline
    
    const date = new Date(deadline)
    const month = date.getMonth() + 1
    const day = date.getDate()
    
    const today = new Date()
    const todayMonth = today.getMonth() + 1
    const todayDay = today.getDate()
    
    if (month === todayMonth && day === todayDay) {
        return '今天'
    }
    
    const tomorrow = new Date(today)
    tomorrow.setDate(tomorrow.getDate() + 1)
    if (month === tomorrow.getMonth() + 1 && day === tomorrow.getDate()) {
        return '明天'
    }
    
    return `${month}月${day}日前`
}

function getPriorityLabel(priority: string): string {
    const labels: Record<string, string> = {
        high: '重要',
        medium: '普通',
        low: '低'
    }
    return labels[priority] || ''
}

function addPhoto() {
    uni.chooseImage({
        count: 1,
        success: (res) => {
            photos.value.push({
                id: Date.now(),
                url: res.tempFilePaths[0],
                uploadTime: new Date().toISOString().split('T')[0]
            })
        }
    })
}

function previewPhoto(photo: Photo) {
    uni.previewImage({
        urls: photos.value.map(p => p.url),
        current: photo.id
    })
}

function deletePhoto(index: number) {
    uni.showModal({
        title: '确认删除',
        content: '确定要删除这张照片吗？',
        success: (res) => {
            if (res.confirm) {
                photos.value.splice(index, 1)
            }
        }
    })
}

function saveSummary() {
    summary.value = editSummaryText.value
    showEditSummaryDialog.value = false
}

function shareMeeting() {
    uni.showShareMenu({
        withShareTicket: true
    })
}

function editMeeting() {
    uni.navigateTo({
        url: '/pages/record-meeting/record-meeting?id=' + meetingInfo.value.id
    })
}

onMounted(() => {
    const pages = getCurrentPages()
    if (pages.length > 1) {
    }
})
</script>

<style lang="scss" scoped>
.container {
    min-height: 100vh;
    background: #f5f7fa;
}

.content-area {
    padding-bottom: 140rpx;
}

.header-nav {
    display: flex;
    align-items: center;
    padding: 20rpx 32rpx;
    background: #fff;
    
    .back-icon {
        font-size: 32rpx;
        margin-right: 8rpx;
    }
    
    .back-text {
        font-size: 28rpx;
        color: #666;
    }
}

.meeting-header {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
}

.urgent-badge {
    background: rgba(255, 255, 255, 0.2);
    padding: 4rpx 12rpx;
    border-radius: 20rpx;
    font-size: 20rpx;
}

.header-actions {
    padding: 10rpx;
    
    .action-icon {
        font-size: 32rpx;
        color: rgba(255, 255, 255, 0.8);
    }
}

.card {
    background: #fff;
    border-radius: 24rpx;
    padding: 32rpx;
    margin-left: 32rpx;
    margin-right: 32rpx;
    box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}

.members-scroll {
    width: 100%;
    
    .members-row {
        display: flex;
        gap: 24rpx;
        padding: 10rpx 0;
    }
    
    .member-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        position: relative;
        min-width: 120rpx;
    }
    
    .member-avatar-lg {
        width: 100rpx;
        height: 100rpx;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        font-size: 36rpx;
        font-weight: 600;
        border: 4rpx solid #fff;
        box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
    }
    
    .member-name {
        font-size: 24rpx;
        color: #333;
        margin-top: 8rpx;
    }
    
    .owner-badge {
        position: absolute;
        top: -8rpx;
        right: 8rpx;
        background: #f59e0b;
        color: #fff;
        font-size: 16rpx;
        padding: 2rpx 8rpx;
        border-radius: 10rpx;
    }
}

.add-member-btn {
    color: #667eea;
    padding: 8rpx 16rpx;
}

.stats-badge {
    background: #f3f4f6;
    padding: 8rpx 16rpx;
    border-radius: 16rpx;
}

.decisions-tabs {
    display: flex;
    gap: 16rpx;
    border-bottom: 2rpx solid #f3f4f6;
    padding-bottom: 16rpx;
    
    .tab-item {
        padding: 12rpx 24rpx;
        border-radius: 20rpx;
        font-size: 26rpx;
        color: #666;
        transition: all 0.3s;
        
        &.tab-active {
            background: #667eea;
            color: #fff;
        }
    }
}

.decision-card {
    display: flex;
    align-items: flex-start;
    gap: 20rpx;
    padding: 24rpx;
    background: #f9fafb;
    border-radius: 20rpx;
    transition: all 0.3s;
    
    &.decision-completed {
        background: #f0fdf4;
    }
    
    .decision-checkbox {
        width: 48rpx;
        height: 48rpx;
        border-radius: 50%;
        border: 4rpx solid #d1d5db;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
        transition: all 0.3s;
        
        &.checkbox-checked {
            background: #10b981;
            border-color: #10b981;
        }
        
        .check-icon {
            color: #fff;
            font-size: 28rpx;
            font-weight: 600;
        }
    }
    
    .decision-content {
        flex: 1;
        
        .decision-text {
            font-size: 28rpx;
            color: #1f2937;
            line-height: 1.6;
            
            &.text-completed {
                color: #9ca3af;
                text-decoration: line-through;
            }
        }
        
        .decision-meta {
            display: flex;
            align-items: center;
            gap: 16rpx;
            margin-top: 12rpx;
            
            .meta-avatar {
                width: 32rpx;
                height: 32rpx;
                border-radius: 50%;
                display: flex;
                align-items: center;
                justify-content: center;
                color: #fff;
                font-size: 20rpx;
            }
            
            .meta-name {
                font-size: 24rpx;
                color: #4b5563;
            }
            
            .meta-deadline {
                font-size: 22rpx;
                color: #6b7280;
                display: flex;
                align-items: center;
                
                &.deadline-overdue {
                    color: #ef4444;
                }
            }
        }
    }
    
    .decision-priority {
        font-size: 20rpx;
        padding: 4rpx 12rpx;
        border-radius: 8rpx;
        flex-shrink: 0;
        
        &.priority-high {
            background: #fee2e2;
            color: #dc2626;
        }
        
        &.priority-medium {
            background: #fef3c7;
            color: #d97706;
        }
        
        &.priority-low {
            background: #e0e7ff;
            color: #4f46e5;
        }
    }
}

.empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 60rpx 0;
    
    .empty-icon {
        font-size: 64rpx;
        margin-bottom: 16rpx;
    }
    
    .empty-text {
        font-size: 28rpx;
        color: #9ca3af;
    }
}

.edit-btn {
    padding: 8rpx 16rpx;
}

.summary-content {
    background: #f9fafb;
}

.photo-item {
    position: relative;
    background: #f3f4f6;
    
    .photo-image {
        width: 100%;
        height: 100%;
    }
    
    .photo-delete {
        position: absolute;
        top: 8rpx;
        right: 8rpx;
        width: 40rpx;
        height: 40rpx;
        background: rgba(0, 0, 0, 0.5);
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        font-size: 28rpx;
    }
}

.empty-photos {
    background: #f9fafb;
    
    .add-photo-inline {
        padding: 12rpx 24rpx;
        background: #f3e8ff;
        border-radius: 16rpx;
    }
}

.bottom-actions {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    display: flex;
    gap: 24rpx;
    padding: 24rpx 32rpx;
    padding-bottom: calc(24rpx + env(safe-area-inset-bottom));
    background: #fff;
    box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.08);
    
    .action-btn {
        flex: 1;
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 8rpx;
        height: 88rpx;
        border-radius: 44rpx;
        font-size: 30rpx;
        font-weight: 600;
        
        &.secondary {
            background: #f3f4f6;
            color: #6b7280;
        }
        
        &.primary {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: #fff;
        }
        
        .btn-icon {
            font-size: 32rpx;
        }
    }
}

.dialog-overlay {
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

.dialog-content {
    width: 90%;
    max-width: 600rpx;
    background: #fff;
    border-radius: 24rpx;
    overflow: hidden;
    
    &.dialog-large {
        max-width: 680rpx;
    }
    
    .dialog-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 32rpx;
        border-bottom: 2rpx solid #f3f4f6;
        
        .dialog-title {
            font-size: 32rpx;
            font-weight: 600;
            color: #1f2937;
        }
        
        .dialog-close {
            width: 56rpx;
            height: 56rpx;
            border-radius: 50%;
            background: #f3f4f6;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 36rpx;
            color: #6b7280;
        }
    }
    
    .dialog-body {
        padding: 32rpx;
        max-height: 60vh;
        
        .member-option {
            display: flex;
            align-items: center;
            gap: 20rpx;
            padding: 20rpx;
            border-radius: 16rpx;
            transition: background 0.3s;
            
            &:active {
                background: #f9fafb;
            }
            
            &.member-disabled {
                opacity: 0.5;
            }
            
            .member-avatar {
                width: 80rpx;
                height: 80rpx;
                border-radius: 50%;
                display: flex;
                align-items: center;
                justify-content: center;
                color: #fff;
                font-size: 32rpx;
                font-weight: 600;
            }
            
            .member-info {
                flex: 1;
                
                .member-name {
                    font-size: 30rpx;
                    font-weight: 500;
                    color: #1f2937;
                }
                
                .member-role {
                    font-size: 24rpx;
                    color: #6b7280;
                }
            }
            
            .check-badge {
                font-size: 32rpx;
                color: #10b981;
                font-weight: 600;
            }
        }
        
        .summary-input {
            width: 100%;
            height: 300rpx;
            padding: 24rpx;
            border: 2rpx solid #e5e7eb;
            border-radius: 16rpx;
            font-size: 28rpx;
            line-height: 1.6;
        }
        
        .dialog-actions {
            display: flex;
            gap: 16rpx;
            margin-top: 24rpx;
            
            .action-btn {
                flex: 1;
                height: 80rpx;
                border-radius: 40rpx;
                display: flex;
                align-items: center;
                justify-content: center;
                font-size: 28rpx;
                font-weight: 600;
                
                &.secondary {
                    background: #f3f4f6;
                    color: #6b7280;
                }
                
                &.primary {
                    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                    color: #fff;
                }
            }
        }
    }
}

.aspect-square {
    aspect-ratio: 1;
}

.flex {
    display: flex;
}

.flex-1 {
    flex: 1;
}

.items-center {
    align-items: center;
}

.justify-between {
    justify-content: space-between;
}

.gap-2 {
    gap: 16rpx;
}

.gap-3 {
    gap: 24rpx;
}

.gap-4 {
    gap: 32rpx;
}

.gap-8 {
    gap: 64rpx;
}

.mr-1 {
    margin-right: 8rpx;
}

.mr-2 {
    margin-right: 16rpx;
}

.mt-2 {
    margin-top: 16rpx;
}

.mt-3 {
    margin-top: 24rpx;
}

.mt-4 {
    margin-top: 32rpx;
}

.mb-2 {
    margin-bottom: 16rpx;
}

.mb-3 {
    margin-bottom: 24rpx;
}

.mb-4 {
    margin-bottom: 32rpx;
}

.mx-4 {
    margin-left: 32rpx;
    margin-right: 32rpx;
}

.p-3 {
    padding: 24rpx;
}

.p-4 {
    padding: 32rpx;
}

.p-5 {
    padding: 40rpx;
}

.text-xs {
    font-size: 22rpx;
}

.text-sm {
    font-size: 26rpx;
}

.text-lg {
    font-size: 34rpx;
}

.font-bold {
    font-weight: 700;
}

.font-semibold {
    font-weight: 600;
}

.block {
    display: block;
}

.text-white\/80 {
    color: rgba(255, 255, 255, 0.8);
}

.text-gray-400 {
    color: #9ca3af;
}

.text-gray-500 {
    color: #6b7280;
}

.text-gray-700 {
    color: #374151;
}

.text-gray-800 {
    color: #1f2937;
}

.text-purple-500 {
    color: #8b5cf6;
}

.rounded-xl {
    border-radius: 16rpx;
}

.rounded-2xl {
    border-radius: 24rpx;
}

.space-y-3 {
    > view:not(:first-child) {
        margin-top: 24rpx;
    }
}

.grid {
    display: grid;
}

.grid-cols-3 {
    grid-template-columns: repeat(3, 1fr);
}

.overflow-hidden {
    overflow: hidden;
}
</style>
