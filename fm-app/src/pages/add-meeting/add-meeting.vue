<template>
    <view class="container">
        <view class="content-area">
            <view class="card">
                <view class="form-group">
                    <text class="form-label">会议主题</text>
                    <view class="input-wrapper">
                        <input 
                            class="native-input" 
                            type="text" 
                            placeholder="请输入会议主题" 
                            :value="formData.title"
                            @input="onTitleInput"
                        />
                    </view>
                </view>
                
                <view class="form-group">
                    <text class="form-label">会议时间</text>
                    <picker mode="date" @change="onDateChange">
                        <view class="picker-row">
                            <text>{{ formData.date || '请选择日期' }}</text>
                            <text class="text-gray-400">›</text>
                        </view>
                    </picker>
                </view>
                
                <view class="form-group">
                    <text class="form-label">参会人员</text>
                    <view class="participant-list">
                        <view 
                            v-for="(member, index) in familyMembers" 
                            :key="index"
                            class="participant-item"
                            :class="{ active: formData.participants.includes(member.id) }"
                            @click="toggleParticipant(member.id)"
                        >
                            <view class="participant-avatar" :style="{ background: member.color }">
                                {{ member.name.charAt(0) }}
                            </view>
                            <text class="participant-name">{{ member.name }}</text>
                        </view>
                    </view>
                </view>
                
                <view class="form-group">
                    <text class="form-label">讨论话题</text>
                    <view class="textarea-wrapper">
                        <textarea 
                            class="native-textarea" 
                            placeholder="请输入要讨论的话题，多个话题用换行分隔"
                            :value="formData.topics"
                            @input="onTopicsInput"
                            :rows="4"
                        ></textarea>
                    </view>
                </view>
                
                <view class="form-group">
                    <text class="form-label">备注说明</text>
                    <view class="textarea-wrapper">
                        <textarea 
                            class="native-textarea" 
                            placeholder="其他需要说明的事项"
                            :value="formData.remark"
                            @input="onRemarkInput"
                            :rows="2"
                        ></textarea>
                    </view>
                </view>
            </view>
            
            <view class="btn-wrapper">
                <button class="btn btn-primary w-full" @click="handleSubmit">创建会议</button>
            </view>
        </view>
    </view>
</template>

<script setup>
import { ref, reactive } from 'vue'

const formData = reactive({
    title: '',
    date: '',
    participants: [],
    topics: '',
    remark: ''
})

const familyMembers = [
    { id: 1, name: '张爸爸', color: '#667eea' },
    { id: 2, name: '李妈妈', color: '#4caf50' },
    { id: 3, name: '张小明', color: '#2196f3' },
    { id: 4, name: '张小宝', color: '#ffc107' }
]

const onTitleInput = (e) => {
    formData.title = e.detail.value
}

const onDateChange = (e) => {
    formData.date = e.detail.value
}

const onTopicsInput = (e) => {
    formData.topics = e.detail.value
}

const onRemarkInput = (e) => {
    formData.remark = e.detail.value
}

const toggleParticipant = (id) => {
    const index = formData.participants.indexOf(id)
    if (index > -1) {
        formData.participants.splice(index, 1)
    } else {
        formData.participants.push(id)
    }
}

const handleSubmit = () => {
    if (!formData.title || !formData.date || formData.participants.length === 0) {
        uni.showToast({
            title: '请填写完整信息',
            icon: 'none'
        })
        return
    }
    
    uni.showLoading({ title: '创建中...' })
    
    setTimeout(() => {
        uni.hideLoading()
        uni.showToast({
            title: '创建成功',
            icon: 'success'
        })
        
        setTimeout(() => {
            uni.redirectTo({
                url: '/pages/record-meeting/record-meeting'
            })
        }, 1000)
    }, 1000)
}
</script>

<style lang="scss" scoped>
.container {
    min-height: 100vh;
    background: #f5f7fa;
}

.content-area {
    padding: 24rpx;
    padding-bottom: 200rpx;
}

.input-wrapper,
.textarea-wrapper {
    width: 100%;
    background: #fff;
    border: 2rpx solid #e5e7eb;
    border-radius: 16rpx;
    overflow: hidden;
    transition: border-color 0.2s;
}

.input-wrapper:focus-within,
.textarea-wrapper:focus-within {
    border-color: #667eea;
}

.native-input {
    width: 100%;
    padding: 24rpx;
    font-size: 28rpx;
    color: #1f2937;
    line-height: 1.5;
    min-height: 88rpx;
    box-sizing: border-box;
    overflow: visible;
}

.native-textarea {
    width: 100%;
    padding: 24rpx;
    font-size: 28rpx;
    color: #1f2937;
    line-height: 1.5;
    min-height: 180rpx;
    resize: none;
}

.form-group {
    margin-bottom: 32rpx;
}

.form-label {
    display: block;
    font-size: 28rpx;
    font-weight: 500;
    color: #333;
    margin-bottom: 16rpx;
}

.picker-row {
    padding: 24rpx;
    border: 2rpx solid #e5e5e5;
    border-radius: 16rpx;
    background: #fff;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.participant-list {
    display: flex;
    flex-wrap: wrap;
    gap: 24rpx;
}

.participant-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 16rpx;
    border-radius: 16rpx;
    background: #f5f7fa;
    
    &.active {
        background: rgba(102, 126, 234, 0.1);
        
        .participant-name {
            color: #667eea;
        }
    }
}

.participant-avatar {
    width: 80rpx;
    height: 80rpx;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-weight: bold;
    margin-bottom: 8rpx;
}

.participant-name {
    font-size: 24rpx;
    color: #666;
}

.form-textarea {
    width: 100%;
    padding: 24rpx;
    border: 2rpx solid #e5e5e5;
    border-radius: 16rpx;
    font-size: 28rpx;
    background: #fff;
}

.btn-wrapper {
    margin-top: 48rpx;
    padding: 0 24rpx;
}
</style>
