<template>
    <view class="container">
        <view class="content-area">
            <view class="profile-card mx-4 mt-4 p-5 rounded-2xl">
                <view class="flex items-center gap-4">
                    <view class="w-32 h-32 bg-white-20 rounded-full flex items-center justify-center">
                        <text class="text-3xl">👤</text>
                    </view>
                    <view class="flex-1">
                        <text class="text-xl font-bold block">{{ userInfo.nickName || '新用户' }}</text>
                        <text class="text-sm opacity-80 mt-1 block">开开心心每一天</text>
                        <view class="flex items-center gap-2 mt-2">
                            <text class="text-xs bg-white-20 px-2 py-1 rounded">家长</text>
                            <text class="text-xs bg-white-20 px-2 py-1 rounded">主持人</text>
                        </view>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between p-3 bg-gradient-to-r from-yellow-50 to-orange-50 rounded-xl">
                    <view class="flex items-center gap-3">
                        <text class="text-orange-500 text-xl">🏠</text>
                        <view>
                            <text class="font-medium text-gray-800 block">{{ familyInfo.name || (userInfo.nickName || '新用户') + '一家' }}</text>
                            <text class="text-xs text-gray-400">点击管理家庭</text>
                        </view>
                    </view>
                    <text class="text-gray-300">›</text>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-purple-500">📊</text>我的数据
                    </text>
                </view>
                <view class="grid grid-cols-3 gap-3">
                    <view class="text-center p-3 bg-purple-50 rounded-xl">
                        <text class="text-2xl font-bold text-purple-600">8</text>
                        <text class="text-xs text-gray-500 block mt-1">主持会议</text>
                    </view>
                    <view class="text-center p-3 bg-green-50 rounded-xl">
                        <text class="text-2xl font-bold text-green-600">45</text>
                        <text class="text-xs text-gray-500 block mt-1">发起决议</text>
                    </view>
                    <view class="text-center p-3 bg-blue-50 rounded-xl">
                        <text class="text-2xl font-bold text-blue-600">156</text>
                        <text class="text-xs text-gray-500 block mt-1">参与次数</text>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="space-y-1">
                    <view class="flex items-center justify-between p-3" @click="navigateTo('settings')">
                        <view class="flex items-center gap-3">
                            <view class="w-20 h-20 bg-purple-100 rounded-lg flex items-center justify-center">
                                <text class="text-purple-600">⚙️</text>
                            </view>
                            <text class="font-medium text-gray-800">设置</text>
                        </view>
                        <text class="text-gray-300">›</text>
                    </view>
                    
                    <view class="flex items-center justify-between p-3">
                        <view class="flex items-center gap-3">
                            <view class="w-20 h-20 bg-blue-100 rounded-lg flex items-center justify-center">
                                <text class="text-blue-600">🔔</text>
                            </view>
                            <text class="font-medium text-gray-800">消息通知</text>
                        </view>
                        <view class="flex items-center gap-3">
                            <text class="text-xs bg-red-100 text-red-600 px-2 py-1 rounded-full">3</text>
                            <text class="text-gray-300">›</text>
                        </view>
                    </view>
                    
                    <view class="flex items-center justify-between p-3">
                        <view class="flex items-center gap-3">
                            <view class="w-20 h-20 bg-green-100 rounded-lg flex items-center justify-center">
                                <text class="text-green-600">📤</text>
                            </view>
                            <text class="font-medium text-gray-800">邀请家人</text>
                        </view>
                        <text class="text-gray-300">›</text>
                    </view>
                    
                    <view class="flex items-center justify-between p-3">
                        <view class="flex items-center gap-3">
                            <view class="w-20 h-20 bg-yellow-100 rounded-lg flex items-center justify-center">
                                <text class="text-yellow-600">💾</text>
                            </view>
                            <text class="font-medium text-gray-800">数据导出</text>
                        </view>
                        <text class="text-gray-300">›</text>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="space-y-1">
                    <view class="flex items-center justify-between p-3">
                        <view class="flex items-center gap-3">
                            <view class="w-20 h-20 bg-pink-100 rounded-lg flex items-center justify-center">
                                <text class="text-pink-600">❓</text>
                            </view>
                            <text class="font-medium text-gray-800">帮助中心</text>
                        </view>
                        <text class="text-gray-300">›</text>
                    </view>
                    
                    <view class="flex items-center justify-between p-3">
                        <view class="flex items-center gap-3">
                            <view class="w-20 h-20 bg-indigo-100 rounded-lg flex items-center justify-center">
                                <text class="text-indigo-600">💬</text>
                            </view>
                            <text class="font-medium text-gray-800">意见反馈</text>
                        </view>
                        <text class="text-gray-300">›</text>
                    </view>
                    
                    <view class="flex items-center justify-between p-3">
                        <view class="flex items-center gap-3">
                            <view class="w-20 h-20 bg-red-100 rounded-lg flex items-center justify-center">
                                <text class="text-red-600">ℹ️</text>
                            </view>
                            <text class="font-medium text-gray-800">关于我们</text>
                        </view>
                        <text class="text-gray-300">›</text>
                    </view>
                    
                    <view class="flex items-center justify-between p-3">
                        <view class="flex items-center gap-3">
                            <view class="w-20 h-20 bg-gray-100 rounded-lg flex items-center justify-center">
                                <text class="text-gray-600">🚪</text>
                            </view>
                            <text class="font-medium text-gray-800">退出登录</text>
                        </view>
                        <text class="text-gray-300">›</text>
                    </view>
                </view>
            </view>
        </view>
    </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { api } from '@/api/index.js'
const userInfo = ref({})
const familyInfo = ref({})
onMounted(async () => {
    userInfo.value = uni.getStorageSync('userInfo')
    await loadFamilyInfo()
});

async function loadFamilyInfo() {
    try {
        const res = await api.getCurrentFamily()
        if (res.code === 200 && res.family) {
            familyInfo.value = res.family
        }
    } catch (error) {
        console.error('获取家庭信息失败:', error)
    }
}
const navigateTo = (page) => {
    const pageMap = {
        'settings': '/pages/settings/settings'
    }
    
    if (pageMap[page]) {
        uni.navigateTo({ url: pageMap[page] })
    }
}
</script>

<style lang="scss" scoped>
.container {
    min-height: 100vh;
    background: #f5f7fa;
}

.content-area {
    padding-bottom: 120rpx;
}

.profile-card {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
}
</style>
