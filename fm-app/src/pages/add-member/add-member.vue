<template>
    <view class="container">
        <view class="content-area">
            <view class="header-section">
                <view class="avatar-upload">
                    <view class="avatar-placeholder">
                        <text class="text-4xl">👤</text>
                    </view>
                    <view class="camera-icon">
                        <text class="text-sm">📷</text>
                    </view>
                </view>
                <text class="upload-text">点击上传头像</text>
            </view>

            <view class="form-section">
                <view class="form-item">
                    <text class="form-label">成员姓名 <text class="required">*</text></text>
                    <view class="input-wrapper">
                        <input 
                            class="native-input" 
                            type="text"
                            placeholder="请输入姓名" 
                            :value="form.name"
                            @input="onNameInput"
                        />
                    </view>
                </view>

                <view class="form-item">
                    <text class="form-label">成员身份 <text class="required">*</text></text>
                    <view class="relationship-grid">
                        <view 
                            v-for="item in relationshipList" 
                            :key="item.value"
                            class="relationship-item"
                            :class="{ 'relationship-active': form.relationship === item.value }"
                            @click="form.relationship = item.value"
                        >
                            <text class="text-xl">{{ item.icon }}</text>
                            <text class="text-xs mt-1">{{ item.label }}</text>
                        </view>
                    </view>
                </view>

                <view class="form-item">
                    <text class="form-label">出生日期 <text class="required">*</text></text>
                    <picker mode="date" :value="form.birthday" @change="onDateChange">
                        <view class="form-input flex items-center justify-between">
                            <text :class="form.birthday ? 'text-gray-800' : 'placeholder'">
                                {{ form.birthday || '请选择出生日期' }}
                            </text>
                            <text class="text-gray-400">📅</text>
                        </view>
                    </picker>
                </view>

                <view class="form-item">
                    <text class="form-label">星座</text>
                    <view class="zodiac-grid">
                        <view 
                            v-for="item in zodiacList" 
                            :key="item.value"
                            class="zodiac-item"
                            :class="{ 'zodiac-active': form.zodiac === item.value }"
                            @click="form.zodiac = item.value"
                        >
                            <text class="text-sm">{{ item.icon }}</text>
                            <text class="text-xs mt-1">{{ item.label }}</text>
                        </view>
                    </view>
                </view>

                <view class="form-item">
                    <text class="form-label">兴趣爱好</text>
                    <view class="tags-container">
                        <view 
                            v-for="tag in hobbyTags" 
                            :key="tag"
                            class="tag-item"
                            :class="{ 'tag-active': form.hobbies.includes(tag) }"
                            @click="toggleHobby(tag)"
                        >
                            {{ tag }}
                        </view>
                    </view>
                </view>
            </view>

            <view class="btn-area">
                <button class="btn-cancel" @click="handleCancel">
                    <text class="btn-text-cancel">取消</text>
                </button>
                <button class="btn-save" @click="handleSave">
                    <text class="btn-text-save">保存</text>
                </button>
            </view>
        </view>
    </view>
</template>

<script setup>
import { ref, computed } from 'vue'

const form = ref({
    name: '',
    relationship: '',
    birthday: '',
    zodiac: '',
    hobbies: []
})

const relationshipList = [
    { value: 'father', label: '爸爸', icon: '👨' },
    { value: 'mother', label: '妈妈', icon: '👩' },
    { value: 'son', label: '儿子', icon: '👦' },
    { value: 'daughter', label: '女儿', icon: '👧' },
    { value: 'grandpa', label: '爷爷', icon: '👴' },
    { value: 'grandma', label: '奶奶', icon: '👵' },
    { value: 'other', label: '其他', icon: '👤' }
]

const zodiacList = [
    { value: '白羊', label: '白羊', icon: '♈' },
    { value: '金牛', label: '金牛', icon: '♉' },
    { value: '双子', label: '双子', icon: '♊' },
    { value: '巨蟹', label: '巨蟹', icon: '♋' },
    { value: '狮子', label: '狮子', icon: '♌' },
    { value: '处女', label: '处女', icon: '♍' },
    { value: '天秤', label: '天秤', icon: '♎' },
    { value: '天蝎', label: '天蝎', icon: '♏' },
    { value: '射手', label: '射手', icon: '♐' },
    { value: '摩羯', label: '摩羯', icon: '♑' },
    { value: '水瓶', label: '水瓶', icon: '♒' },
    { value: '双鱼', label: '双鱼', icon: '♓' }
]

const hobbyTags = ['🏃 运动', '📖 阅读', '🎨 绘画', '🎵 音乐', '📺 影视', '✈️ 旅行', '🎮 游戏', '🍳 烹饪', '📷 摄影', '🏠 家居', '💼 工作', '📚 学习']

function onNameInput(e) {
    form.value.name = e.detail.value
}

function onDateChange(e) {
    form.value.birthday = e.detail.value
}

function toggleHobby(tag) {
    const index = form.value.hobbies.indexOf(tag)
    if (index > -1) {
        form.value.hobbies.splice(index, 1)
    } else {
        form.value.hobbies.push(tag)
    }
}

function handleCancel() {
    uni.navigateBack()
}

function handleSave() {
    if (!form.value.name) {
        uni.showToast({ title: '请输入姓名', icon: 'none' })
        return
    }
    if (!form.value.relationship) {
        uni.showToast({ title: '请选择成员身份', icon: 'none' })
        return
    }
    if (!form.value.birthday) {
        uni.showToast({ title: '请选择出生日期', icon: 'none' })
        return
    }
    
    uni.showToast({ title: '添加成功', icon: 'success' })
    setTimeout(() => {
        uni.navigateBack()
    }, 1500)
}
</script>

<style lang="scss" scoped>
.container {
    min-height: 100vh;
    background: #f5f7fa;
}

.content-area {
    padding: 32rpx;
    padding-bottom: 160rpx;
}

.header-section {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 48rpx 0;
}

.avatar-upload {
    position: relative;
    width: 180rpx;
    height: 180rpx;
}

.avatar-placeholder {
    width: 100%;
    height: 100%;
    background: linear-gradient(135deg, #667eea 0%, #ec4899 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
}

.camera-icon {
    position: absolute;
    right: 0;
    bottom: 0;
    width: 56rpx;
    height: 56rpx;
    background: #fff;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 4rpx 12rpx rgba(0,0,0,0.15);
}

.upload-text {
    margin-top: 16rpx;
    font-size: 24rpx;
    color: #6b7280;
}

.form-section {
    background: #fff;
    border-radius: 24rpx;
    padding: 32rpx;
}

.form-item {
    margin-bottom: 32rpx;
}

.form-item:last-child {
    margin-bottom: 0;
}

.form-label {
    display: block;
    font-size: 28rpx;
    font-weight: 500;
    color: #374151;
    margin-bottom: 16rpx;
}

.required {
    color: #ef4444;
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
    border-color: #667eea;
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
    color: #1f2937;
}

.placeholder {
    color: #9ca3af;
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
    background: linear-gradient(135deg, #667eea 0%, #ec4899 100%);
    border-color: #667eea;
}

.relationship-active text {
    color: #fff;
}

.zodiac-grid {
    display: grid;
    grid-template-columns: repeat(6, 1fr);
    gap: 12rpx;
}

.zodiac-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 16rpx 0;
    background: #f9fafb;
    border-radius: 12rpx;
    border: 4rpx solid transparent;
    transition: all 0.2s;
}

.zodiac-active {
    background: #f3e8ff;
    border-color: #9333ea;
}

.zodiac-active text:first-child {
    font-size: 32rpx;
}

.tags-container {
    display: flex;
    flex-wrap: wrap;
    gap: 16rpx;
}

.tag-item {
    padding: 12rpx 24rpx;
    background: #f3f4f6;
    border-radius: 32rpx;
    font-size: 24rpx;
    color: #4b5563;
    transition: all 0.2s;
}

.tag-active {
    background: linear-gradient(135deg, #667eea 0%, #ec4899 100%);
    color: #fff;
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

.btn-cancel {
    flex: 1;
    height: 96rpx;
    background: #f3f4f6;
    border-radius: 48rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;
}

.btn-text-cancel {
    font-size: 32rpx;
    color: #6b7280;
}

.btn-save {
    flex: 2;
    height: 96rpx;
    background: linear-gradient(135deg, #667eea 0%, #ec4899 100%);
    border-radius: 48rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;
}

.btn-text-save {
    font-size: 32rpx;
    color: #fff;
    font-weight: 500;
}
</style>
