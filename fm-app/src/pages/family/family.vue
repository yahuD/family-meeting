<template>
    <view class="container">
        <view class="content-area">
            <view class="family-card mx-4 mt-4 p-5 rounded-2xl">
                <view class="flex items-center gap-4">
                    <view class="w-32 h-32 bg-white-20 rounded-full flex items-center justify-center">
                        <text class="text-3xl">🏠</text>
                    </view>
                    <view class="flex-1">
                        <text class="text-xl font-bold block">张明一家</text>
                        <text class="text-sm opacity-80 mt-2 block">成立于 2019年6月</text>
                        <text class="text-xs opacity-70 mt-1 block">已举办 12 次家庭会议</text>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-purple-500">👨‍👩‍👧‍👦</text>家庭成员
                    </text>
                    <view @click="goToAddMember">
                        <text class="text-xs text-purple-600">+ 添加成员</text>
                    </view>
                </view>
                <view class="space-y-3">
                    <view 
                        v-for="member in familyMembers" 
                        :key="member.id"
                        class="flex items-center gap-3 p-3 bg-gray-50 rounded-xl"
                        @click="goToMemberDetail(member.id)"
                    >
                        <view 
                            class="w-24 h-24 rounded-full flex items-center justify-center text-white font-bold"
                            :style="{ background: member.color }"
                        >
                            {{ member.avatarText || member.name.charAt(0) }}
                        </view>
                        <view class="flex-1">
                            <text class="font-medium text-gray-800 block">
                                {{ member.name }}
                                <text v-if="member.age !== null && member.age !== undefined" class="text-xs bg-purple-100 text-purple-600 px-2 py-1 rounded ml-2">
                                    {{ getAgeText(member.age) }}岁
                                </text>
                            </text>
                            <text class="text-xs text-gray-400">
                                {{ getBirthdayText(member.birthday) }} · {{ member.zodiac }}
                            </text>
                            <view v-if="member.interests && member.interests.length > 0" class="flex gap-1 mt-2">
                                <text 
                                    v-for="interest in member.interests" 
                                    :key="interest.id"
                                    class="text-xs px-2 py-1 rounded"
                                    :class="getInterestClass(interest)"
                                >
                                    {{ interest.icon }}
                                </text>
                            </view>
                        </view>
                        <text class="text-gray-300">›</text>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-pink-500">💝</text>家庭价值观
                    </text>
                    <view @click="showEditValuesPopup">
                        <text class="text-gray-400 text-sm">✏️</text>
                    </view>
                </view>
                <view class="bg-gradient-to-r from-pink-50 to-purple-50 p-4 rounded-xl">
                    <view class="flex items-center gap-2 mb-2">
                        <text class="text-pink-300">❝</text>
                        <text class="font-medium text-gray-800">{{ familyValues || '还未设置家庭价值观' }}</text>
                    </view>
                    <text class="text-xs text-gray-500">{{ familyValues ? '这是我们家庭的核心理念，每位成员都应该遵循' : '点击右上角编辑按钮添加家庭价值观' }}</text>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-yellow-500">⭐</text>成长里程碑
                    </text>
                    <text class="text-xs text-purple-600">+ 添加记录</text>
                </view>
                <view class="relative pl-4 border-l-4 border-purple-200 space-y-4">
                    <view class="relative">
                        <view class="absolute -left-[36rpx] w-4 h-4 bg-yellow-400 rounded-full border-4 border-white"></view>
                        <text class="text-xs text-gray-400">2024年12月</text>
                        <text class="text-sm text-gray-700 mt-1 block">小明通过钢琴三级考试</text>
                    </view>
                    <view class="relative">
                        <view class="absolute -left-[36rpx] w-4 h-4 bg-purple-400 rounded-full border-4 border-white"></view>
                        <text class="text-xs text-gray-400">2024年10月</text>
                        <text class="text-sm text-gray-700 mt-1 block">小宝开始上幼儿园</text>
                    </view>
                    <view class="relative">
                        <view class="absolute -left-[36rpx] w-4 h-4 bg-green-400 rounded-full border-4 border-white"></view>
                        <text class="text-xs text-gray-400">2024年8月</text>
                        <text class="text-sm text-gray-700 mt-1 block">全家完成西藏旅行</text>
                    </view>
                    <view class="relative">
                        <view class="absolute -left-[36rpx] w-4 h-4 bg-blue-400 rounded-full border-4 border-white"></view>
                        <text class="text-xs text-gray-400">2024年6月</text>
                        <text class="text-sm text-gray-700 mt-1 block">小明获得三好学生称号</text>
                    </view>
                </view>
            </view>
        </view>
    </view>

    <view v-if="showValuesPopup" class="popup-mask" @click="hideEditValuesPopup">
        <view class="popup-content" @click.stop>
            <view class="popup-header">
                <text class="popup-title">编辑家庭价值观</text>
                <text class="popup-close" @click="hideEditValuesPopup">✕</text>
            </view>
            <view class="popup-body">
                <view class="form-item">
                    <text class="form-label">💝 家庭价值观</text>
                    <text class="form-hint">这是您家庭的核心理念</text>
                    <view class="textarea-wrapper">
                        <textarea 
                            class="native-textarea"
                            placeholder="例如：相互尊重、坦诚沟通、共同成长"
                            placeholderClass="placeholder"
                            v-model="editValues"
                            :maxlength="200"
                        ></textarea>
                    </view>
                </view>
                <view class="values-tips">
                    <text class="tips-title">💡 快速添加：</text>
                    <view class="tips-list">
                        <text class="tip-item" @click="addValue('相互尊重')">相互尊重</text>
                        <text class="tip-item" @click="addValue('坦诚沟通')">坦诚沟通</text>
                        <text class="tip-item" @click="addValue('共同成长')">共同成长</text>
                        <text class="tip-item" @click="addValue('爱与责任')">爱与责任</text>
                        <text class="tip-item" @click="addValue('民主协商')">民主协商</text>
                        <text class="tip-item" @click="addValue('勤俭持家')">勤俭持家</text>
                    </view>
                </view>
            </view>
            <view class="popup-footer">
                <button class="btn-cancel" @click="hideEditValuesPopup">
                    <text class="btn-text-cancel">取消</text>
                </button>
                <button class="btn-save" @click="saveFamilyValues">
                    <text class="btn-text-save">保存</text>
                </button>
            </view>
        </view>
    </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { api } from '@/api/index.js'

const familyMembers = ref([])
const loading = ref(true)
const familyValues = ref('相互尊重、坦诚沟通、共同成长')
const showValuesPopup = ref(false)
const editValues = ref('')

function goToAddMember() {
    uni.navigateTo({
        url: '/pages/add-member/add-member'
    })
}

function goToMemberDetail(memberId) {
    uni.navigateTo({
        url: `/pages/member-detail/member-detail?id=${memberId}`
    })
}

function showEditValuesPopup() {
    editValues.value = familyValues.value
    showValuesPopup.value = true
}

function hideEditValuesPopup() {
    showValuesPopup.value = false
}

function addValue(value) {
    if (editValues.value) {
        editValues.value += '、' + value
    } else {
        editValues.value = value
    }
}

function saveFamilyValues() {
    familyValues.value = editValues.value
    showValuesPopup.value = false
    uni.showToast({ title: '保存成功', icon: 'success' })
}

function getBirthdayText(birthday) {
    if (!birthday) return ''
    const [year, month] = birthday.split('-')
    return `${year}年${month}月`
}

function getAgeText(age) {
    if (age === null || age === undefined) return ''
    return `${age}岁`
}

function getInterestClass(interest) {
    return interest.color || 'bg-gray-100 text-gray-600'
}

async function loadFamilyMembers() {
    loading.value = true
    try {
        const res = await api.getFamilyMembers()
        if (res.code === 200) {
            familyMembers.value = res.data
        }
    } catch (error) {
        console.error('获取家庭成员失败:', error)
    } finally {
        loading.value = false
    }
}

onMounted(() => {
    loadFamilyMembers()
})
</script>

<style lang="scss" scoped>
.container {
    min-height: 100vh;
    background: #f5f7fa;
}

.content-area {
    padding-bottom: 120rpx;
}

.family-card {
    background: linear-gradient(135deg, #667eea 0%, #ec4899 100%);
    color: #fff;
}

.popup-mask {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0,0,0,0.5);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 1000;
}

.popup-content {
    width: 90%;
    max-width: 600rpx;
    background: #fff;
    border-radius: 24rpx;
    overflow: hidden;
}

.popup-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 32rpx;
    border-bottom: 1rpx solid #f3f4f6;
}

.popup-title {
    font-size: 32rpx;
    font-weight: 600;
    color: #1f2937;
}

.popup-close {
    font-size: 32rpx;
    color: #9ca3af;
    padding: 8rpx;
}

.popup-body {
    padding: 32rpx;
    max-height: 600rpx;
    overflow-y: auto;
}

.popup-footer {
    display: flex;
    gap: 24rpx;
    padding: 24rpx 32rpx;
    border-top: 1rpx solid #f3f4f6;
}

.btn-cancel {
    flex: 1;
    height: 88rpx;
    background: #f3f4f6;
    border-radius: 44rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;
}

.btn-save {
    flex: 1;
    height: 88rpx;
    background: linear-gradient(135deg, #ec4899 0%, #8b5cf6 100%);
    border-radius: 44rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;
}

.btn-text-cancel {
    font-size: 28rpx;
    color: #6b7280;
}

.btn-text-save {
    font-size: 28rpx;
    color: #fff;
    font-weight: 500;
}

.form-item {
    margin-bottom: 24rpx;
}

.form-label {
    display: block;
    font-size: 28rpx;
    font-weight: 500;
    color: #374151;
    margin-bottom: 12rpx;
}

.form-hint {
    display: block;
    font-size: 24rpx;
    color: #9ca3af;
    margin-bottom: 16rpx;
}

.textarea-wrapper {
    background: #f9fafb;
    border: 2rpx solid #e5e7eb;
    border-radius: 16rpx;
    padding: 24rpx;
    transition: border-color 0.2s;
}

.textarea-wrapper:focus-within {
    border-color: #8b5cf6;
}

.native-textarea {
    width: 100%;
    height: 180rpx;
    font-size: 28rpx;
    color: #1f2937;
    line-height: 1.5;
}

.placeholder {
    color: #9ca3af;
}

.values-tips {
    margin-top: 24rpx;
    padding: 20rpx;
    background: linear-gradient(135deg, #fdf4ff 0%, #faf5ff 100%);
    border-radius: 16rpx;
}

.tips-title {
    display: block;
    font-size: 24rpx;
    font-weight: 500;
    color: #8b5cf6;
    margin-bottom: 16rpx;
}

.tips-list {
    display: flex;
    flex-wrap: wrap;
    gap: 12rpx;
}

.tip-item {
    padding: 10rpx 20rpx;
    background: #fff;
    border-radius: 28rpx;
    font-size: 22rpx;
    color: #8b5cf6;
    border: 2rpx solid #ede9fe;
}
</style>
