<template>
    <view class="container">
        <view class="content-area">
            <view class="greeting-card" @click="navigateTo('profile')">
                <view class="flex justify-between items-start">
                    <view>
                        <text class="text-sm opacity-80">晚上好</text>
                        <text class="text-xl font-bold block mt-1">张明一家 👨‍👩‍👧</text>
                    </view>
                    <view class="w-24 h-24 bg-white/20 rounded-full flex items-center justify-center">
                        <text class="text-2xl">🏠</text>
                    </view>
                </view>
                <view class="flex items-center gap-4 mt-3 text-sm">
                    <text class="opacity-80"><text class="mr-1">📅</text>本周六 20:00</text>
                    <text class="opacity-80"><text class="mr-1">⏰</text>第12次</text>
                </view>
            </view>
            
            <view class="grid grid-cols-4 gap-3 mx-4 mt-4">
                <view class="flex flex-col items-center" @click="navigateTo('add-meeting')">
                    <view class="w-28 h-28 bg-purple-100 rounded-xl flex items-center justify-center mb-2">
                        <text class="text-purple-600 text-xl">➕</text>
                    </view>
                    <text class="text-xs text-gray-600">新建会议</text>
                </view>
                <view class="flex flex-col items-center" @click="navigateTo('theme')">
                    <view class="w-28 h-28 bg-yellow-100 rounded-xl flex items-center justify-center mb-2">
                        <text class="text-yellow-600 text-xl">💡</text>
                    </view>
                    <text class="text-xs text-gray-600">主题推荐</text>
                </view>
                <view class="flex flex-col items-center" @click="navigateTo('meeting')">
                    <view class="w-28 h-28 bg-green-100 rounded-xl flex items-center justify-center mb-2">
                        <text class="text-green-600 text-xl">📋</text>
                    </view>
                    <text class="text-xs text-gray-600">历史记录</text>
                </view>
                <view class="flex flex-col items-center" @click="navigateTo('compare')">
                    <view class="w-28 h-28 bg-blue-100 rounded-xl flex items-center justify-center mb-2">
                        <text class="text-blue-600 text-xl">📊</text>
                    </view>
                    <text class="text-xs text-gray-600">同龄对比</text>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-purple-500">📋</text>待办事项
                    </text>
                    <text class="text-xs text-purple-600">查看全部</text>
                </view>
                <view class="space-y-3">
                    <view class="flex items-center gap-3 p-3 bg-gray-50 rounded-xl">
                        <view class="w-16 h-16 bg-red-100 rounded-lg flex items-center justify-center">
                            <text class="text-red-500 text-sm">🛒</text>
                        </view>
                        <view class="flex-1">
                            <text class="text-sm font-medium text-gray-800 block">购买下周会议零食</text>
                            <text class="text-xs text-gray-400">小明负责 · 截止明天</text>
                        </view>
                        <view class="w-12 h-12 border-4 border-gray-300 rounded-full"></view>
                    </view>
                    <view class="flex items-center gap-3 p-3 bg-gray-50 rounded-xl">
                        <view class="w-16 h-16 bg-blue-100 rounded-lg flex items-center justify-center">
                            <text class="text-blue-500 text-sm">📝</text>
                        </view>
                        <view class="flex-1">
                            <text class="text-sm font-medium text-gray-800 block">准备会议主题资料</text>
                            <text class="text-xs text-gray-400">爸爸负责 · 截止周五</text>
                        </view>
                        <view class="w-12 h-12 border-4 border-gray-300 rounded-full"></view>
                    </view>
                    <view class="flex items-center gap-3 p-3 bg-gray-50 rounded-xl">
                        <view class="w-16 h-16 bg-green-100 rounded-lg flex items-center justify-center">
                            <text class="text-green-500 text-sm">✅</text>
                        </view>
                        <view class="flex-1">
                            <text class="text-sm font-medium text-gray-800 block">确认参会人员</text>
                            <text class="text-xs text-gray-400">妈妈负责 · 已完成</text>
                        </view>
                        <view class="w-10 h-10 bg-green-500 rounded-full flex items-center justify-center">
                            <text class="text-white text-xs">✓</text>
                        </view>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-purple-500">📅</text>近期会议
                    </text>
                    <text class="text-xs text-purple-600" @click="navigateTo('meeting')">更多</text>
                </view>
                <view class="space-y-3">
                    <view class="p-3 border border-gray-100 rounded-xl" @click="navigateTo('meeting-detail')">
                        <view class="flex items-center justify-between mb-2">
                            <text class="tag tag-primary">学习习惯</text>
                            <text class="text-xs text-gray-400">1月18日</text>
                        </view>
                        <text class="text-sm text-gray-700 block mb-2">关于如何培养良好学习习惯的讨论</text>
                        <view class="flex items-center gap-4 text-xs text-gray-400">
                            <text><text class="mr-1">👥</text>4人参与</text>
                            <text><text class="mr-1 text-green-500">✓</text>3项待办</text>
                        </view>
                    </view>
                    <view class="p-3 border border-gray-100 rounded-xl" @click="navigateTo('meeting-detail')">
                        <view class="flex items-center justify-between mb-2">
                            <text class="tag tag-success">周末活动</text>
                            <text class="text-xs text-gray-400">1月11日</text>
                        </view>
                        <text class="text-sm text-gray-700 block mb-2">安排寒假家庭旅行计划</text>
                        <view class="flex items-center gap-4 text-xs text-gray-400">
                            <text><text class="mr-1">👥</text>4人参与</text>
                            <text><text class="mr-1 text-green-500">✓</text>5项待办</text>
                        </view>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4 mb-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-purple-500">📈</text>本月数据
                    </text>
                    <text class="text-xs text-purple-600" @click="navigateTo('statistics')">详情</text>
                </view>
                <view class="grid grid-cols-3 gap-3">
                    <view class="text-center p-3 bg-purple-50 rounded-xl">
                        <text class="text-2xl font-bold text-purple-600">4</text>
                        <text class="text-xs text-gray-500 block mt-1">会议次数</text>
                    </view>
                    <view class="text-center p-3 bg-green-50 rounded-xl">
                        <text class="text-2xl font-bold text-green-600">12</text>
                        <text class="text-xs text-gray-500 block mt-1">待办完成</text>
                    </view>
                    <view class="text-center p-3 bg-blue-50 rounded-xl">
                        <text class="text-2xl font-bold text-blue-600">89%</text>
                        <text class="text-xs text-gray-500 block mt-1">参与率</text>
                    </view>
                </view>
            </view>
        </view>
    </view>
</template>

<script setup>
const navigateTo = (page) => {
    const pageMap = {
        'profile': '/pages/profile/profile',
        'add-meeting': '/pages/add-meeting/add-meeting',
        'theme': '/pages/theme/theme',
        'meeting': '/pages/meeting/meeting',
        'compare': '/pages/compare/compare',
        'meeting-detail': '/pages/meeting-detail/meeting-detail',
        'statistics': '/pages/statistics/statistics'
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

.greeting-card {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    margin: 24rpx;
    padding: 32rpx;
    border-radius: 32rpx;
    color: #fff;
}
</style>
