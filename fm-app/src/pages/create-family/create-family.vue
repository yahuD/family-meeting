<template>
    <view class="container">
        <view class="content-area">
            <view class="header">
                <text class="header-title">创建家庭</text>
                <text class="header-subtitle">让我们开始建立您的家庭空间</text>
            </view>

            <view class="privacy-notice">
                <text class="privacy-icon">🔒</text>
                <text class="privacy-text">根据《个人信息保护法》，我们将严格保护您的隐私信息安全</text>
            </view>

            <view class="steps">
                <view class="step" :class="{ 'step-active': currentStep >= 1, 'step-completed': currentStep > 1 }">
                    <view class="step-number">1</view>
                    <text class="step-label">创建家庭</text>
                </view>
                <view class="step-line" :class="{ 'line-active': currentStep > 1 }"></view>
                <view class="step" :class="{ 'step-active': currentStep >= 2 }">
                    <view class="step-number">2</view>
                    <text class="step-label">家庭价值观</text>
                </view>
            </view>

            <view class="form-section">
                <view v-if="currentStep === 1" class="step-content">
                    <view class="form-card">
                        <view class="form-item">
                            <text class="form-label">家庭名称 <text class="required">*</text></text>
                            <view class="input-wrapper">
                                <input 
                                    class="native-input" 
                                    type="text"
                                    placeholder="请输入家庭名称，如：张明一家" 
                                    v-model="familyForm.familyName"
                                />
                            </view>
                        </view>
                    </view>

                    <view class="quick-add-section">
                        <view class="section-header">
                            <text class="section-title">
                                <text class="mr-1">👨‍👩‍👧‍👦</text>快速添加家庭成员
                            </text>
                            <text class="section-hint">添加更多家庭成员（可选）</text>
                        </view>
                        
                        <view class="quick-add-list">
                            <view 
                                v-for="(member, index) in quickAddMembers" 
                                :key="index"
                                class="quick-add-item"
                            >
                                <view class="quick-add-avatar" :style="{ background: member.color }">
                                    {{ member.avatarText }}
                                </view>
                                <view class="quick-add-info">
                                    <input 
                                        class="quick-add-input"
                                        type="text"
                                        placeholder="成员姓名"
                                        v-model="member.name"
                                    />
                                    <view class="quick-add-roles">
                                        <view 
                                            v-for="role in memberRoles" 
                                            :key="role.value"
                                            class="quick-add-role"
                                            :class="{ 
                                                'role-selected': member.role === role.value,
                                                'role-disabled': isRoleDisabled(role.value)
                                            }"
                                            @click="selectRole(member, role.value)"
                                        >
                                            {{ role.icon }}
                                        </view>
                                    </view>
                                </view>
                                <view 
                                    v-if="quickAddMembers.length > 1" 
                                    class="quick-add-remove"
                                    @click="removeQuickMember(index)"
                                >
                                    ✕
                                </view>
                            </view>
                            
                            <view class="quick-add-add" @click="addQuickMember">
                                <text class="add-icon">+</text>
                                <text class="add-text">添加成员</text>
                            </view>
                            
                            <view v-if="hasEmptyNames" class="empty-warning">
                                <text class="warning-icon">⚠️</text>
                                <text class="warning-text">请为所有家庭成员填写姓名</text>
                            </view>
                        </view>
                    </view>
                </view>

                <view v-if="currentStep === 2" class="step-content">
                    <view class="form-card">
                        <view class="card-header">
                            <text class="card-title">💝 家庭价值观</text>
                            <text class="card-subtitle">这是您家庭的核心理念</text>
                        </view>
                        <view class="textarea-wrapper">
                            <textarea 
                    class="native-textarea"
                    placeholder="请输入您的家庭价值观，如：相互尊重、坦诚沟通、共同成长"
                    placeholderClass="placeholder"
                    v-model="familyForm.sign"
                    :maxlength="200"
                    count
                ></textarea>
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

                    <view class="select-member-section">
                        <view class="section-header">
                            <text class="section-title">👤 请选择您自己</text>
                            <text class="section-hint">从已添加的家庭成员中选择您自己</text>
                        </view>
                        
                        <view class="member-select-list">
                            <view 
                                v-for="(member, index) in validMembers" 
                                :key="index"
                                class="member-select-item"
                                :class="{ 'member-selected': selectedMemberIndex === index }"
                                @click="selectedMemberIndex = index"
                            >
                                <view class="member-select-avatar" :style="{ background: member.color }">
                                    {{ member.avatarText }}
                                </view>
                                <view class="member-select-info">
                                    <text class="member-select-name">{{ member.name || '未命名' }}</text>
                                    <text class="member-select-role">{{ getRoleLabel(member.role) }}</text>
                                </view>
                                <view v-if="selectedMemberIndex === index" class="member-select-check">
                                    ✓
                                </view>
                            </view>
                        </view>
                    </view>
                </view>

                <view v-if="currentStep === 3" class="step-content">
                    <view class="form-card">
                        <view class="card-header">
                            <text class="card-title">添加家庭成员</text>
                            <text class="card-subtitle">您是家庭的第一位成员</text>
                        </view>

                        <view class="form-item">
                            <text class="form-label">您的姓名 <text class="required">*</text></text>
                            <view class="input-wrapper">
                                <input 
                                    class="native-input" 
                                    type="text"
                                    placeholder="请输入您的姓名" 
                                    v-model="memberForm.name"
                                />
                            </view>
                        </view>

                        <view class="form-item">
                            <text class="form-label">您的身份 <text class="required">*</text></text>
                            <view class="relationship-grid">
                                <view 
                                    v-for="item in relationshipList" 
                                    :key="item.value"
                                    class="relationship-item"
                                    :class="{ 'relationship-active': memberForm.relationship === item.value }"
                                    @click="memberForm.relationship = item.value"
                                >
                                    <text class="text-xl">{{ item.icon }}</text>
                                    <text class="text-xs mt-1">{{ item.label }}</text>
                                </view>
                            </view>
                        </view>

                        <view class="form-item">
                            <text class="form-label">出生日期</text>
                            <picker mode="date" :value="memberForm.birthday" @change="onMemberDateChange">
                                <view class="form-input flex items-center justify-between">
                                    <text :class="memberForm.birthday ? 'text-gray-800' : 'placeholder'">
                                        {{ memberForm.birthday || '请选择出生日期（可选）' }}
                                    </text>
                                    <text class="text-gray-400">📅</text>
                                </view>
                            </picker>
                        </view>
                    </view>

                    <view class="summary-card">
                        <text class="summary-title">📋 创建信息预览</text>
                        <view class="summary-row">
                            <text class="summary-label">家庭名称：</text>
                            <text class="summary-value">{{ familyForm.familyName || '未填写' }}</text>
                        </view>
                        <view class="summary-row">
                            <text class="summary-label">家庭价值观：</text>
                            <text class="summary-value">{{ familyForm.values || '未填写' }}</text>
                        </view>
                        <view class="summary-row">
                            <text class="summary-label">成员姓名：</text>
                            <text class="summary-value">{{ memberForm.name || '未填写' }}</text>
                        </view>
                    </view>
                </view>
            </view>

            <view class="btn-area">
                <button v-if="currentStep > 1" class="btn-secondary" @click="prevStep">
                    <text class="btn-text-secondary">上一步</text>
                </button>
                <button v-if="currentStep === 1" class="btn-primary" @click="nextStep" :disabled="!canNext">
                    <text class="btn-text-primary">下一步：家庭价值观</text>
                </button>
                <button v-if="currentStep === 2" class="btn-success" @click="handleCreate">
                    <text class="btn-text-success">🏠 创建家庭</text>
                </button>
            </view>
        </view>
    </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { api } from '@/api/index.js'

const currentStep = ref(1)

const familyForm = ref({
    familyName: '',
    sign: ''
})

const memberRoles = [
    { value: 'father', label: '爸爸', icon: '👨' },
    { value: 'mother', label: '妈妈', icon: '👩' },
    { value: 'son', label: '儿子', icon: '👦' },
    { value: 'daughter', label: '女儿', icon: '👧' },
    { value: 'grandpa', label: '爷爷', icon: '👴' },
    { value: 'grandma', label: '奶奶', icon: '👵' },
    { value: 'other', label: '其他', icon: '👤' }
]

const roleColors = [
    { color: '#3b82f6', avatarText: '爸爸' },
    { color: '#ec4899', avatarText: '妈妈' },
    { color: '#10b981', avatarText: '儿子' },
    { color: '#f59e0b', avatarText: '女儿' },
    { color: '#6366f1', avatarText: '爷爷' },
    { color: '#84cc16', avatarText: '奶奶' },
    { color: '#8b5cf6', avatarText: '其他' }
]

const roleMapping = {
    father: { color: '#3b82f6', avatarText: '爸爸' },
    mother: { color: '#ec4899', avatarText: '妈妈' },
    son: { color: '#10b981', avatarText: '儿子' },
    daughter: { color: '#f59e0b', avatarText: '女儿' },
    grandpa: { color: '#6366f1', avatarText: '爷爷' },
    grandma: { color: '#84cc16', avatarText: '奶奶' },
    other: { color: '#8b5cf6', avatarText: '其他' }
}

const quickAddMembers = ref([
    { name: '', role: 'father', color: '#3b82f6', avatarText: '爸爸' },
    { name: '', role: 'mother', color: '#ec4899', avatarText: '妈妈' }
])

const selectedMemberIndex = ref(0)

const validMembers = computed(() => {
    return quickAddMembers.value.filter(m => m.name.trim().length > 0)
})

const hasEmptyNames = computed(() => {
    return quickAddMembers.value.some(m => m.name.trim().length === 0)
})

const canNext = computed(() => {
    if (currentStep.value === 1) {
        const hasValidMembers = validMembers.value.length > 0
        const allNamesFilled = quickAddMembers.value.every(m => m.name.trim().length > 0)
        if (!allNamesFilled) {
            return false
        }
        return familyForm.value.familyName.trim().length > 0 && hasValidMembers
    }
    return true
})

function getRoleLabel(roleValue) {
    const role = memberRoles.find(r => r.value === roleValue)
    return role ? role.label : '其他'
}

const uniqueRoles = ['father', 'mother', 'grandpa', 'grandma']

function isRoleExists(roleValue) {
    return quickAddMembers.value.some(m => m.role === roleValue)
}

function isRoleDisabled(roleValue) {
    return uniqueRoles.includes(roleValue) && isRoleExists(roleValue)
}

function addQuickMember() {
    quickAddMembers.value.push({
        name: '',
        role: 'other',
        color: '#8b5cf6',
        avatarText: '他'
    })
}

function removeQuickMember(index) {
    quickAddMembers.value.splice(index, 1)
}

function selectRole(member, roleValue) {
    if (uniqueRoles.includes(roleValue) && isRoleExists(roleValue)) {
        const roleName = getRoleLabel(roleValue)
        uni.showToast({ title: `${roleName}已存在，无法重复添加`, icon: 'none' })
        return
    }
    member.role = roleValue
    const roleConfig = roleMapping[roleValue]
    if (roleConfig) {
        member.color = roleConfig.color
        member.avatarText = roleConfig.avatarText
    }
}

function onMemberDateChange(e) {
    memberForm.value.birthday = e.detail.value
}

function addValue(value) {
    if (familyForm.value.sign) {
        familyForm.value.sign += '、' + value
    } else {
        familyForm.value.sign = value
    }
}

function nextStep() {
    if (currentStep.value < 2) {
        currentStep.value++
    }
}

function prevStep() {
    if (currentStep.value > 1) {
        currentStep.value--
    }
}

function handleCreate() {
    if (selectedMemberIndex.value === null || selectedMemberIndex.value === undefined) {
        uni.showToast({ title: '请选择您自己', icon: 'none' })
        return
    }

    const validMembers = quickAddMembers.value.filter(m => m.name.trim().length > 0)
    
    if (validMembers.length === 0) {
        uni.showToast({ title: '请至少添加一位家庭成员', icon: 'none' })
        return
    }

    const familyData = {
        familyName: familyForm.value.familyName,
        sign: familyForm.value.sign,
        members: validMembers,
        selectedMemberIndex: selectedMemberIndex.value
    }

    uni.showLoading({ title: '创建中...' })

    api.createFamily(familyData)
        .then(res => {
            uni.hideLoading()
            if (res.code === 200) {
                const currentUser = validMembers[selectedMemberIndex.value]
                uni.showModal({
                    title: '🎉 创建成功',
                    content: `欢迎 ${currentUser.name}！家庭已创建，已添加 ${validMembers.length} 位成员`,
                    showCancel: false,
                    success: () => {
                        uni.setStorageSync('hasFamily', true)
                        uni.switchTab({ url: '/pages/family/family' })
                    }
                })
            } else {
                uni.showToast({ title: res.message || '创建失败', icon: 'none' })
            }
        })
        .catch(err => {
            uni.hideLoading()
            uni.showToast({ title: '网络错误，请重试', icon: 'none' })
            console.error('创建家庭失败:', err)
        })
}
</script>

<style lang="scss" scoped>
.container {
    min-height: 100vh;
    background: linear-gradient(180deg, #fdf4ff 0%, #f5f7fa 100%);
}

.content-area {
    padding: 32rpx;
    padding-bottom: 160rpx;
}

.header {
    text-align: center;
    padding: 48rpx 0;
}

.header-title {
    display: block;
    font-size: 48rpx;
    font-weight: 700;
    background: linear-gradient(135deg, #ec4899 0%, #8b5cf6 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
}

.header-subtitle {
    display: block;
    font-size: 28rpx;
    color: #6b7280;
    margin-top: 16rpx;
}

.privacy-notice {
    display: flex;
    align-items: center;
    gap: 16rpx;
    padding: 20rpx 24rpx;
    background: linear-gradient(135deg, #ecfdf5 0%, #d1fae5 100%);
    border-radius: 16rpx;
    margin: 0 32rpx;
    border: 2rpx solid #a7f3d0;
}

.privacy-icon {
    font-size: 32rpx;
}

.privacy-text {
    flex: 1;
    font-size: 24rpx;
    color: #059669;
    line-height: 1.5;
}

.steps {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 32rpx 0;
}

.step {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8rpx;
}

.step-number {
    width: 56rpx;
    height: 56rpx;
    border-radius: 50%;
    background: #e5e7eb;
    color: #9ca3af;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 28rpx;
    font-weight: 600;
    transition: all 0.3s;
}

.step-active .step-number {
    background: linear-gradient(135deg, #ec4899 0%, #8b5cf6 100%);
    color: #fff;
}

.step-completed .step-number {
    background: #10b981;
}

.step-label {
    font-size: 24rpx;
    color: #9ca3af;
}

.step-active .step-label {
    color: #8b5cf6;
    font-weight: 500;
}

.step-line {
    width: 80rpx;
    height: 4rpx;
    background: #e5e7eb;
    margin: 0 16rpx;
    margin-bottom: 40rpx;
    transition: background 0.3s;
}

.line-active {
    background: #10b981;
}

.form-section {
    margin-top: 32rpx;
}

.form-card {
    background: #fff;
    border-radius: 24rpx;
    padding: 32rpx;
    box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.05);
}

.card-header {
    margin-bottom: 32rpx;
}

.card-title {
    display: block;
    font-size: 32rpx;
    font-weight: 600;
    color: #1f2937;
}

.card-subtitle {
    display: block;
    font-size: 24rpx;
    color: #6b7280;
    margin-top: 8rpx;
}

.form-item {
    margin-bottom: 32rpx;
}

.form-item:last-child {
    margin-bottom: 0;
}

.form-label {
    display: flex;
    align-items: center;
    font-size: 28rpx;
    font-weight: 500;
    color: #374151;
    margin-bottom: 16rpx;
}

.required {
    color: #ef4444;
}

.form-hint {
    display: block;
    font-size: 24rpx;
    color: #9ca3af;
    margin-bottom: 16rpx;
}

.input-wrapper {
    width: 100%;
    background: #f9fafb;
    border: 2rpx solid #e5e7eb;
    border-radius: 16rpx;
    overflow: hidden;
    transition: border-color 0.2s;
}

.input-wrapper:focus-within {
    border-color: #8b5cf6;
}

.native-input {
    width: 100%;
    padding: 0 24rpx;
    font-size: 28rpx;
    color: #1f2937;
    height: 88rpx;
    line-height: 88rpx;
}

.form-input {
    width: 100%;
    height: 88rpx;
    background: #f9fafb;
    border-radius: 16rpx;
    padding: 0 24rpx;
    font-size: 28rpx;
}

.placeholder {
    color: #9ca3af;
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

.textarea-wrapper-small {
    background: #f9fafb;
    border: 2rpx solid #e5e7eb;
    border-radius: 16rpx;
    padding: 20rpx;
    transition: border-color 0.2s;
}

.textarea-wrapper-small:focus-within {
    border-color: #8b5cf6;
}

.native-textarea {
    width: 100%;
    height: 200rpx;
    font-size: 28rpx;
    color: #1f2937;
    line-height: 1.5;
}

.quick-add-section {
    margin-top: 24rpx;
    background: #fff;
    border-radius: 24rpx;
    padding: 32rpx;
    box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.05);
}

.section-header {
    margin-bottom: 24rpx;
}

.section-title {
    display: block;
    font-size: 30rpx;
    font-weight: 600;
    color: #1f2937;
    margin-bottom: 8rpx;
}

.section-hint {
    display: block;
    font-size: 24rpx;
    color: #9ca3af;
}

.quick-add-list {
    display: flex;
    flex-direction: column;
    gap: 20rpx;
}

.quick-add-item {
    display: flex;
    align-items: center;
    gap: 20rpx;
    padding: 20rpx;
    background: #f9fafb;
    border-radius: 16rpx;
    border: 2rpx solid #e5e7eb;
}

.quick-add-avatar {
    width: 80rpx;
    height: 80rpx;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 28rpx;
    font-weight: 600;
    flex-shrink: 0;
}

.quick-add-info {
    flex: 1;
    min-width: 0;
}

.quick-add-input {
    width: 100%;
    height: 64rpx;
    background: #fff;
    border: 2rpx solid #e5e7eb;
    border-radius: 12rpx;
    padding: 0 16rpx;
    font-size: 26rpx;
    color: #1f2937;
    margin-bottom: 12rpx;
}

.quick-add-roles {
    display: flex;
    gap: 12rpx;
}

.quick-add-role {
    width: 56rpx;
    height: 56rpx;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #fff;
    border: 2rpx solid #e5e7eb;
    font-size: 28rpx;
    transition: all 0.2s;
}

.role-selected {
    background: linear-gradient(135deg, #ec4899 0%, #8b5cf6 100%);
    border-color: transparent;
}

.role-disabled {
    opacity: 0.4;
    filter: grayscale(0.8);
}

.quick-add-remove {
    width: 48rpx;
    height: 48rpx;
    border-radius: 50%;
    background: #fee2e2;
    color: #ef4444;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24rpx;
    flex-shrink: 0;
}

.quick-add-add {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 12rpx;
    padding: 24rpx;
    background: #f9fafb;
    border: 2rpx dashed #d1d5db;
    border-radius: 16rpx;
    transition: all 0.2s;
}

.quick-add-add:active {
    background: #f3f4f6;
    border-color: #8b5cf6;
}

.add-icon {
    font-size: 32rpx;
    color: #8b5cf6;
    font-weight: 600;
}

.add-text {
    font-size: 26rpx;
    color: #8b5cf6;
    font-weight: 500;
}

.empty-warning {
    display: flex;
    align-items: center;
    gap: 12rpx;
    padding: 20rpx 24rpx;
    background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);
    border-radius: 12rpx;
    margin-top: 16rpx;
    border: 2rpx solid #fecaca;
}

.warning-icon {
    font-size: 28rpx;
}

.warning-text {
    font-size: 24rpx;
    color: #dc2626;
    font-weight: 500;
}

.select-member-section {
    margin-top: 24rpx;
    background: #fff;
    border-radius: 24rpx;
    padding: 32rpx;
    box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.05);
}

.member-select-list {
    display: flex;
    flex-direction: column;
    gap: 16rpx;
}

.member-select-item {
    display: flex;
    align-items: center;
    gap: 20rpx;
    padding: 24rpx;
    background: #f9fafb;
    border-radius: 16rpx;
    border: 4rpx solid transparent;
    transition: all 0.2s;
}

.member-selected {
    background: linear-gradient(135deg, #fdf4ff 0%, #faf5ff 100%);
    border-color: #8b5cf6;
}

.member-select-avatar {
    width: 88rpx;
    height: 88rpx;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 32rpx;
    font-weight: 600;
    flex-shrink: 0;
}

.member-select-info {
    flex: 1;
}

.member-select-name {
    display: block;
    font-size: 30rpx;
    font-weight: 600;
    color: #1f2937;
}

.member-select-role {
    display: block;
    font-size: 24rpx;
    color: #6b7280;
    margin-top: 8rpx;
}

.member-select-check {
    width: 48rpx;
    height: 48rpx;
    border-radius: 50%;
    background: linear-gradient(135deg, #ec4899 0%, #8b5cf6 100%);
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 28rpx;
    font-weight: 600;
}

.relationship-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16rpx;
}

.relationship-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 20rpx 0;
    background: #f9fafb;
    border-radius: 16rpx;
    border: 4rpx solid transparent;
    transition: all 0.2s;
}

.relationship-active {
    background: linear-gradient(135deg, #ec4899 0%, #8b5cf6 100%);
    border-color: #8b5cf6;
}

.relationship-active text {
    color: #fff;
}

.values-tips {
    margin-top: 32rpx;
    padding: 24rpx;
    background: linear-gradient(135deg, #fdf4ff 0%, #faf5ff 100%);
    border-radius: 16rpx;
}

.tips-title {
    display: block;
    font-size: 26rpx;
    font-weight: 500;
    color: #8b5cf6;
    margin-bottom: 16rpx;
}

.tips-list {
    display: flex;
    flex-wrap: wrap;
    gap: 16rpx;
}

.tip-item {
    padding: 12rpx 24rpx;
    background: #fff;
    border-radius: 32rpx;
    font-size: 24rpx;
    color: #8b5cf6;
    border: 2rpx solid #ede9fe;
}

.summary-card {
    margin-top: 24rpx;
    background: linear-gradient(135deg, #ecfdf5 0%, #d1fae5 100%);
    border-radius: 16rpx;
    padding: 24rpx;
}

.summary-title {
    display: block;
    font-size: 28rpx;
    font-weight: 600;
    color: #059669;
    margin-bottom: 16rpx;
}

.summary-row {
    display: flex;
    margin-bottom: 12rpx;
}

.summary-row:last-child {
    margin-bottom: 0;
}

.summary-label {
    font-size: 26rpx;
    color: #059669;
    width: 180rpx;
    flex-shrink: 0;
}

.summary-value {
    font-size: 26rpx;
    color: #065f46;
    flex: 1;
}

.btn-area {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    display: flex;
    gap: 24rpx;
    padding: 24rpx 32rpx;
    padding-bottom: calc(24rpx + env(safe-area-inset-bottom));
    background: #fff;
    box-shadow: 0 -4rpx 20rpx rgba(0,0,0,0.08);
}

.btn-secondary {
    flex: 1;
    height: 96rpx;
    background: #f3f4f6;
    border-radius: 48rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;
}

.btn-primary {
    flex: 2;
    height: 96rpx;
    background: linear-gradient(135deg, #ec4899 0%, #8b5cf6 100%);
    border-radius: 48rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;
}

.btn-primary[disabled] {
    opacity: 0.5;
}

.btn-success {
    flex: 2;
    height: 96rpx;
    background: linear-gradient(135deg, #10b981 0%, #059669 100%);
    border-radius: 48rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;
}

.btn-text-secondary {
    font-size: 32rpx;
    color: #6b7280;
}

.btn-text-primary {
    font-size: 32rpx;
    color: #fff;
    font-weight: 500;
}

.btn-text-success {
    font-size: 32rpx;
    color: #fff;
    font-weight: 500;
}
</style>
